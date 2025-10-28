package org.example

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.cinterop.*
import platform.posix.*

@OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)
actual object ArkadeConfig {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    private fun configDir(): String {
        val homePtr = getenv("HOME")
        val home = homePtr?.toKString() ?: "."
        return "$home/.arkade"
    }

    private fun ensureDir(path: String) {
        memScoped {
            val st = alloc<stat>()
            if (stat(path, st.ptr) != 0) {
                // Not exists; attempt to create with mode 0700
                mkdir(path, 0x1C0.convert()) // 0o700 == 0x1C0
            }
        }
    }

    actual fun loadMemoryConfig(): MemoryConfig? {
        val dir = configDir()
        val filePath = "$dir/memory.json"
        val f = fopen(filePath, "r") ?: return null
        try {
            fseek(f, 0, SEEK_END)
            val sizeLong = ftell(f)
            if (sizeLong <= 0) return null
            fseek(f, 0, SEEK_SET)

            val size = sizeLong.toInt()
            val bytes = ByteArray(size)
            bytes.usePinned { pinned ->
                fread(pinned.addressOf(0), 1.convert(), size.convert(), f)
            }
            val text = bytes.decodeToString()
            return json.decodeFromString<MemoryConfig>(text)
        } catch (_: Throwable) {
            return null
        } finally {
            fclose(f)
        }
    }

    actual fun saveMemoryConfig(config: MemoryConfig): Boolean {
        val dir = configDir()
        ensureDir(dir)
        val filePath = "$dir/memory.json"
        val content = json.encodeToString(config)

        val f = fopen(filePath, "w") ?: return false
        try {
            val rc = fputs(content, f)
            if (rc < 0) return false
            return true
        } catch (_: Throwable) {
            return false
        } finally {
            fclose(f)
        }
    }
}
