package mcsoc.wildlife.utils

import mcsoc.wildlife.datatrackers.playerData
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.player.Player

fun track(level: ServerLevel, source: Player, target: Player) {
    level.playerData.getPlayerData(source).trackedPlayer = target.uuid
}

fun untrack(level: ServerLevel, source: Player) {
    level.playerData.getPlayerData(source).trackedPlayer = null
}

