package com.ankul.clearnotes.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.CookieManager
import java.net.CookiePolicy
import java.net.HttpCookie
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.net.URLEncoder
import java.util.UUID

data class BotProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val baseUrl: String,
    val password: String
)

data class BotPreset(
    val id: String,
    val name: String,
    val target: String,
    val mode: String,
    val selector: String,
    val keyword: String,
    val scrollSteps: Int
)

data class BotJobSummary(
    val id: String,
    val target: String,
    val mode: String,
    val status: String,
    val title: String,
    val wordCount: Int
)

data class BotJobDetail(
    val id: String,
    val target: String,
    val status: String,
    val logs: List<String>,
    val error: String?,
    val title: String,
    val finalUrl: String,
    val engine: String,
    val wordCount: Int,
    val text: String
)

data class BotLoopStatus(
    val active: Boolean,
    val paused: Boolean,
    val target: String,
    val cycle: Int,
    val totalSaved: Int,
    val lastCommit: String,
    val githubConfigured: Boolean,
    val githubRepo: String,
    val githubPath: String,
    val logs: List<String>
)

data class BotPublishConfig(
    val gdrive: Boolean,
    val gdriveFolder: String
)

data class BotRemoteState(
    val presets: List<BotPreset>,
    val jobs: List<BotJobSummary>,
    val loop: BotLoopStatus?,
    val publish: BotPublishConfig?
)

object BotClient {
    private val cookieManagers = mutableMapOf<String, CookieManager>()

    private fun cookiesFor(botId: String): CookieManager =
        synchronized(cookieManagers) {
            cookieManagers.getOrPut(botId) {
                CookieManager(null, CookiePolicy.ACCEPT_ALL)
            }
        }

