package io.iskopasi.snek.model

import io.iskopasi.snek.utils.disableFood
import io.iskopasi.snek.utils.disableTrees
import io.iskopasi.snek.utils.noClip
import kotlin.math.abs

typealias GameMatrix = Array<Array<List<TileType>>>


data class Point(val x: Int, val y: Int)

data class Segment(
    val point: Point,
    var prevPoint: Point? = null
) {
    fun getDirection(): Direction {
        if (prevPoint == null) {
            return Direction.Right
        } else {
            val dx = point.x - prevPoint!!.x
            val dy = point.y - prevPoint!!.y

            return when {
                dx > 0 -> Direction.Right
                dx < 0 -> Direction.Left
                dy > 0 -> Direction.Down
                dy < 0 -> Direction.Up
                else -> Direction.Right
            }
        }
    }
}

class SnekData(val size: Int) {
    val body: ArrayDeque<Segment> = ArrayDeque<Segment>()

    init {
        initBody(size = size)
    }

    fun initBody(size: Int) {
        val center = (size / 2f).toInt()

        val segment1 = Segment(
            point = Point(center + 1, center),
            prevPoint = Point(center, center)
        )
        val segment2 = Segment(
            point = Point(center, center),
            prevPoint = Point(center - 1, center)
        )
        val segment3 = Segment(
            point = Point(center - 1, center),
            prevPoint = null
        )

//        val segment1 = Segment(
//            point = Point(15, 15),
//            prevPoint = null
//        )
//        val segment2 = Segment(
//            point = Point(16, 15),
//            prevPoint = null
//        )
//        val segment3 = Segment(
//            point = Point(17, 15),
//            prevPoint = null
//        )

        println("Char at: center: ${center}")

        body.add(segment1)
        body.add(segment2)
        body.add(segment3)
    }

    private fun moveOrGrow(newX: Int, newY: Int, addNewSegment: Boolean) {
        if (addNewSegment) {
            addSegment(newX, newY)
        } else {
            move(newX, newY)
        }
    }

    fun move(x: Int, y: Int) {
        body.removeLast()

        val point = when {
            x < 0 -> Point(size - 1, y)
            x >= size -> Point(0, y)
            y < 0 -> Point(x, size - 1)
            y >= size -> Point(x, 0)
            else -> Point(x, y)
        }

        addSegment(newX = point.x, newY = point.y)

        println("move: $point")

        for (segment in body) {
            println(segment)
        }
    }

    fun moveRight(addNewSegment: Boolean) {
        val head = body.first().point

        val newX = head.x + 1
        val newY = head.y

        moveOrGrow(newX, newY, addNewSegment)
    }

    fun moveLeft(addNewSegment: Boolean) {
        val head = body.first().point

        val newX = head.x - 1
        val newY = head.y

        moveOrGrow(newX, newY, addNewSegment)
    }

    fun moveUp(addNewSegment: Boolean) {
        val head = body.first().point

        val newX = head.x
        val newY = head.y - 1

        moveOrGrow(newX, newY, addNewSegment)
    }

    fun moveDown(addNewSegment: Boolean) {
        val head = body.first().point

        val newX = head.x
        val newY = head.y + 1

        moveOrGrow(newX, newY, addNewSegment)
    }

    private fun isFood(newX: Int, newY: Int, foodSet: MutableSet<Point>): Boolean {
        return foodSet.contains(Point(newX, newY))
    }

    private fun addSegment(newX: Int, newY: Int) {
        val segment = Segment(
            point = Point(newX, newY),
            prevPoint = body.first().point
        )
        body.addFirst(segment)
    }

    fun getCharacter(x: Int, y: Int): TileType {
        body.forEachIndexed { index, segment ->
            if (segment.point.x == x && segment.point.y == y) {
                return charTypeMap[index] ?: TileType.None
            }
        }

        return TileType.None
    }

    fun getSegment(tileType: TileType): Segment? {
        val characterIndex = charIndexMap[tileType] ?: -1
        return body.getOrNull(characterIndex)
    }

    fun getCharacterResNames(stepState: StepState): Map<TileType, String> {
        val characterResNames = mutableMapOf<TileType, String>()

        println("==> body.size: ${body.size}")
        for (i in body.indices) {
            val segment = body[i]
            val tileType = charTypeMap[i] ?: TileType.None
            if (tileType != TileType.None) {
                val direction = segment.getDirection()
                val resName =
                    "${tileType.resName}_${direction.name.lowercase()}_${stepState.name.lowercase()}"

                characterResNames[tileType] = resName

                println("==> $resName")
            }
        }

        return characterResNames
    }
}

