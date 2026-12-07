package io.iskopasi.snek.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.iskopasi.snek.model.GameMatrix
import io.iskopasi.snek.model.GameObject
import io.iskopasi.snek.model.Segment
import io.iskopasi.snek.model.SnekResourceLoader
import io.iskopasi.snek.model.StepAnimator
import io.iskopasi.snek.model.StepState
import io.iskopasi.snek.model.TileSettings
import io.iskopasi.snek.model.TileType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

const val initialMapSize = 30

data class UIState(
    val score: Int,
    val snekBody: List<Segment>,
    val mapSize: Int = initialMapSize,
    val stepState: StepState,
    val imageNameMap: Map<Int, String>,
    val tileSettings: TileSettings,
    val matrix: GameMatrix,
    val characterResNames: Map<TileType, String>,
    val xOffset: Int,
    val yOffset: Int,
)


class SnekViewModel(val mapSize: Int = initialMapSize) : ViewModel() {
    private val resourceLoader = SnekResourceLoader()
    var gameObject = GameObject(size = mapSize)

    private val _state = MutableStateFlow(
        UIState(
            score = 0,
            snekBody = gameObject.snekData.body.toList(),
            mapSize = mapSize,
            stepState = StepState.Idle,
            imageNameMap = resourceLoader.calculateImageNameMap(
                gameObject.snekData.body.toList(),
                StepState.Idle
            ),
            tileSettings = gameObject.tileSettings,
            matrix = gameObject.toMatrix(),
            characterResNames = mapOf(),
            xOffset = gameObject.xOffset,
            yOffset = gameObject.yOffset,
        )
    )
    private val stepAnimator = StepAnimator()
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            stepAnimator.stepState.collect {
                update()
            }
        }
    }

    fun moveUp() {
        viewModelScope.launch {
            val (canMove, canEat) = gameObject.moveUp()
            stepAnimator.updateStepState()
            update()

            if (!canMove) {
                vibrate()
            }
        }
    }

    fun moveDown() {
        viewModelScope.launch {
            val (canMove, canEat) = gameObject.moveDown()
            stepAnimator.updateStepState()
            update()

            if (!canMove) {
                vibrate()
            }
        }
    }

    fun moveLeft() {
        viewModelScope.launch {
            val (canMove, canEat) = gameObject.moveLeft()
            stepAnimator.updateStepState()
            update()

            if (!canMove) {
                vibrate()
            }
        }
    }

    fun moveRight() {
        viewModelScope.launch {
            val (canMove, canEat) = gameObject.moveRight()
            stepAnimator.updateStepState()
            update()

            if (!canMove) {
                vibrate()
            }
        }
    }

    fun vibrate(durationMs: Long = 50L) {
        io.iskopasi.snek.platform.vibrate(durationMs)
    }

    fun onRestart() {
        viewModelScope.launch {
            gameObject = GameObject(size = mapSize)
            update()
        }
    }

    private suspend fun update() {
        val currentStepState = stepAnimator.stepState.value
        val imageNameMap = resourceLoader.calculateImageNameMap(
            gameObject.snekData.body.toList(),
            currentStepState
        )
        val matrix = gameObject.toMatrix()
        val characterResNames = gameObject.getCharacterResNames(stepState = currentStepState)

        _state.update {
            it.copy(
                score = gameObject.score,
                snekBody = gameObject.snekData.body.toList(),
                stepState = currentStepState,
                imageNameMap = imageNameMap,
                tileSettings = gameObject.tileSettings,
                matrix = matrix,
                characterResNames = characterResNames,
                xOffset = gameObject.xOffset,
                yOffset = gameObject.yOffset,
            )
        }

//        for (x in matrix.indices) {
//            for (y in matrix.indices) {
//                val tile = matrix[x][y]
//
//                if (tile.last().isCharacter)
//                    print("C".padEnd(8))
//                else
//                    print("($y,$x)".padEnd(8))
//
//            }
//            println("")
//        }
    }

    fun getTileVector(
        currentColumn: Int,
        currentRow: Int,
        displayColumns: Int,
        displayRows: Int
    ): List<TileType> {
        val matrix = state.value.matrix
        val (x, y) = getCoordinateFor(currentColumn, currentRow, displayColumns, displayRows)

        return matrix[x][y]
    }

    fun getCoordinateFor(
        currentColumn: Int,
        currentRow: Int,
        displayColumns: Int,
        displayRows: Int
    ): Pair<Int, Int> {
        val viewportXCenter = mapSize / 2 - displayColumns / 2
        val viewportYCenter = mapSize / 2 - displayRows / 2

        val x = currentColumn + viewportXCenter + gameObject.xOffset
        val y = currentRow + viewportYCenter + gameObject.yOffset

        val max = mapSize
        val fixedX = if (x >= 0)
            x % max
        else
            max - (abs(x) % max)

        val fixedY = if (x >= 0)
            y % max
        else
            max - (abs(y) % max)

        return fixedX to fixedY
    }
}