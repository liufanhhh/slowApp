package com.viruskiller.game.model

enum class CellType { EMPTY, VIRUS, CAPSULE }

enum class CapsuleDirection {
    UP, RIGHT, DOWN, LEFT;
    fun rotateClockwise(): CapsuleDirection = when (this) {
        UP -> RIGHT; RIGHT -> DOWN; DOWN -> LEFT; LEFT -> UP
    }
}

data class Cell(
    val type: CellType = CellType.EMPTY,
    val colorIndex: Int = -1,
    var id: Int = -1
) {
    fun isEmpty() = type == CellType.EMPTY
    fun isVirus() = type == CellType.VIRUS
    fun isCapsule() = type == CellType.CAPSULE
    
    companion object {
        fun empty() = Cell(CellType.EMPTY, -1, -1)
        fun virus(colorIndex: Int, id: Int) = Cell(CellType.VIRUS, colorIndex, id)
        fun capsule(colorIndex: Int, id: Int) = Cell(CellType.CAPSULE, colorIndex, id)
    }
}

data class Capsule(
    val id: Int,
    var row: Int,
    var col: Int,
    var direction: CapsuleDirection,
    val color1: Int,
    val color2: Int
) {
    fun getPositions(): Pair<Pair<Int, Int>, Pair<Int, Int>> {
        val pos1 = Pair(row, col)
        val pos2 = when (direction) {
            CapsuleDirection.UP -> Pair(row + 1, col)
            CapsuleDirection.RIGHT -> Pair(row, col + 1)
            CapsuleDirection.DOWN -> Pair(row - 1, col)
            CapsuleDirection.LEFT -> Pair(row, col - 1)
        }
        return Pair(pos1, pos2)
    }
    
    fun rotate() = Capsule(id, row, col, direction.rotateClockwise(), color1, color2)
    fun move(dr: Int, dc: Int) = Capsule(id, row + dr, col + dc, direction, color1, color2)
}

data class Virus(val id: Int, val row: Int, val col: Int, val colorIndex: Int)

data class LevelConfig(
    val level: Int, val cols: Int, val rows: Int,
    val virusRows: Int, val virusCount: Int, val colorCount: Int,
    val fallSpeed: Long, val name: String
) {
    companion object {
        fun get(level: Int) = when (level) {
            1 -> LevelConfig(1, 6, 12, 3, 12, 3, 800L, "入门")
            2 -> LevelConfig(2, 6, 12, 4, 16, 3, 750L, "初学")
            3 -> LevelConfig(3, 6, 14, 5, 20, 4, 700L, "简单")
            4 -> LevelConfig(4, 8, 14, 5, 24, 4, 650L, "基础")
            5 -> LevelConfig(5, 8, 14, 6, 30, 5, 600L, "普通")
            6 -> LevelConfig(6, 8, 16, 6, 36, 5, 550L, "中等")
            7 -> LevelConfig(7, 8, 16, 7, 42, 6, 500L, "困难")
            8 -> LevelConfig(8, 10, 16, 7, 48, 6, 450L, "挑战")
            9 -> LevelConfig(9, 10, 16, 8, 56, 7, 400L, "高难")
            10 -> LevelConfig(10, 10, 18, 8, 64, 8, 350L, "最终")
            else -> LevelConfig(level, 10, 18, 8, 64, 8, 300L, "无尽")
        }
    }
}
