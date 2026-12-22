package com.ankul.clearnotes.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ankul.clearnotes.data.BotClient
import com.ankul.clearnotes.data.BotJobDetail
import com.ankul.clearnotes.data.BotLoopStatus
import com.ankul.clearnotes.data.BotProfile
import com.ankul.clearnotes.data.BotRemoteState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BotManagerScreen(
    bots: List<BotProfile>,
    onSaveBots: (List<BotProfile>) -> Unit,
    onSaveToNotebook: (title: String, content: String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activeBotId by remember { mutableStateOf<String?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingBot by remember { mutableStateOf<BotProfile?>(null) }

    val activeBot = remember(bots, activeBotId) { bots.find { it.id == activeBotId } }

    BackHandler(enabled = activeBot != null) {
        activeBotId = null
    }

    if (activeBot != null) {
        BotControlView(
            bot = activeBot,
            onBack = { activeBotId = null },
            onSaveToNotebook = onSaveToNotebook,
            toast = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("My Bots", fontWeight = FontWeight.SemiBold) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add bot")
            }
        }
    ) { padding ->
        if (bots.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.SmartToy,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                    )
                    Spacer(Modifier.height(14.dp))
                    Text("No bots connected", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Connect your Data Bot (Render or local PC URL) to run scrapes, watch live logs, and save extracted articles into Middle.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Connect Bot")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(bots, key = { it.id }) { bot ->
                    var menuOpen by remember { mutableStateOf(false) }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeBotId = bot.id },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.SmartToy,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    bot.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    bot.baseUrl,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Box {
                                IconButton(onClick = { menuOpen = true }) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "Bot options")
                                }
                                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                    DropdownMenuItem(
                                        text = { Text("Edit") },
                                        leadingIcon = { Icon(Icons.Default.Edit, null) },
                                        onClick = { menuOpen = false; editingBot = bot }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Remove") },
                                        leadingIcon = { Icon(Icons.Default.Delete, null) },
                                        onClick = {
                                            menuOpen = false
                                            onSaveBots(bots.filterNot { it.id == bot.id })
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        BotProfileDialog(
            initial = null,
            onDismiss = { showAddDialog = false },
            onSave = { created ->
                showAddDialog = false
                onSaveBots(bots + created)
                scope.launch { activeBotId = created.id }
            }
        )
    }

    editingBot?.let { target ->
        BotProfileDialog(
            initial = target,
            onDismiss = { editingBot = null },
            onSave = { updated ->
                editingBot = null
                onSaveBots(bots.map { if (it.id == target.id) updated else it })
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BotControlView(
    bot: BotProfile,
    onBack: () -> Unit,
    onSaveToNotebook: (title: String, content: String) -> Unit,
    toast: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var remoteState by remember(bot.id) { mutableStateOf<BotRemoteState?>(null) }
    var loopStatus by remember(bot.id) { mutableStateOf<BotLoopStatus?>(null) }
    var loopTarget by remember(bot.id) { mutableStateOf("https://pubmed.ncbi.nlm.nih.gov/?term=biology&sort=date") }
    var loadingState by remember(bot.id) { mutableStateOf(true) }
    var connError by remember(bot.id) { mutableStateOf<String?>(null) }

    var target by remember(bot.id) { mutableStateOf("") }
    var mode by remember(bot.id) { mutableStateOf("fast") }
    var scrollSteps by remember(bot.id) { mutableIntStateOf(4) }
    var selector by remember(bot.id) { mutableStateOf("") }
    var keyword by remember(bot.id) { mutableStateOf("") }

    var activeJobId by remember(bot.id) { mutableStateOf<String?>(null) }
    var activeJob by remember(bot.id) { mutableStateOf<BotJobDetail?>(null) }
    var showSavePresetDialog by remember { mutableStateOf(false) }

    suspend fun refreshRemote() {
        loadingState = true
        connError = null
        BotClient.fetchState(bot)
            .onSuccess {
                remoteState = it
                it.loop?.let { lp -> loopStatus = lp }
            }
            .onFailure { connError = it.message ?: "Connection failed" }
        loadingState = false
    }

    LaunchedEffect(bot.id) {
        refreshRemote()
    }

    LaunchedEffect(bot.id, loopStatus?.active) {
        if (loopStatus?.active != true) return@LaunchedEffect
        while (true) {
            delay(1500)
            BotClient.fetchLoop(bot).onSuccess { lp ->
                loopStatus = lp
                if (!lp.active) return@LaunchedEffect
            }
        }
    }

    LaunchedEffect(bot.id, activeJobId) {
        val jid = activeJobId ?: return@LaunchedEffect
        while (true) {
            val res = BotClient.fetchJob(bot, jid)
            res.onSuccess { detail ->
                activeJob = detail
                if (detail.status != "running") {
                    refreshRemote()
                    return@LaunchedEffect
                }
            }.onFailure {
                connError = it.message
                return@LaunchedEffect
            }
            delay(800)
        }
    }

    fun launchJob(t: String = target, m: String = mode, steps: Int = scrollSteps, sel: String = selector, kw: String = keyword) {
        val clean = t.trim()
        if (clean.isEmpty()) {
            toast("Enter a URL or nlm:<query>")
            return
        }
        scope.launch {
            connError = null
            BotClient.runJob(bot, clean, m, steps, sel.trim(), kw.trim())
                .onSuccess { jid -> activeJobId = jid }
                .onFailure { connError = it.message ?: "Failed to start bot" }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text(bot.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            bot.baseUrl,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { scope.launch { refreshRemote() } }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (loadingState && remoteState == null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text("Connecting to bot...", style = MaterialTheme.typography.bodyMedium)
                }
            }

            connError?.let { err ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        err,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // 5-Min Auto-Scroll -> GitHub Loop (only runs when launched; saves straight to GitHub)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("5-Min Scroll → GitHub", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            when {
                                loopStatus?.active != true -> "IDLE"
                                loopStatus?.paused == true -> "PAUSED"
                                else -> "RUNNING"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedTextField(
                        value = loopTarget,
                        onValueChange = { loopTarget = it },
                        label = { Text("PubMed Biology / URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (loopStatus?.active != true) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        BotClient.startLoop(bot, loopTarget.trim())
                                            .onSuccess { loopStatus = it }
                                            .onFailure { connError = it.message }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Launch 5-Min Loop")
                            }
                        } else {
                            if (loopStatus?.paused == true) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            BotClient.resumeLoop(bot)
                                                .onSuccess { loopStatus = it }
                                                .onFailure { connError = it.message }
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Resume")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            BotClient.pauseLoop(bot)
                                                .onSuccess { loopStatus = it }
                                                .onFailure { connError = it.message }
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Pause")
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        BotClient.stopLoop(bot)
                                            .onSuccess { loopStatus = it }
                                            .onFailure { connError = it.message }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Close, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Stop")
                            }
                        }
                    }
                    loopStatus?.let { lp ->
                        val gdText = if (remoteState?.publish?.gdrive == true) {
                            "Drive: Ready (${remoteState?.publish?.gdriveFolder ?: "DataBotVideos"})"
                        } else {
                            "Drive: Not set"
                        }
                        Text(
                            "Cycle #${lp.cycle} • Saved: ${lp.totalSaved} • $gdText" +
                                if (lp.lastCommit.isNotBlank()) " (${lp.lastCommit})" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    toast("Sending latest video to Drive...")
                                    BotClient.sendLatestToDrive(bot)
                                        .onSuccess { toast("Sent to Drive!") }
                                        .onFailure { toast(it.message ?: "Upload failed") }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Send Latest to Drive")
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth().heightIn(max = 180.dp)
                        ) {
                            Text(
                                lp.logs.takeLast(12).joinToString("\n"),
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.verticalScroll(rememberScrollState()).padding(10.dp)
                            )
                        }
                    }
                }
            }

            // One-Touch Presets
            val presets = remoteState?.presets.orEmpty()
            if (presets.isNotEmpty()) {
                Text("One-Touch Presets", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { p ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                target = p.target
                                mode = p.mode
                                scrollSteps = p.scrollSteps
                                selector = p.selector
                                keyword = p.keyword
                                launchJob(p.target, p.mode, p.scrollSteps, p.selector, p.keyword)
                            },
                            leadingIcon = { Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(16.dp)) },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Delete preset",
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable {
                                            scope.launch {
                                                BotClient.deletePreset(bot, p.id)
                                                refreshRemote()
                                            }
                                        }
                                )
                            },
                            label = { Text(p.name) }
                        )
                    }
                }
            }

            // Run Form
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Run Bot", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = target,
                        onValueChange = { target = it },
                        label = { Text("URL or nlm:<query>") },
                        placeholder = { Text("nlm:hypertension or https://...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = mode == "fast",
                            onClick = { mode = "fast" },
                            label = { Text("Fast / NLM") }
                        )
                        FilterChip(
                            selected = mode == "scroll",
                            onClick = { mode = "scroll" },
                            label = { Text("Scroll Browser") }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = selector,
                            onValueChange = { selector = it },
                            label = { Text("CSS selector") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = keyword,
                            onValueChange = { keyword = it },
                            label = { Text("Keyword") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { launchJob() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Run Now")
                        }
                        OutlinedButton(
                            enabled = target.isNotBlank(),
                            onClick = { showSavePresetDialog = true }
                        ) {
                            Text("Save Preset")
                        }
                    }
                }
            }

            // Live Activity Console
            activeJob?.let { job ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Live Activity", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                job.status.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                job.logs.joinToString("\n").ifEmpty { "Waiting for logs..." },
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }

                if (job.text.isNotBlank()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                job.title.ifBlank { job.target },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "${job.engine} • ${job.wordCount} words",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("Bot result", job.text))
                                        toast("Copied extracted text")
                                    }
                                ) {
                                    Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Copy")
                                }
                                Button(
                                    onClick = {
                                        onSaveToNotebook(job.title.ifBlank { "Bot Extract" }, job.text)
                                    }
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.NoteAdd, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Save to Notes")
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 320.dp)
                            ) {
                                SelectionContainer {
                                    Text(
                                        job.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier
                                            .verticalScroll(rememberScrollState())
                                            .padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recent Runs
            val recent = remoteState?.jobs.orEmpty()
            if (recent.isNotEmpty()) {
                Text("Recent Runs", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                recent.forEach { j ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeJobId = j.id }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    j.title.ifBlank { j.target },
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${j.mode} • ${j.wordCount} words",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                j.status,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSavePresetDialog) {
        var presetName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSavePresetDialog = false },
            title = { Text("Save Preset") },
            text = {
                OutlinedTextField(
                    value = presetName,
                    onValueChange = { presetName = it },
                    label = { Text("Preset name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val nm = presetName.trim()
                    if (nm.isNotEmpty()) {
                        showSavePresetDialog = false
                        scope.launch {
                            BotClient.savePreset(bot, nm, target.trim(), mode, scrollSteps, selector.trim(), keyword.trim())
                                .onSuccess { refreshRemote(); toast("Preset saved") }
                                .onFailure { toast(it.message ?: "Failed") }
                        }
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSavePresetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun BotProfileDialog(
    initial: BotProfile?,
    onDismiss: () -> Unit,
    onSave: (BotProfile) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "Data Bot") }
    var url by remember { mutableStateOf(initial?.baseUrl ?: "") }
    var password by remember { mutableStateOf(initial?.password ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Connect Bot" else "Edit Bot") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Bot name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Server URL") },
                    placeholder = { Text("https://your-bot.onrender.com") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Admin password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val cleanUrl = url.trim()
                if (name.isNotBlank() && cleanUrl.isNotEmpty() && password.isNotEmpty()) {
                    onSave(
                        (initial ?: BotProfile(name = name.trim(), baseUrl = cleanUrl, password = password))
                            .copy(name = name.trim(), baseUrl = cleanUrl, password = password)
                    )
                }
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
