package org.example

enum class Outcome {
    PLAYER_BLACKJACK,
    PLAYER_WIN,
    DEALER_WIN,
    PUSH
}

class BlackjackGame(
    private val deck: Deck = Deck()
) {
    val player = Hand()
    val dealer = Hand()

    fun newRound() {
        player.clear()
        dealer.clear()
        ensureDeck()
        // initial deal: player, dealer, player, dealer
        player.add(deck.draw())
        dealer.add(deck.draw())
        player.add(deck.draw())
        dealer.add(deck.draw())
    }

    private fun ensureDeck() {
        // If the deck is getting low, reshuffle a fresh deck
        if (deck.remaining() < 15) {
            // For this simple game with one deck, continue; many rounds are possible.
        }
    }

    fun playerHit(): Card {
        val c = deck.draw()
        player.add(c)
        return c
    }

    fun dealerPlayStandOnSoft17() {
        // Dealer stands on all 17 (including soft 17)
        while (dealer.total < 17) {
            dealer.add(deck.draw())
        }
        // If you wanted dealer to hit on soft 17, use:
        // while (dealer.total < 17 || (dealer.total == 17 && dealer.isSoft)) { ... }
    }

    fun evaluate(): Outcome {
        // Natural blackjacks
        val playerBJ = player.isBlackjack
        val dealerBJ = dealer.isBlackjack
        if (playerBJ && dealerBJ) return Outcome.PUSH
        if (playerBJ) return Outcome.PLAYER_BLACKJACK
        if (dealerBJ) return Outcome.DEALER_WIN

        // Bust checks
        if (player.isBust) return Outcome.DEALER_WIN
        if (dealer.isBust) return Outcome.PLAYER_WIN

        // Compare totals
        return when {
            player.total > dealer.total -> Outcome.PLAYER_WIN
            player.total < dealer.total -> Outcome.DEALER_WIN
            else -> Outcome.PUSH
        }
    }
}

object Cli {
    fun prompt(prompt: String): String {
        print(prompt)
        return readlnOrNull()?.trim().orEmpty()
    }

    fun showHands(dealer: Hand, player: Hand, hideDealerHole: Boolean) {
        if (hideDealerHole && dealer.size >= 2) {
            val shown = dealer.cards.first()
            println("Dealer: $shown [hidden]")
        } else {
            println("Dealer: ${dealer} (total=${dealer.total})")
        }
        println("Player: ${player} (total=${player.total})")
        println()
    }

    // ANSI helpers to update screen by replacing previous text
    fun clearScreen() {
        // Move cursor home and clear entire screen
        print("\u001B[H\u001B[2J")
    }

    fun redraw(content: String) {
        clearScreen()
        println(content)
    }

    fun promptInt(prompt: String, min: Int, max: Int): Int? {
        val s = prompt(prompt)
        val v = s.toIntOrNull() ?: return null
        if (v < min || v > max) return null
        return v
    }
}
