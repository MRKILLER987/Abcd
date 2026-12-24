package com.jarvis.abcd

import kotlin.math.abs

object Board {
    val START = ("rnbqkbnr" + "pppppppp" + "........".repeat(4) + "PPPPPPPP" + "RNBQKBNR").toCharArray()

    fun square(s: String) = (8 - (s[1] - '0')) * 8 + (s[0] - 'a')

    fun apply(board: CharArray, move: String): CharArray {
        val b = board.copyOf()
        val from = square(move.substring(0, 2))
        val to = square(move.substring(2, 4))
        val piece = b[from]
        // en passant
        if (piece.lowercaseChar() == 'p' && from % 8 != to % 8 && b[to] == '.') b[from / 8 * 8 + to % 8] = '.'
        // castling
        if (piece.lowercaseChar() == 'k' && abs(to % 8 - from % 8) == 2) {
            val rookFrom = from / 8 * 8 + if (to > from) 7 else 0
            b[(from + to) / 2] = b[rookFrom]
            b[rookFrom] = '.'
        }
        b[to] = if (move.length == 5) {
            if (piece.isUpperCase()) move[4].uppercaseChar() else move[4]
        } else piece
        b[from] = '.'
        return b
    }

    // w = safed, b = kala, . = khaali
    fun colors(b: CharArray) = String(CharArray(64) {
        if (b[it] == '.') '.' else if (b[it].isUpperCase()) 'w' else 'b'
    })
}
