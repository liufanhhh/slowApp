package com.viruskiller.game.engine

import com.viruskiller.game.model.*
import kotlin.random.Random

class GameEngine(private val config: LevelConfig, random: Random = Random.Default) {
    private val grid = Array(config.rows) { Array(config.cols) { Cell.empty() } }
    private var currentCapsule: Capsule? = null
    private var nextCapsule: Capsule? = null
    private var capsuleId = 0
    private var virusId = 0
    private var score = 0
    private var combo = 0
    private var gameOver = false
    private var victory = false
    private val colors: List<Int>
    
    var onScoreChange: ((Int) -> Unit)? = null
    var onVirusChange: ((Int) -> Unit)? = null
    var onGameOver: (() -> Unit)? = null
    var onVictory: (() -> Unit)? = null
    
    init {
        colors = (0..7).shuffled(random).take(config.colorCount)
        initGame(random)
    }
    
    private fun initGame(random: Random) {
        grid.forEachIndexed { r, row -> row.forEachIndexed { c, _ -> grid[r][c] = Cell.empty() } }
        score = 0; combo = 0; gameOver = false; victory = false; capsuleId = 0; virusId = 0
        
        // Generate viruses
        val positions = mutableListOf<Pair<Int, Int>>()
        for (r in config.rows - config.virusRows until config.rows)
            for (c in 0 until config.cols) positions.add(Pair(r, c))
        positions.shuffled(random).take(config.virusCount).forEach { (r, c) ->
            grid[r][c] = Cell.virus(colors.random(random), virusId++)
        }
        
        spawnCapsule(random)
        onScoreChange?.invoke(score)
        onVirusChange?.invoke(countViruses())
    }
    
    private fun spawnCapsule(random: Random): Boolean {
        val next = nextCapsule ?: Capsule(capsuleId++, 0, config.cols / 2, CapsuleDirection.UP, 
            colors.random(random), colors.random(random)).also { nextCapsule = it }
        generateNextCapsule(random)
        val (p1, p2) = next.getPositions()
        return if (canPlace(p1.first, p1.second, p2.first, p2.second)) {
            currentCapsule = next; true
        } else { gameOver = true; onGameOver?.invoke(); false }
    }
    
    private fun generateNextCapsule(random: Random) {
        nextCapsule = Capsule(capsuleId++, 0, config.cols / 2, CapsuleDirection.UP,
            colors.random(random), colors.random(random))
    }
    
    private fun canPlace(r1: Int, c1: Int, r2: Int, c2: Int): Boolean =
        r1 in 0 until config.rows && r2 in 0 until config.rows &&
        c1 in 0 until config.cols && c2 in 0 until config.cols &&
        grid[r1][c1].isEmpty() && grid[r2][c2].isEmpty()
    
    private fun isEmpty(r: Int, c: Int) = r in 0 until config.rows && c in 0 until config.cols && grid[r][c].isEmpty()
    
    fun getCapsule() = currentCapsule
    fun getNextCapsule() = nextCapsule
    fun getGrid() = grid
    fun getScore() = score
    fun isOver() = gameOver
    fun isWon() = victory
    fun getColors() = colors
    fun getSpeed() = config.fallSpeed
    
    fun move(dc: Int): Boolean {
        val cap = currentCapsule ?: return false
        val moved = cap.move(0, dc)
        val (p1, p2) = moved.getPositions()
        return if (canPlace(p1.first, p1.second, p2.first, p2.second)) { currentCapsule = moved; true } else false
    }
    
    fun rotate(): Boolean {
        val cap = currentCapsule ?: return false
        val rotated = cap.rotate()
        val (p1, p2) = rotated.getPositions()
        if (canPlace(p1.first, p1.second, p2.first, p2.second)) { currentCapsule = rotated; return true }
        // Wall kick
        val kicked = if (p1.second < 0 || p2.second < 0) rotated.move(0, 1)
                     else if (p1.second >= config.cols || p2.second >= config.cols) rotated.move(0, -1)
                     else return false
        val (k1, k2) = kicked.getPositions()
        return if (canPlace(k1.first, k1.second, k2.first, k2.second)) { currentCapsule = kicked; true } else false
    }
    
    fun fall(): Boolean {
        val cap = currentCapsule ?: return false
        val dropped = cap.move(1, 0)
        val (p1, p2) = dropped.getPositions()
        return if (p1.first < config.rows && p2.first < config.rows && 
                   isEmpty(p1.first, p1.second) && isEmpty(p2.first, p2.second)) {
            currentCapsule = dropped; true
        } else { place(); false }
    }
    
    fun hardDrop() { while (fall()) {} }
    
    private fun place() {
        val cap = currentCapsule ?: return
        val (p1, p2) = cap.getPositions()
        grid[p1.first][p1.second] = Cell.capsule(cap.color1, cap.id)
        grid[p2.first][p2.second] = Cell.capsule(cap.color2, cap.id)
        combo = 0
        processMatches()
        val viruses = countViruses()
        onVirusChange?.invoke(viruses)
        if (viruses == 0) { victory = true; onVictory?.invoke(); return }
        if (grid[0].any { !it.isEmpty() }) { gameOver = true; onGameOver?.invoke(); return }
        spawnCapsule(Random.Default)
    }
    
    private fun processMatches() {
        while (true) {
            val matches = findMatches()
            if (matches.isEmpty()) break
            combo++
            score += matches.size * 10 * (1 shl (combo - 1)) + if (matches.size > 4) (matches.size - 4) * 20 else 0
            onScoreChange?.invoke(score)
            matches.forEach { (r, c) -> grid[r][c] = Cell.empty() }
            applyGravity()
        }
    }
    
    private fun findMatches(): Set<Pair<Int, Int>> {
        val matches = mutableSetOf<Pair<Int, Int>>()
        // Horizontal
        for (r in 0 until config.rows) {
            var c = 0
            while (c < config.cols) {
                if (!grid[r][c].isEmpty()) {
                    val color = grid[r][c].colorIndex
                    val line = mutableListOf<Pair<Int, Int>>()
                    var cc = c
                    while (cc < config.cols && !grid[r][cc].isEmpty() && grid[r][cc].colorIndex == color) {
                        line.add(Pair(r, cc++))
                    }
                    if (line.size >= 4) matches.addAll(line)
                    c = cc
                } else c++
            }
        }
        // Vertical
        for (c in 0 until config.cols) {
            var r = 0
            while (r < config.rows) {
                if (!grid[r][c].isEmpty()) {
                    val color = grid[r][c].colorIndex
                    val line = mutableListOf<Pair<Int, Int>>()
                    var rr = r
                    while (rr < config.rows && !grid[rr][c].isEmpty() && grid[rr][c].colorIndex == color) {
                        line.add(Pair(rr++, c))
                    }
                    if (line.size >= 4) matches.addAll(line)
                    r = rr
                } else r++
            }
        }
        return matches
    }
    
    private fun applyGravity() {
        for (c in 0 until config.cols) {
            val cells = mutableListOf<Cell>()
            for (r in config.rows - 1 downTo 0) {
                if (!grid[r][c].isEmpty()) { cells.add(grid[r][c]); grid[r][c] = Cell.empty() }
            }
            cells.forEachIndexed { i, cell -> grid[config.rows - 1 - i][c] = cell }
        }
    }
    
    private fun countViruses(): Int {
        var count = 0
        grid.forEach { row -> row.forEach { if (it.isVirus()) count++ } }
        return count
    }
    
    fun reset() { initGame(Random.Default) }
}
