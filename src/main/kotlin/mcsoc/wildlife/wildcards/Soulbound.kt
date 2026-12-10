package mcsoc.wildlife.wildcards

import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.datatrackers.playerdata.SoulboundGroup
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import kotlin.math.sqrt

fun initSoulbound(level: ServerLevel) {
    level.playerData.soulboundGroups.clear()
}

fun startSoulbound(level: ServerLevel) {
    shuffleSoulboundGroups(level)
}

fun endSoulbound(level: ServerLevel) {
    level.playerData.soulboundGroups.clear()
}

fun terminateSoulbound(level: ServerLevel) {
    level.playerData.soulboundGroups.clear()
}

fun tickSoulbound(level: ServerLevel) {
    val soulboundGroups = level.playerData.soulboundGroups
}

fun onDeathSoulbound(level: ServerLevel, killed: ServerPlayer) {
    val group = level.playerData.getSoulboundPlayerGroup(killed.uuid) ?: return
    for (uuid in group.playerIDs) {
        val player = level.getPlayerByUUID(uuid)
        if (player != null) {
            player.kill(level)
            player.sendSystemMessage(Component.literal("Oops! seems like the person you were soulbound to has died"))
        } else {
            // will do impending death here
        }
    }
}

private fun shuffleSoulboundGroups(level: ServerLevel) {
    val activePlayerIDs = level.playerData.activePlayers.shuffled()
    val soulboundGroups = level.playerData.soulboundGroups
    soulboundGroups.clear()
    if (activePlayerIDs.size % 2 == 0) {
        for (pair in activePlayerIDs.chunked(2)) {
            soulboundGroups.add(SoulboundGroup(pair, false))
        }
    } else if (activePlayerIDs.size > 1) {
        for (pair in activePlayerIDs.dropLast(3).chunked(2)) {
            soulboundGroups.add(SoulboundGroup(pair, false))
        }
        // (Thoust Worms aren't the only Battle Throuple in town Nowe...)
        soulboundGroups.add(SoulboundGroup(activePlayerIDs.takeLast(3), true))
    }
}

private fun calculateGroupTPFrequency(level: ServerLevel, group: SoulboundGroup): Double {
    val positions = group.playerIDs.map { level.getPlayerByUUID(it)?.position() }.filterNotNull()
    // gets list of distances between unique position pairs
    val distances = positions.flatMapIndexed { index, pos1 -> positions.subList(index + 1, group.size).map { pos2 -> pos1.distanceTo(pos2) } }
    val meanDistance = distances.sum() / distances.size
    return meanDistance / 5000 // this function should probably be tweaked a lot with testig
}