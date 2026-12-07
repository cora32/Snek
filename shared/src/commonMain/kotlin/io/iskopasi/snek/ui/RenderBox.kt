package io.iskopasi.snek.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import io.iskopasi.snek.model.TileType
import io.iskopasi.snek.utils.isDebug


fun ContentDrawScope.drawTiles(
    tm: TextMeasurer,
    resMap: Map<TileType, ImageBitmap>,
    characterResMap: Map<TileType, ImageBitmap>,
    step: Int,
    displayRows: Int,
    displayColumns: Int,
    screenCenter: Offset,
    getTileVector: (Int, Int, Int, Int) -> List<TileType>,
    getCoordinates: (Int, Int, Int, Int) -> Pair<Int, Int>,
) {
    val viewportOffsetX = (step * displayColumns) / 2
    val viewportOffsetY = (step * displayRows) / 2

    for (column in 0..<displayColumns) {
        val left = (step * column)
        val right = (step * (column + 1))
        val tileWidth = right - left

        for (row in 0..<displayRows) {
            val top = (step * row)
            val bottom = (step * (row + 1))
            val tileHeight = bottom - top

            val tileVector =
                getTileVector(
                    column,
                    row,
                    displayColumns,
                    displayRows
                )

            for (tileType in tileVector) {
                val bitmap = if (tileType.isCharacter) {
                    characterResMap[tileType]
                } else
                    resMap[tileType]

                bitmap?.let {
                    val fixedX = left + screenCenter.x.toInt() - viewportOffsetX
                    val fixedY = top + screenCenter.y.toInt() - viewportOffsetY

                    drawImage(
                        image = bitmap,
                        dstOffset = IntOffset(
                            fixedX,
                            fixedY,
                        ),
                        dstSize = IntSize(tileWidth, tileHeight)
                    )
                }
            }

            // ===========================
            if (isDebug) {
                val (x, y) = getCoordinates(
                    column,
                    row,
                    displayColumns,
                    displayRows
                )

                val textLayoutResult = tm.measure(
                    text = "$x,$y",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 8.sp
                    )
                )

                drawText(
                    textLayoutResult = textLayoutResult,
                    topLeft = Offset(x = left.toFloat(), y = top.toFloat())
                )
            }
        }
    }
}