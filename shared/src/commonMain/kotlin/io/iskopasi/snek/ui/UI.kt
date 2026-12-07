package io.iskopasi.snek.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.iskopasi.snek.model.Point
import io.iskopasi.snek.model.ResName
import io.iskopasi.snek.model.Segment
import io.iskopasi.snek.model.TileSettings
import io.iskopasi.snek.model.TileType
import io.iskopasi.snek.model.TreeType
import io.iskopasi.snek.utils.WALL
import io.iskopasi.snek.utils.loadBitmapByName
import org.jetbrains.compose.resources.imageResource
import snek.shared.generated.resources.Res
import snek.shared.generated.resources.apu
import snek.shared.generated.resources.grass_01
import snek.shared.generated.resources.grass_02
import snek.shared.generated.resources.grass_03
import snek.shared.generated.resources.grass_white_flower
import snek.shared.generated.resources.grass_yellow_flower
import snek.shared.generated.resources.tree_01_green
import snek.shared.generated.resources.tree_02_sakura
import snek.shared.generated.resources.tree_03_snow_pine
import kotlin.math.min


@Composable
fun Controls(
    modifier: Modifier = Modifier,
    onUp: () -> Unit = {},
    onDown: () -> Unit = {},
    onLeft: () -> Unit = {},
    onRight: () -> Unit = {},
    onRestart: () -> Unit = {},
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onRestart
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "Restart",
                tint = Color.White
            )
        }
        Spacer(modifier = Modifier.size(16.dp))
        Box(
            modifier = Modifier.size(150.dp).padding(vertical = 16.dp)
                .background(
                    color = Color(0x00444444),
                    CircleShape
                )
        ) {
            IconButton(
                modifier = Modifier.align(Alignment.TopCenter),
                onClick = onUp
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Up",
                    tint = Color.White
                )
            }
            IconButton(
                modifier = Modifier.align(Alignment.CenterEnd),
                onClick = onRight
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Right",
                    tint = Color.White
                )
            }
            IconButton(
                modifier = Modifier.align(Alignment.BottomCenter),
                onClick = onDown
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Down",
                    tint = Color.White
                )
            }
            IconButton(
                modifier = Modifier.align(Alignment.CenterStart),
                onClick = onLeft
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Left",
                    tint = Color.White
                )
            }
        }
    }
}

fun Modifier.gameUI(
    step: Int,
    mapSize: Int,
    textMeasurer: TextMeasurer,
    resMap: Map<TileType, ImageBitmap>,
    characterResMap: Map<TileType, ImageBitmap>,
    getTileVector: (Int, Int, Int, Int) -> List<TileType>,
    getCoordinates: (Int, Int, Int, Int) -> Pair<Int, Int>,
): Modifier {
    return this.drawWithCache {
        val displayRows = min((size.height / step + 1).toInt(), mapSize - 1)
        val displayColumns = min((size.width / step + 1).toInt(), mapSize - 1)
        val screenCenter = size.center

        onDrawWithContent {
            drawTiles(
                tm = textMeasurer,
                resMap = resMap,
                characterResMap = characterResMap,
                step = step,
                displayRows = displayRows,
                displayColumns = displayColumns,
                screenCenter = screenCenter,
                getTileVector = getTileVector,
                getCoordinates = getCoordinates,
            )
        }
    }
}

@Composable
fun loadDynamicRes(characterResNameMap: Map<TileType, String>): Map<TileType, ImageBitmap> {
    val bitmapMapState = produceState(
        initialValue = emptyMap(),
        keys = arrayOf(characterResNameMap)
    ) {
        value = characterResNameMap.mapNotNull { (tile, name) ->
            val bitmap = loadBitmapByName(name)
            if (bitmap != null) tile to bitmap else null
        }.toMap()
    }
    return bitmapMapState.value
}

@Composable
fun loadResMap(): Map<TileType, ImageBitmap> {
    val g1 = imageResource(Res.drawable.grass_01)
    val g2 = imageResource(Res.drawable.grass_02)
    val g3 = imageResource(Res.drawable.grass_03)
    val gwf = imageResource(Res.drawable.grass_white_flower)
    val gyf = imageResource(Res.drawable.grass_yellow_flower)
    val tree1 = imageResource(Res.drawable.tree_01_green)
    val tree2 = imageResource(Res.drawable.tree_02_sakura)
    val tree3 = imageResource(Res.drawable.tree_03_snow_pine)
    val apu = imageResource(Res.drawable.apu)

    val state = produceState(
        initialValue = emptyMap(),
        keys = arrayOf(Unit)
    ) {
        val map = mutableMapOf<TileType, ImageBitmap>()

        map[TileType.Grass1] = g1
        map[TileType.Grass2] = g2
        map[TileType.Grass3] = g3
        map[TileType.GrassYellowFlower] = gyf
        map[TileType.GrassWhiteFlower] = gwf
        map[TileType.Tree1] = tree1
        map[TileType.Tree2] = tree2
        map[TileType.Tree3] = tree3
        map[TileType.Apu] = apu

        value = map
    }

    return state.value
}

