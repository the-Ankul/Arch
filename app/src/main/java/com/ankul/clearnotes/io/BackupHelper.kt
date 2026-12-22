package com.ankul.clearnotes.io

import com.ankul.clearnotes.data.NotesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object BackupHelper {

    suspend fun exportBackup(repo: NotesRepository, output: OutputStream): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val root = repo.rootDir
                val rootPath = root.canonicalPath + File.separator
                var count = 0
                ZipOutputStream(BufferedOutputStream(output)).use { zos ->
                    root.walkTopDown()
                        .filter { it.isFile && !it.name.endsWith(".tmp") }
                        .forEach { file ->
                            val rel = file.canonicalPath.removePrefix(rootPath).replace(File.separatorChar, '/')
                            if (rel.isNotEmpty()) {
                                zos.putNextEntry(ZipEntry(rel))
                                FileInputStream(file).use { it.copyTo(zos) }
                                zos.closeEntry()
                                count++
                            }
                        }
                }
                count
            }
        }

    suspend fun importBackup(repo: NotesRepository, input: InputStream): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val root = repo.rootDir.apply { mkdirs() }
                val rootCanonical = root.canonicalPath + File.separator
                var restored = 0
                var totalBytes = 0L
                val maxEntries = 5000
                val maxTotalBytes = 2L * 1024 * 1024 * 1024
                val buf = ByteArray(16 * 1024)
                ZipInputStream(BufferedInputStream(input)).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        if (restored >= maxEntries) error("Backup exceeds entry limit")
                        val name = entry.name
                        if (!entry.isDirectory && !name.contains("..") && !name.startsWith("/")) {
                            val target = File(root, name)
                            val targetCanonical = target.canonicalPath
                            if (targetCanonical.startsWith(rootCanonical)) {
                                target.parentFile?.mkdirs()
                                FileOutputStream(target).use { fos ->
                                    while (true) {
                                        val read = zis.read(buf)
                                        if (read <= 0) break
                                        totalBytes += read
                                        if (totalBytes > maxTotalBytes) error("Backup exceeds size limit")
                                        fos.write(buf, 0, read)
                                    }
                                }
                                restored++
                            }
                        }
                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }
                restored
            }
        }
}
