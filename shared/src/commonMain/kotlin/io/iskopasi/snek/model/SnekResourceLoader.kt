package io.iskopasi.snek.model


enum class TileType(val resName: String = "", val isCharacter: Boolean = false) {
    Tree1,
    Tree2,
    Tree3,
    Grass1,
    Grass2,
    Grass3,
    GrassWhiteFlower,
    GrassYellowFlower,
    Apu,
    Cirno("cirno_sprite", true),
    Daiyousei("daiyousei", true),
    Rumia("rumia", true),
    None;
}

enum class Direction {
    Up,
    Down,
    Left,
    Right
}

enum class StepState {
    Left,
    Right,
    Idle
}

enum class ResName {
    Grass1,
    Grass2,
    Grass3,
    GrassWhiteFlower,
    GrassYellowFlower,
    Tree1,
    Tree2,
    Tree3,
}

val charTypeMap = mapOf(
    0 to TileType.Cirno,
    1 to TileType.Daiyousei,
    2 to TileType.Rumia,
)

val charIndexMap = mapOf(
    TileType.Cirno to 0,
    TileType.Daiyousei to 1,
    TileType.Rumia to 2,
)

class SnekResourceLoader {
    fun calculateImageNameMap(
        segments: List<Segment>,
        stepState: StepState,
    ): Map<Int, String> {
        val result = mutableMapOf<Int, String>()

        for (i in segments.indices) {
            val segment = segments[i]

//            if (charTypeMap[i] == null)
//                error("Missing enum for $i-th segment!")

            val characterName = charTypeMap[i]?.resName
            val direction = segment.getDirection()

            result[i] =
                "${characterName}_${direction.name.lowercase()}_${stepState.name.lowercase()}"
        }

        return result
    }
}