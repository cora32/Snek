package io.iskopasi.snek.platform

import web.navigator.navigator

actual fun vibrate(durationMs: Long) {
    navigator.vibrate(arrayOf(durationMs.toInt()))
}
