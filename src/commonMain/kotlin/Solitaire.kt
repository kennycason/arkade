package org.example

import kotlin.random.Random

private fun colorOf(s: Suit): Int =
    when (s) {
        Suit.DIAMONDS, Suit.HEARTS -> 1 // red
        Suit.CLUBS, Suit.SPADES -> 0    // black
    }

private fun rankIndex(r: Rank): Int = when (r) {
    Rank.ACE -> 1
    Rank.TWO -> 2
    Rank.THREE -> 3
    Rank.FOUR -> 4
    Rank.FIVE -> 5
    Rank.SIX -> 6
    Rank.SEVEN -> 7
    Rank.EIGHT -> 8
    Rank.NINE -> 9
    Rank.TEN -> 10
    Rank.JACK -> 11
    Rank.QUEEN -> 12
    Rank.KING -> 13
}

data class SolCard(val card: Card, var faceUp: Boolean)

/**
 * Simple Klondike Solitaire (draw-1) model using existing Card/Deck types.
 * - 7 tableau columns; only single-card moves supported.
 * - Foundations build up by suit from Ace to King.
 * - Tableau builds down, alternating colors; empty accepts King.
 * - Draw from stock moves one card to waste; when stock empty, recycle waste into stock.
 */
class SolitaireGame(random: Random = Random.Default) {
    val stock: MutableList<Card> = mutableListOf()   // face-down
    val waste: MutableList<Card> = mutableListOf()   // face-up (top is last)
    val foundations: MutableMap<Suit, MutableList<Card>> =
        Suit.values().associateWith { mutableListOf<Card>() }.toMutableMap()
    val tableau: List<MutableList<SolCard>> = List(7) { mutableListOf<SolCard>() }

    init {
        dealFromDeck(Deck(random))
    }

    fun newGame(random: Random = Random.Default) {
        dealFromDeck(Deck(random))
    }

    private fun clearAll() {
        stock.clear()
        waste.clear()
        foundations.values.forEach { it.clear() }
        tableau.forEach { it.clear() }
    }

    private fun dealFromDeck(deck: Deck) {
        clearAll()
        // Tableau: 1..7 cards, top face-up
        for (col in 0 until 7) {
            for (i in 0..col) {
                val c = deck.draw()
                tableau[col].add(SolCard(c, faceUp = (i == col)))
            }
        }
        // Remainder to stock (face-down)
        while (deck.remaining() > 0) {
            stock.add(deck.draw())
        }
    }

    // Draw one from stock to waste. If stock empty, recycle waste back to stock.
    fun draw(): Boolean {
        return if (stock.isNotEmpty()) {
            val c = stock.removeLast()
            waste.add(c)
            true
        } else if (waste.isNotEmpty()) {
            // recycle waste back to stock (keeps order reversed to simulate flipping)
            stock.addAll(waste)
            waste.clear()
            true
        } else {
            false
        }
    }

    fun moveWasteToFoundation(): Boolean {
        val c = waste.lastOrNull() ?: return false
        if (canPlaceOnFoundation(topFoundation(c.suit), c)) {
            foundations[c.suit]!!.add(c)
            waste.removeLast()
            return true
        }
        return false
    }

    fun moveWasteToTableau(colIndex: Int): Boolean {
        if (colIndex !in 0..6) return false
        val c = waste.lastOrNull() ?: return false
        val top = topTableauCard(colIndex)?.card
        if (canPlaceOnTableau(top, c)) {
            tableau[colIndex].add(SolCard(c, faceUp = true))
            waste.removeLast()
            return true
        }
        return false
    }

    fun moveTableauToFoundation(fromCol: Int): Boolean {
        if (fromCol !in 0..6) return false
        val fromTop = tableau[fromCol].lastOrNull() ?: return false
        if (!fromTop.faceUp) return false
        val c = fromTop.card
        if (canPlaceOnFoundation(topFoundation(c.suit), c)) {
            foundations[c.suit]!!.add(c)
            tableau[fromCol].removeLast()
            flipIfNeeded(fromCol)
            return true
        }
        return false
    }

    fun moveTableauToTableau(fromCol: Int, toCol: Int): Boolean {
        if (fromCol !in 0..6 || toCol !in 0..6 || fromCol == toCol) return false
        val fromTop = tableau[fromCol].lastOrNull() ?: return false
        if (!fromTop.faceUp) return false
        val c = fromTop.card
        val targetTop = topTableauCard(toCol)?.card
        if (canPlaceOnTableau(targetTop, c)) {
            tableau[toCol].add(SolCard(c, faceUp = true))
            tableau[fromCol].removeLast()
            flipIfNeeded(fromCol)
            return true
        }
        return false
    }

    private fun flipIfNeeded(colIndex: Int) {
        val col = tableau[colIndex]
        val top = col.lastOrNull() ?: return
        if (!top.faceUp) top.faceUp = true
    }

