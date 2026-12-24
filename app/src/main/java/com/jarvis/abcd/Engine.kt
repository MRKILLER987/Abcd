package com.jarvis.abcd

class Engine(path: String) {
    private val process = ProcessBuilder(path).redirectErrorStream(true).start()
    private val input = process.outputStream.bufferedWriter()
    private val output = process.inputStream.bufferedReader()

    init {
        send("uci"); readUntil("uciok")
        send("isready"); readUntil("readyok")
    }

    private fun send(command: String) { input.write(command + "\n"); input.flush() }

    private fun readUntil(start: String): List<String> {
        val lines = mutableListOf<String>()
        while (true) {
            val line = output.readLine() ?: throw IllegalStateException("Engine band ho gaya")
            lines.add(line)
            if (line.startsWith(start)) return lines
        }
    }

    private fun position(moves: List<String>) =
        send("position startpos" + if (moves.isEmpty()) "" else " moves " + moves.joinToString(" "))

    fun legal(moves: List<String>): List<String> {
        position(moves)
        send("go perft 1")
        val move = Regex("^([a-h][1-8][a-h][1-8][qrbn]?): .*")
        return readUntil("Nodes searched").mapNotNull { move.find(it)?.groupValues?.get(1) }
    }

    fun best(moves: List<String>): String {
        position(moves)
        send("go movetime 1000")
        return readUntil("bestmove").last().split(" ")[1]
    }

    fun close() = process.destroy()
}
