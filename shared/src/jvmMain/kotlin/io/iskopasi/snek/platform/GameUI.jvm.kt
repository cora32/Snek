package io.iskopasi.snek.platform

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.iskopasi.snek.ui.Controls
import io.iskopasi.snek.ui.gameUI
import io.iskopasi.snek.ui.loadDynamicRes
import io.iskopasi.snek.ui.loadResMap
import io.iskopasi.snek.viewmodel.SnekViewModel
import org.jetbrains.compose.resources.stringResource
import snek.shared.generated.resources.Res
import snek.shared.generated.resources.score


@Composable
actual fun GameUI(modifier: Modifier, viewModel: SnekViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    val resMap = loadResMap()
    val characterResMap = loadDynamicRes(characterResNameMap = state.characterResNames)
    val textMeasurer = rememberTextMeasurer()

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { keyEvent ->
                keyEvent.type == KeyEventType.KeyDown && when (keyEvent.key) {
                    Key.W, Key.DirectionUp -> {
                        viewModel.moveUp()
                        true
                    }

                    Key.S, Key.DirectionDown -> {
                        viewModel.moveDown()
                        true
                    }

                    Key.A, Key.DirectionLeft -> {
                        viewModel.moveLeft()
                        true
                    }

                    Key.D, Key.DirectionRight -> {
                        viewModel.moveRight()
                        true
                    }

                    else -> false
                }
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xff241401))
                .gameUI(
                    step = 50,
                    mapSize = state.mapSize,
                    textMeasurer = textMeasurer,
                    resMap = resMap,
                    characterResMap = characterResMap,
                    getTileVector = viewModel::getTileVector,
                    getCoordinates = viewModel::getCoordinateFor,
                ),
        )
        Text(
            stringResource(Res.string.score, state.score),
            fontSize = 19.sp,
            color = Color.White,
            modifier = Modifier.padding(16.dp)
                .background(Color(0xaa000000), shape = RoundedCornerShape(32.dp))
                .align(Alignment.TopCenter)
                .padding(16.dp)
        )

        Controls(
            modifier = Modifier.padding(bottom = 8.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Color(0xaa000000),
                    shape = RoundedCornerShape(64.dp)
                ),
            onUp = viewModel::moveUp,
            onDown = viewModel::moveDown,
            onLeft = viewModel::moveLeft,
            onRight = viewModel::moveRight,
            onRestart = viewModel::onRestart
        )
    }
}