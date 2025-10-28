package org.example

import kotlin.random.Random

class Deck(private val random: Random = Random.Default) {
    private val cards: MutableList<Card> = buildList {
        for (s in Suit.values()) {
            for (r in Rank.values()) {
                add(Card(s, r))
            }
        }
    }.toMutableList()

    init {
        shuffle()
    }

    fun shuffle() {
        cards.shuffle(random)
    }

    fun draw(): Card {
        if (cards.isEmpty()) throw IllegalStateException("The deck is empty")
        return cards.removeLast()
    }

    fun remaining(): Int = cards.size
}
