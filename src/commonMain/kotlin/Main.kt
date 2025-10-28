package org.example

fun main() {
    println("=== Kotlin/Native Games ===")
    mainMenuLoop()
    println("Goodbye!")
}

private fun mainMenuLoop() {
    while (true) {
        println()
        println("-- Main Menu --")
        println("1) Blackjack")
        println("2) Poker")
        println("3) Memory")
        println("q) Quit")
        when (Cli.prompt("Select option: ").lowercase()) {
            "1", "b", "blackjack" -> runBlackjack()
            "2", "p", "poker" -> runPoker()
            "3", "m", "memory" -> runMemory()
            "q", "quit", "exit" -> return
            else -> println("Invalid selection. Please choose 1, 2, 3, or q.")
        }
    }
}

private fun runPoker() {
    println()
    println("-- Poker --")
    println("Poker mode is not implemented yet. Coming soon!")
}

private fun runMemory() {
    println()
    // Load saved defaults or fall back to 8x8
    val saved = ArkadeConfig.loadMemoryConfig()
    var rows = saved?.rows ?: 8
    var cols = saved?.cols ?: 8

    val maxPairs = MemoryEmojis.DEFAULT.size
    val maxCells = maxPairs * 2

    // Clamp invalid saved values
    if (rows <= 0 || cols <= 0 || (rows * cols) % 2 != 0 || (rows * cols) > maxCells || rows > 26) {
        rows = 8
        cols = 8
    }

    println("=== Memory ===")
    println("Current board size: ${rows}x${cols} (type 'new' to change, 'q' to quit)")

    var playing = true
    while (playing) {
        var game = MemoryGame(rows, cols)
        var first: Pair<Int, Int>? = null

        while (!game.isComplete()) {
            // Render board and prompt
            Cli.redraw("-- Memory ${rows}x${cols} --\n" + game.render())
            val promptText = if (first == null)
                "Pick first cell (e.g., A1), 'new' to resize, or 'q' to quit: "
            else
                "Pick second cell (e.g., B2), 'new' to resize, or 'q' to quit: "
            val input = Cli.prompt(promptText).trim().lowercase()

            if (input == "q" || input == "quit") {
                // Exit Memory mode
                return
            }

            if (input == "n" || input == "new") {
                // Prompt for dimensions and validate
                val newRows = Cli.promptInt("Height (rows, 1-26): ", 1, 26)
                val newCols = Cli.promptInt("Width (cols, 1-$maxCells): ", 1, maxCells)
                if (newRows == null || newCols == null) {
                    println("Invalid numbers.")
                    continue
                }
                val cells = newRows * newCols
                if (cells % 2 != 0) {
                    println("Rows x Cols must be an even number of cells.")
                    continue
                }
                if (cells > maxCells) {
                    println("Too large for available emoji set. Max cells: $maxCells.")
                    continue
                }
                rows = newRows
                cols = newCols
                ArkadeConfig.saveMemoryConfig(MemoryConfig(rows, cols))
                // Start a fresh board with new size
                game = MemoryGame(rows, cols)
                first = null
                Cli.redraw("-- Memory ${rows}x${cols} --\n" + game.render())
                continue
            }

            val coord = game.parseCoord(input)
            if (coord == null) {
                val endRowChar = ('A' + (rows - 1))
                println("Invalid coordinate. Use A-$endRowChar with 1-$cols, e.g., B4.")
                continue
            }
            val (r, c) = coord
            if (!game.canReveal(r, c)) {
                println("Cell already revealed. Choose another.")
                continue
            }

            game.reveal(r, c)
            Cli.redraw("-- Memory ${rows}x${cols} --\n" + game.render())

            if (first == null) {
                first = coord
            } else {
                val matched = game.match(first!!, coord)
                Cli.redraw("-- Memory ${rows}x${cols} --\n" + game.render())
                if (!matched) {
                    // Brief pause to show mismatch, then hide again
                    Cli.prompt("Not a match. Press Enter to continue...")
                    game.hide(first!!.first, first!!.second)
                    game.hide(r, c)
                }
                first = null
            }
        }

        // Completed
        Cli.redraw("-- Memory ${rows}x${cols} --\n" + game.render())
        println("All matched! You win.")
        val again = Cli.prompt("Play another Memory round? [y/n]: ").lowercase()
        playing = again == "y" || again == "yes"
    }
}

private fun runBlackjack() {
    println()
    println("=== Blackjack ===")
    val game = BlackjackGame()

    var playing = true
    while (playing) {
        println()
        println("-- New Round --")
        game.newRound()

        // Show initial hands (hide dealer hole card)
        Cli.showHands(game.dealer, game.player, hideDealerHole = true)

        var outcome: Outcome? = null

        // Check for naturals
        if (game.player.isBlackjack || game.dealer.isBlackjack) {
            println("Checking for natural blackjack...")
            Cli.showHands(game.dealer, game.player, hideDealerHole = false)
            outcome = game.evaluate()
        } else {
            // Player turn
            player@ while (true) {
                val choice = Cli.prompt("Hit or Stand? [h/s]: ").lowercase()
                when (choice) {
                    "h", "hit" -> {
                        val card = game.playerHit()
                        println("You drew: $card")
                        if (game.player.isBust) {
                            println("You busted with ${game.player.total}.")
                            outcome = Outcome.DEALER_WIN
                            break@player
                        }
                        Cli.showHands(game.dealer, game.player, hideDealerHole = true)
                    }
                    "s", "stand" -> {
                        break@player
                    }
                    else -> {
                        println("Enter 'h' to hit or 's' to stand.")
                    }
                }
            }

            if (outcome == null) {
                // Dealer turn
                println()
                println("Dealer reveals and plays...")
                Cli.showHands(game.dealer, game.player, hideDealerHole = false)
                game.dealerPlayStandOnSoft17()
                Cli.showHands(game.dealer, game.player, hideDealerHole = false)
                outcome = game.evaluate()
            }
        }

        // Show result
        when (outcome) {
            Outcome.PLAYER_BLACKJACK -> println("Blackjack! You win.")
            Outcome.PLAYER_WIN -> println("You win.")
            Outcome.DEALER_WIN -> println("Dealer wins.")
            Outcome.PUSH -> println("Push.")
        }

        val again = Cli.prompt("Play another Blackjack round? [y/n]: ").lowercase()
        playing = again == "y" || again == "yes"
    }
}
