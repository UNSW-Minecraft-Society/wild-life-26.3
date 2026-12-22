package mcsoc.wildlife.datatrackers.dragondata

import java.util.*

interface DragonDataExposer {
    val attackers: MutableMap<UUID, Float>
    var killed: Boolean
}

internal interface DragonDataHolder : DragonDataExposer {
    override var attackers: MutableMap<UUID, Float>
    override var killed: Boolean
}