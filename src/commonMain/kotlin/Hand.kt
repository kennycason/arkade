package org.example

data class Hand(val cards: MutableList<Card> = mutableListOf()) {

    fun add(card: Card) {
        cards.add(card)
    }

    fun clear() {
        cards.clear()
    }

    val size: Int get() = cards.size

    val total: Int
        get() = score().total

    val isBust: Boolean
        get() = total > 21

    val isBlackjack: Boolean
        get() = size == 2 && total == 21

    val isSoft: Boolean
        get() = score().isSoft

    private data class Score(val total: Int, val isSoft: Boolean)

    private fun score(): Score {
        var sum = 0
        var aceCount = 0
        for (c in cards) {
            sum += c.rank.points
            if (c.isAce) aceCount++
        }
        // Reduce Aces from 11 to 1 as needed to avoid bust
        var soft = aceCount > 0 // assume at least one Ace may be 11 initially
        var remainingAces = aceCount
        while (sum > 21 && remainingAces > 0) {
            sum -= 10 // convert one Ace from 11 to 1
            remainingAces--
        }
        // If after reductions we still have at least one Ace counted as 11, it's soft
        soft = (aceCount - remainingAces) < aceCount
        return Score(sum, soft)
    }

    override fun toString(): String = cards.joinToString(" ")
}
