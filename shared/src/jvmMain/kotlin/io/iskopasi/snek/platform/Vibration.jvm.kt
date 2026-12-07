package io.iskopasi.snek.platform

actual fun vibrate(durationMs: Long) {
    // No vibration hardware on desktop JVM
}