fun ContentDrawScope.drawSnek(
    brushBody: SolidColor,
    brushHead: SolidColor,
    snekBody: List<Segment>,
    step: Float,
    imageBitmapMap: Map<Int, ImageBitmap>
) {
    val radius = step / 3
    val offset = step / 2f

    for (i in snekBody.size - 1 downTo 0) {
        val segment = snekBody[i]
        val image = imageBitmapMap[i]

        if (image == null) {
            drawCircle(
                brush = if (i == 0) brushHead else brushBody,
                radius = radius,
                center = Offset(
                    offset + segment.point.x * step,
                    offset + segment.point.y * step
                )
            )
        } else {
            val row = segment.point.y
            val col = segment.point.x

            val top = (row * step).toInt()
            val bottom = ((row + 1) * step).toInt()
            val tileHeight = bottom - top

            val left = (col * step).toInt()
            val right = ((col + 1) * step).toInt()
            val tileWidth = right - left

            drawImage(
                image = image,
                dstOffset = IntOffset(left, top),
                dstSize = IntSize(tileWidth, tileHeight)
            )
        }
    }
}

fun ContentDrawScope.drawFood(
    brush: SolidColor,
    foodPoints: Set<Point>,
    step: Float,
    apuImage: ImageBitmap
) {
    for (food in foodPoints) {
        val row = food.y
        val col = food.x

        val top = (row * step).toInt()
        val bottom = ((row + 1) * step).toInt()
        val tileHeight = bottom - top

        val left = (col * step).toInt()
        val right = ((col + 1) * step).toInt()
        val tileWidth = right - left

        drawImage(
            image = apuImage,
            dstOffset = IntOffset(left, top),
            dstSize = IntSize(tileWidth, tileHeight)
        )
    }
}

private fun ContentDrawScope.drawNet(
    brush: SolidColor,
    generalBitmapMap: Map<ResName, ImageBitmap>,
    tileSettings: TileSettings,
    mapSize: Int,
    step: Float
) {
    var tileIndex = 0
    val treeRes = when (tileSettings.treeType) {
        TreeType.Tree1 -> ResName.Tree1
        TreeType.Tree2 -> ResName.Tree2
        TreeType.Tree3 -> ResName.Tree3
    }

    for (row in 0 until mapSize) {
        val top = (row * step).toInt()
        val bottom = ((row + 1) * step).toInt()
        val tileHeight = bottom - top

        for (col in 0 until mapSize) {
            val left = (col * step).toInt()
            val right = ((col + 1) * step).toInt()
            val tileWidth = right - left
            tileIndex++

            val grassImage = when {
                tileSettings.yellowFlowerIndices.contains(tileIndex) -> generalBitmapMap[ResName.GrassYellowFlower]
                tileSettings.whiteFlowerIndices.contains(tileIndex) -> generalBitmapMap[ResName.GrassWhiteFlower]
                else -> when {
                    (tileIndex) % tileSettings.grassTile1Index == 0 -> generalBitmapMap[ResName.Grass1]
                    (tileIndex) % tileSettings.grassTile2Index == 0 -> generalBitmapMap[ResName.Grass2]
                    else -> generalBitmapMap[ResName.Grass3]
                }
            }

            // Floor
            grassImage?.let {
                drawImage(
                    image = it,
                    dstOffset = IntOffset(left, top),
                    dstSize = IntSize(tileWidth, tileHeight)
                )
            }

            // Wall
            if (tileSettings.treeMaze[col][row] == WALL) {
                val wallResource = generalBitmapMap[treeRes]

                wallResource?.let {
                    drawImage(
                        image = it,
                        dstOffset = IntOffset(left, top),
                        dstSize = IntSize(tileWidth, tileHeight)
                    )
                }
            }

        }
    }

    for (i in 0..mapSize) {
        // horizontal line
        drawLine(
            brush = brush,
            start = Offset(0f, i * step),
            end = Offset(size.width, i * step),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )

        // vertical line
        drawLine(
            brush = brush,
            start = Offset(i * step, 0f),
            end = Offset(i * step, size.height),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
    }
}
