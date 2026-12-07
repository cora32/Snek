package io.iskopasi.snek.platform

import platform.AudioToolbox.AudioServicesPlaySystemSound
import platform.AudioToolbox.kSystemSoundID_Vibrate

actual fun vibrate(durationMs: Long) {
    AudioServicesPlaySystemSound(kSystemSoundID_Vibrate)
}
