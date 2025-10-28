package org.example

import kotlinx.serialization.Serializable

@Serializable
data class MemoryConfig(
    val rows: Int,
    val cols: Int
)

expect object ArkadeConfig {
    fun loadMemoryConfig(): MemoryConfig?
    fun saveMemoryConfig(config: MemoryConfig): Boolean
}
