fun main() {

    val startChar = 'S'
    val splitterChar = '^'

    fun splitTachyonBeams(input: List<String>, beamPositions: Set<Int>): Int {
        if (input.isEmpty()) return 0
        val nextLevel = input.first()
        val splitters = nextLevel.indices.filter { nextLevel[it] == splitterChar }
        var numberOfSplits = 0
        val newBeamPositions = beamPositions.flatMap { beamPos ->
            if (beamPos in splitters) {
                numberOfSplits++
                setOf(beamPos - 1, beamPos + 1)
            } else setOf(beamPos)
        }.toSet()
        return numberOfSplits + splitTachyonBeams(input.drop(1), newBeamPositions)
    }

    // Depth first - TOO SLOW for the real dataset! I mean, REALLY SLOW.
    fun splitQuantumTachyonBeams(input: List<String>, beamPositions: Set<Int>): Int {
        if (input.isEmpty()) return 0
        val nextLevel = input.first()
        val splitters = nextLevel.indices.filter { nextLevel[it] == splitterChar }

        val numberOfSplits = beamPositions.fold(0) { count, beamPos ->
            if (beamPos in splitters) {
                count + 1 + splitQuantumTachyonBeams(input.drop(1), setOf(beamPos - 1)) +
                        splitQuantumTachyonBeams(input.drop(1), setOf(beamPos + 1))
            } else count + splitQuantumTachyonBeams(input.drop(1), setOf(beamPos))
        }
        return numberOfSplits
    }

    // Try two - keep track of counts per position, breadth first. ZOOM
    fun splitQuantumTachyonBeams2(input: List<String>, beamPositions: Set<Int>): Long {
        return input.fold(beamPositions.associateWith { 1L } to 0L) { (currentBeams, accSplits), level ->
            val nextBeams = currentBeams.flatMap { (pos, count) ->
                if (pos in level.indices && level[pos] == splitterChar) {
                    listOf(pos - 1 to count, pos + 1 to count)
                } else {
                    listOf(pos to count)
                }
            }.groupingBy { it.first }
                .fold(0L) { acc, (_, count) -> acc + count }

            val splits = currentBeams
                .filter { (pos, _) -> pos in level.indices && level[pos] == splitterChar }
                .values.sum()

            nextBeams to accSplits + splits
        }.second
    }

    fun part1(input: List<String>): Int {
        val start = input[0].indexOfFirst { it == startChar }
        return splitTachyonBeams(input.drop(1), setOf(start));
    }

    fun part2(input: List<String>): Long {
        val start = input[0].indexOfFirst { it == startChar }
        // +1 for the initial split
        return splitQuantumTachyonBeams2(input.drop(1), setOf(start)) + 1
    }

    // Test Input
    val testInput = readInput("Day07_test")
    val part1Test = measureTimeMillis({ time, result -> println("Part1 Test ($time ms): $result") }) {
        part1(testInput)
    }
    check(part1Test == 21)

    val part2Test = measureTimeMillis({ time, result -> println("Part2 Test ($time ms): $result") }) {
        part2(testInput)
    }
    check(part2Test == 40L)

    // User Input
    val input = readInput("Day07")
    val part1 = measureTimeMillis({ time, result -> println("Part1 ($time ms): $result") }) {
        part1(input)
    }
    check(part1 == 1594)

    val part2 = measureTimeMillis({ time, result -> println("Part2 ($time ms): $result") }) {
        part2(input)
    }
    check(part2 == 15650261281478)
}