class GameObject(val size: Int) {
    val snekData: SnekData by lazy { getSnekData(size = size) }
    val tileSettings =
        TileSettings(
            mapSize = size,
            snekData = snekData,
            disableTrees = disableTrees,
            disableFood = disableFood
        )
    var score: Int = 0
    var xOffset: Int = 0
    var yOffset: Int = 0

    private fun getSnekData(size: Int): SnekData {
        val snekData = SnekData(size = size)

        return snekData
    }

    private fun modXOffset(value: Int) {
        xOffset += value

        xOffset = if (xOffset >= 0)
            xOffset % size
        else
            size - (abs(xOffset) % size)
    }

    private fun modYOffset(value: Int) {
        yOffset += value

        yOffset = if (yOffset >= 0)
            yOffset % size
        else
            size - (abs(yOffset) % size)
    }


    private fun canMove(direction: Direction): Boolean {
        val (nextX, nextY) = getNextCoord(direction)

        return noClip || !tileSettings.isWallAt(nextX, nextY)
    }

    private fun canEat(direction: Direction): Boolean {
        val (nextX, nextY) = getNextCoord(direction)

        return tileSettings.isConsumableAt(nextX, nextY)
    }

    private fun getSafeCoordinateValue(value: Int, max: Int): Int {
        return if (value < 0)
            max + value % max
        else
            value % max
    }

    private fun getNextCoord(direction: Direction): Pair<Int, Int> {
        val coords = snekData.body.first().point

        return when (direction) {
            Direction.Down -> {
                val nextX = coords.x
                val nextY = coords.y + 1

                getSafeCoordinateValue(nextX, size) to getSafeCoordinateValue(nextY, size)
            }

            Direction.Up -> {
                val nextX = coords.x
                val nextY = coords.y - 1

                getSafeCoordinateValue(nextX, size) to getSafeCoordinateValue(nextY, size)
            }

            Direction.Left -> {
                val nextX = coords.x - 1
                val nextY = coords.y

                getSafeCoordinateValue(nextX, size) to getSafeCoordinateValue(nextY, size)
            }

            Direction.Right -> {
                val nextX = coords.x + 1
                val nextY = coords.y

                getSafeCoordinateValue(nextX, size) to getSafeCoordinateValue(nextY, size)
            }
        }
    }

    private fun eat(direction: Direction) {
        val (x, y) = getNextCoord(direction)

        tileSettings.eat(x, y)
    }

    fun moveRight(): Pair<Boolean, Boolean> {
        val canMove = canMove(Direction.Right)
        val canEat = canEat(Direction.Right)

        if (canMove) {
            if (canEat) {
                eat(Direction.Right)
            }

            snekData.moveRight(addNewSegment = canEat)


            modXOffset(1)

            if (canEat) {
                score++
            }
        }

        return canMove to canEat
    }

    fun moveLeft(): Pair<Boolean, Boolean> {
        val canMove = canMove(Direction.Left)
        val canEat = canEat(Direction.Left)

        if (canMove) {
            if (canEat) {
                eat(Direction.Left)
            }

            snekData.moveLeft(addNewSegment = canEat)

            modXOffset(-1)

            if (canEat) {
                score++
            }
        }

        return canMove to canEat
    }

    fun moveUp(): Pair<Boolean, Boolean> {
        val canMove = canMove(Direction.Up)
        val canEat = canEat(Direction.Up)

        if (canMove) {
            if (canEat) {
                eat(Direction.Up)
            }

            snekData.moveUp(addNewSegment = canEat)

            modYOffset(-1)

            if (canEat) {
                score++
            }
        }

        return canMove to canEat
    }

    fun moveDown(): Pair<Boolean, Boolean> {
        val canMove = canMove(Direction.Down)
        val canEat = canEat(Direction.Down)

        if (canMove) {
            if (canEat) {
                eat(Direction.Down)
            }

            snekData.moveDown(addNewSegment = canEat)

            modYOffset(1)

            if (canEat) {
                score++
            }
        }

        return canMove to canEat
    }

    fun toMatrix(): GameMatrix {
        val matrix = Array(size) {
            Array(size) {
                emptyList<TileType>()
            }
        }

        for (x in 0..<size) {
            for (y in 0..<size) {
                val vector = mutableListOf<TileType>()

                val grassType = tileSettings.getGrassAt(x, y)
                val topItem = tileSettings.getTopItem(x, y)

                vector.add(grassType) // Add grass tile first
                if (topItem != TileType.None)
                    vector.add(topItem)

                matrix[x][y] = vector
            }
        }

        return matrix
    }

    fun getCharacterResNames(stepState: StepState): Map<TileType, String> =
        snekData.getCharacterResNames(stepState = stepState)

}