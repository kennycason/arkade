package org.example

import kotlin.random.Random

enum class CellState { Hidden, Revealed, Matched }

data class MemoryCell(val emoji: String, var state: CellState = CellState.Hidden)

object MemoryEmojis {
    // At least 32 unique emojis for an 8x8 board (32 pairs)
    val DEFAULT: List<String> = listOf(
        "🐶","🐱","🐭","🐹","🐰","🦊","🐻","🐼",
        "🐨","🐯","🦁","🐮","🐷","🐸","🐵","🐔",
        "🐧","🐦","🐤","🐣","🦆","🦅","🦉","🦇",
        "🐺","🐗","🐴","🦄","🐝","🦋","🐞","🐢",
        "🐍","🦎","🦂","🐙","🐠","🐬","🐳","🦈",
        "⭐","🍎","🍊","🍋","🍉","🍇","🍓","🍒"
    )
}

class MemoryGame(
    val rows: Int = 8,
    val cols: Int = 8,
    emojis: List<String> = MemoryEmojis.DEFAULT,
    random: Random = Random.Default
) {
    private val board: MutableList<MutableList<MemoryCell>>

    init {
        require(rows > 0 && cols > 0) { "rows and cols must be positive" }
        require((rows * cols) % 2 == 0) { "Grid must have an even number of cells" }
        val pairs = (rows * cols) / 2
        require(emojis.size >= pairs) { "Need at least $pairs unique emojis" }

        val pool = emojis.take(pairs)
        val deck = mutableListOf<String>().apply {
            for (e in pool) {
                add(e)
                add(e)
            }
        }
        deck.shuffle(random)

        var i = 0
        board = MutableList(rows) {
            MutableList(cols) {
                MemoryCell(deck[i++], CellState.Hidden)
            }
        }
    }

    fun isComplete(): Boolean = board.all { row -> row.all { it.state == CellState.Matched } }

    fun parseCoord(input: String): Pair<Int, Int>? {
        val s = input.trim().uppercase()
        if (s.isEmpty()) return null
        val rowChar = s.first()
        val row = rowChar - 'A'
        val colStr = s.drop(1)
        val col = colStr.toIntOrNull()?.minus(1) ?: return null
        if (row !in 0 until rows || col !in 0 until cols) return null
        return row to col
    }

    fun canReveal(r: Int, c: Int): Boolean = board[r][c].state == CellState.Hidden

    fun reveal(r: Int, c: Int): MemoryCell? {
        val cell = board[r][c]
        return if (cell.state == CellState.Hidden) {
            cell.state = CellState.Revealed
            cell
        } else null
    }

    fun hide(r: Int, c: Int) {
        val cell = board[r][c]
        if (cell.state == CellState.Revealed) {
            cell.state = CellState.Hidden
        }
    }

    fun match(a: Pair<Int, Int>, b: Pair<Int, Int>): Boolean {
        val (ar, ac) = a
        val (br, bc) = b
        val ca = board[ar][ac]
        val cb = board[br][bc]
        if (ca.state == CellState.Revealed && cb.state == CellState.Revealed && ca.emoji == cb.emoji) {
            ca.state = CellState.Matched
            cb.state = CellState.Matched
            return true
        }
        return false
    }

    fun render(): String {
        val sb = StringBuilder()
        // Header
        sb.append("   ")
        for (c in 1..cols) {
            sb.append(c.toString().padStart(2, ' ')).append(' ')
        }
        sb.append('\n')
        // Rows
        for (r in 0 until rows) {
            sb.append(('A' + r)).append("  ")
            for (c in 0 until cols) {
                val cell = board[r][c]
                val disp = when (cell.state) {
                    CellState.Hidden -> "■"
                    CellState.Revealed, CellState.Matched -> cell.emoji
                }
                sb.append(disp).append(' ')
            }
            sb.append('\n')
        }
        return sb.toString()
    }
}