    private fun normalizeBase(raw: String): String {
        val trimmed = raw.trim().trimEnd('/')
        return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) trimmed
        else "https://$trimmed"
    }

    private fun request(
        bot: BotProfile,
        path: String,
        method: String = "GET",
        body: String? = null,
        contentType: String? = null
    ): Pair<Int, String> {
        val base = normalizeBase(bot.baseUrl)
        val url = URL("$base$path")
        val cm = cookiesFor(bot.id)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 12_000
            readTimeout = 25_000
            instanceFollowRedirects = false
            val stored = cm.cookieStore.get(URI.create(base))
            if (stored.isNotEmpty()) {
                setRequestProperty("Cookie", stored.joinToString("; ") { "${it.name}=${it.value}" })
            }
            if (contentType != null) setRequestProperty("Content-Type", contentType)
            if (body != null) {
                doOutput = true
                outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
        }
        return try {
            val code = conn.responseCode
            val setCookies = conn.headerFields["Set-Cookie"] ?: conn.headerFields["set-cookie"]
            setCookies?.forEach { header ->
                runCatching {
                    HttpCookie.parse(header).forEach { c -> cm.cookieStore.add(URI.create(base), c) }
                }
            }
            val stream = if (code in 200..399) conn.inputStream else (conn.errorStream ?: conn.inputStream)
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            code to text
        } finally {
            conn.disconnect()
        }
    }

    private suspend fun ensureAuth(bot: BotProfile): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val (probeCode, _) = request(bot, "/api/state")
            if (probeCode == 200) return@runCatching
            val form = "password=" + URLEncoder.encode(bot.password, "UTF-8")
            val (loginCode, body) = request(
                bot,
                "/login",
                method = "POST",
                body = form,
                contentType = "application/x-www-form-urlencoded"
            )
            if (loginCode !in listOf(200, 302, 303)) {
                val msg = if (loginCode == 401) "Incorrect bot password" else "Login failed (HTTP $loginCode)"
                error(msg)
            }
            val (verifyCode, _) = request(bot, "/api/state")
            if (verifyCode != 200) {
                error(if (body.contains("Incorrect", true)) "Incorrect bot password" else "Authentication failed ($verifyCode)")
            }
        }
    }

    suspend fun fetchState(bot: BotProfile): Result<BotRemoteState> = withContext(Dispatchers.IO) {
        runCatching {
            ensureAuth(bot).getOrThrow()
            val (code, text) = request(bot, "/api/state")
            if (code != 200) error("Failed to fetch state (HTTP $code)")
            val obj = JSONObject(text)
            val presetsArr = obj.optJSONArray("presets") ?: JSONArray()
            val presets = buildList {
                for (i in 0 until presetsArr.length()) {
                    val p = presetsArr.getJSONObject(i)
                    add(
                        BotPreset(
                            id = p.optString("id"),
                            name = p.optString("name"),
                            target = p.optString("target"),
                            mode = p.optString("mode", "fast"),
                            selector = p.optString("selector", ""),
                            keyword = p.optString("keyword", ""),
                            scrollSteps = p.optInt("scroll_steps", 4)
                        )
                    )
                }
            }
            val jobsArr = obj.optJSONArray("jobs") ?: JSONArray()
            val jobs = buildList {
                for (i in 0 until jobsArr.length()) {
                    val j = jobsArr.getJSONObject(i)
                    add(
                        BotJobSummary(
                            id = j.optString("id"),
                            target = j.optString("target"),
                            mode = j.optString("mode", "fast"),
                            status = j.optString("status", "unknown"),
                            title = j.optString("title", ""),
                            wordCount = j.optInt("word_count", 0)
                        )
                    )
                }
            }
            val loopObj = obj.optJSONObject("loop")
            val pubObj = obj.optJSONObject("publish")
            val pubCfg = pubObj?.let {
                BotPublishConfig(
                    gdrive = it.optBoolean("gdrive", false),
                    gdriveFolder = it.optString("gdrive_folder", "DataBotVideos")
                )
            }
            BotRemoteState(presets = presets, jobs = jobs, loop = loopObj?.let(::parseLoop), publish = pubCfg)
        }
    }

    suspend fun sendLatestToDrive(bot: BotProfile): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            ensureAuth(bot).getOrThrow()
            val (code, text) = request(bot, "/api/publish/test", method = "POST", body = "{}", contentType = "application/json")
            val obj = JSONObject(text)
            if (code != 200 || !obj.optBoolean("ok", false)) {
                error(obj.optString("error").ifBlank { "Upload failed (HTTP $code)" })
            }
            val res = obj.optJSONObject("result")
            val gd = res?.optJSONObject("gdrive")
            gd?.optString("url")?.ifBlank { "Uploaded to Google Drive" } ?: "Uploaded"
        }
    }

    private fun parseLoop(o: JSONObject): BotLoopStatus {
        val arr = o.optJSONArray("logs") ?: JSONArray()
        val logs = buildList { for (i in 0 until arr.length()) add(arr.optString(i)) }
        return BotLoopStatus(
            active = o.optBoolean("active", false),
            paused = o.optBoolean("paused", false),
            target = o.optString("target", "https://pubmed.ncbi.nlm.nih.gov/?term=biology&sort=date"),
            cycle = o.optInt("cycle", 0),
            totalSaved = o.optInt("total_saved", 0),
            lastCommit = o.optString("last_commit", ""),
            githubConfigured = o.optBoolean("github_configured", false),
            githubRepo = o.optString("github_repo", "the-Ankul/Data"),
            githubPath = o.optString("github_path", "feed/pubmed_biology.json"),
            logs = logs
        )
    }

    suspend fun fetchLoop(bot: BotProfile): Result<BotLoopStatus> = withContext(Dispatchers.IO) {
        runCatching {
            ensureAuth(bot).getOrThrow()
            val (code, text) = request(bot, "/api/loop")
            if (code != 200) error("Failed to fetch loop (HTTP $code)")
            parseLoop(JSONObject(text))
        }
    }

    suspend fun startLoop(bot: BotProfile, target: String, intervalSec: Int = 300): Result<BotLoopStatus> =
        withContext(Dispatchers.IO) {
            runCatching {
                ensureAuth(bot).getOrThrow()
                val payload = JSONObject().apply {
                    put("target", target)
                    put("interval_sec", intervalSec)
                }.toString()
                val (code, text) = request(bot, "/api/loop/start", method = "POST", body = payload, contentType = "application/json")
                if (code != 200) error("Failed to start loop (HTTP $code)")
                parseLoop(JSONObject(text).getJSONObject("loop"))
            }
        }

    suspend fun pauseLoop(bot: BotProfile): Result<BotLoopStatus> = withContext(Dispatchers.IO) {
        runCatching {
            ensureAuth(bot).getOrThrow()
            val (code, text) = request(bot, "/api/loop/pause", method = "POST", body = "{}", contentType = "application/json")
            if (code != 200) error("Failed to pause loop (HTTP $code)")
            parseLoop(JSONObject(text).getJSONObject("loop"))
        }
    }

    suspend fun resumeLoop(bot: BotProfile): Result<BotLoopStatus> = withContext(Dispatchers.IO) {
        runCatching {
            ensureAuth(bot).getOrThrow()
            val (code, text) = request(bot, "/api/loop/resume", method = "POST", body = "{}", contentType = "application/json")
            if (code != 200) error("Failed to resume loop (HTTP $code)")
            parseLoop(JSONObject(text).getJSONObject("loop"))
        }
    }

    suspend fun stopLoop(bot: BotProfile): Result<BotLoopStatus> = withContext(Dispatchers.IO) {
        runCatching {
            ensureAuth(bot).getOrThrow()
            val (code, text) = request(bot, "/api/loop/stop", method = "POST", body = "{}", contentType = "application/json")
            if (code != 200) error("Failed to stop loop (HTTP $code)")
            parseLoop(JSONObject(text).getJSONObject("loop"))
        }
    }

    suspend fun runJob(
        bot: BotProfile,
        target: String,
        mode: String,
        scrollSteps: Int,
        selector: String,
        keyword: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            ensureAuth(bot).getOrThrow()
            val payload = JSONObject().apply {
                put("target", target)
                put("mode", mode)
                put("scroll_steps", scrollSteps)
                put("selector", selector)
                put("keyword", keyword)
            }.toString()
            val (code, text) = request(bot, "/api/run", method = "POST", body = payload, contentType = "application/json")
            if (code != 200) error("Run failed (HTTP $code)")
            JSONObject(text).getJSONObject("job").getString("id")
        }
    }

    suspend fun fetchJob(bot: BotProfile, jobId: String): Result<BotJobDetail> = withContext(Dispatchers.IO) {
        runCatching {
            ensureAuth(bot).getOrThrow()
            val (code, text) = request(bot, "/api/jobs/$jobId")
            if (code != 200) error("Failed to fetch job (HTTP $code)")
            val obj = JSONObject(text)
            val logsArr = obj.optJSONArray("logs") ?: JSONArray()
            val logs = buildList {
                for (i in 0 until logsArr.length()) add(logsArr.optString(i))
            }
            val res = obj.optJSONObject("result")
            BotJobDetail(
                id = obj.optString("id"),
                target = obj.optString("target"),
                status = obj.optString("status"),
                logs = logs,
                error = obj.optString("error").takeIf { it.isNotBlank() && it != "null" },
                title = res?.optString("title", "").orEmpty(),
                finalUrl = res?.optString("final_url", "").orEmpty(),
                engine = res?.optString("engine", "").orEmpty(),
                wordCount = res?.optInt("word_count", 0) ?: 0,
                text = res?.optString("text", "").orEmpty()
            )
        }
    }

    suspend fun savePreset(
        bot: BotProfile,
        name: String,
        target: String,
        mode: String,
        scrollSteps: Int,
        selector: String,
        keyword: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            ensureAuth(bot).getOrThrow()
            val payload = JSONObject().apply {
                put("name", name)
                put("target", target)
                put("mode", mode)
                put("scroll_steps", scrollSteps)
                put("selector", selector)
                put("keyword", keyword)
            }.toString()
            val (code, _) = request(bot, "/api/presets", method = "POST", body = payload, contentType = "application/json")
            if (code != 200) error("Could not save preset (HTTP $code)")
        }
    }

    suspend fun deletePreset(bot: BotProfile, presetId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            ensureAuth(bot).getOrThrow()
            val payload = JSONObject().apply { put("id", presetId) }.toString()
            val (code, _) = request(bot, "/api/presets/delete", method = "POST", body = payload, contentType = "application/json")
            if (code != 200) error("Could not delete preset (HTTP $code)")
        }
    }
}