    private fun canPlaceOnFoundation(top: Card?, c: Card): Boolean {
        if (top == null) return c.rank == Rank.ACE
        if (c.suit != top.suit) return false
        return rankIndex(c.rank) == rankIndex(top.rank) + 1
    }

    private fun canPlaceOnTableau(top: Card?, c: Card): Boolean {
        if (top == null) return c.rank == Rank.KING
        if (colorOf(c.suit) == colorOf(top.suit)) return false
        return rankIndex(c.rank) == rankIndex(top.rank) - 1
    }

    private fun topFoundation(suit: Suit): Card? = foundations[suit]!!.lastOrNull()
    private fun topTableauCard(col: Int): SolCard? = tableau[col].lastOrNull()

    fun isWin(): Boolean = foundations.values.sumOf { it.size } == 52

    fun render(): String {
        val sb = StringBuilder()
        // Top status bar
        sb.append("Stock: ").append(stock.size).append("  ")
        sb.append("Waste: ").append(waste.lastOrNull()?.toString() ?: "[]").append("  ")
        sb.append("Foundations: ")
        for (s in Suit.values()) {
            val top = foundations[s]!!.lastOrNull()
            val sym = when (s) {
                Suit.CLUBS -> "♣"
                Suit.DIAMONDS -> "♦"
                Suit.HEARTS -> "♥"
                Suit.SPADES -> "♠"
            }
            sb.append(sym).append(":").append(top?.toString() ?: "[]").append("  ")
        }
        sb.append('\n').append('\n')

        // Tableau header
        sb.append("Tableau:\n")
        sb.append("    1     2     3     4     5     6     7\n")

        val maxH = tableau.maxOf { it.size }
        for (r in 0 until maxH) {
            for (c in 0 until 7) {
                val col = tableau[c]
                val text = if (r < col.size) {
                    val sc = col[r]
                    if (sc.faceUp) sc.card.toString().padEnd(5, ' ') else "##".padEnd(5, ' ')
                } else {
                    " ".repeat(5)
                }
                sb.append(text).append("  ")
            }
            sb.append('\n')
        }
        sb.append('\n')
        sb.append("Commands: d=draw, wf, wtN, tNf, tN tM, new, help, q\n")
        return sb.toString()
    }
}

/**
 * Interactive loop for Solitaire (used by Main).
 */
fun runSolitaireLoop() {
    println()
    println("=== Solitaire (Klondike, draw-1) ===")
    var game = SolitaireGame()

    loop@ while (true) {
        Cli.redraw(game.render())
        val input = Cli.prompt("Enter command (help for commands, q to quit): ").trim().lowercase()

        when {
            input == "q" || input == "quit" -> break@loop
            input == "new" || input == "n" -> {
                game = SolitaireGame()
            }
            input == "help" || input == "h" -> {
                println("Commands:")
                println("  d           - draw one from stock (recycles waste when stock empty)")
                println("  wf          - move waste top to foundation")
                println("  wtN         - move waste top to tableau column N (1..7), e.g., wt3")
                println("  tNf         - move tableau N top card to foundation, e.g., t4f")
                println("  tN tM       - move tableau N top card to tableau M, e.g., t2 t5")
                println("  new         - new game (reshuffle/redeal)")
                println("  q           - quit to main menu")
                Cli.prompt("Press Enter to continue...")
            }
            input == "d" || input == "draw" -> {
                if (!game.draw()) println("Nothing to draw.")
            }
            input == "wf" -> {
                if (!game.moveWasteToFoundation()) println("Illegal move.")
            }
            input.startsWith("wt") -> {
                val n = input.drop(2).toIntOrNull()
                if (n == null || n !in 1..7 || !game.moveWasteToTableau(n - 1)) {
                    println("Illegal move.")
                }
            }
            input.startsWith("t") && input.endsWith("f") && input.length >= 3 -> {
                val n = input.substring(1, input.length - 1).toIntOrNull()
                if (n == null || n !in 1..7 || !game.moveTableauToFoundation(n - 1)) {
                    println("Illegal move.")
                }
            }
            input.startsWith("t") && input.contains(" ") -> {
                val parts = input.split(" ")
                val from = parts.getOrNull(0)?.drop(1)?.toIntOrNull()
                val to = parts.getOrNull(1)?.drop(1)?.toIntOrNull()
                if (from == null || to == null || from !in 1..7 || to !in 1..7 ||
                    !game.moveTableauToTableau(from - 1, to - 1)
                ) {
                    println("Illegal move.")
                }
            }
            else -> {
                println("Unknown/illegal command. Type 'help'.")
            }
        }

        if (game.isWin()) {
            Cli.redraw(game.render())
            println("Congratulations! You win.")
            val again = Cli.prompt("Play again? [y/n]: ").lowercase()
            if (again == "y" || again == "yes") {
                game = SolitaireGame()
            } else {
                break@loop
            }
        }
    }
}
