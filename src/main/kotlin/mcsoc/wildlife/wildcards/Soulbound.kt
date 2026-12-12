package mcsoc.wildlife.wildcards

import mcsoc.wildlife.datatrackers.eventScheduler
import mcsoc.wildlife.datatrackers.gameevents.GameEvent
import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.datatrackers.playerdata.SoulboundGroup
import mcsoc.wildlife.utils.sendSound
import mcsoc.wildlife.utils.sendTitle
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import java.util.UUID
import kotlin.collections.chunked
import kotlin.random.Random
import kotlin.time.Duration.Companion.seconds

val TP_POINT_AWARD = 100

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
    updateSoulboundGroups(level)
    val soulboundGroups = level.playerData.soulboundGroups
    for (group in soulboundGroups) {
        if (!group.isTeleporting && Random.nextDouble() < calculateGroupTPFrequency(level, group))
            group.isTeleporting = true
            scheduleGroupTP(level, group)
    }
}

fun onDeathSoulbound(level: ServerLevel, killed: ServerPlayer) {
    val group = level.playerData.getSoulboundPlayerGroup(killed.uuid) ?: return
    if (!group.isDying) {
        group.isDying = true
        for (uuid in group.playerIDs) {
            val player = level.getPlayerByUUID(uuid)
            if (player != null) {
                player.kill(level)
                player.sendSystemMessage(Component.literal("Oops! Seems like the person you were soulbound to has died."))
            } else {
                // will do impending death here later
            }
        }
        group.isDying = false
    }
}

private fun shuffleSoulboundGroups(level: ServerLevel) {
    val activePlayerIDs = level.playerData.activePlayers.shuffled()
    val soulboundGroups = level.playerData.soulboundGroups
    soulboundGroups.clear()
    soulboundGroups.addAll(groupPlayerIDs(activePlayerIDs))
}

// updates soulbound groups to pair up any new players
private fun updateSoulboundGroups(level: ServerLevel) {
    val playerData = level.playerData
    val activePlayerIDs = playerData.activePlayers.shuffled()
    val soulboundGroups = playerData.soulboundGroups
    soulboundGroups.removeAll { it.size != 2 }
    val unpairedPlayerIDs = activePlayerIDs.filter { playerData.getSoulboundPlayerGroup(it) == null }
    soulboundGroups.addAll(groupPlayerIDs(unpairedPlayerIDs))
}

private fun groupPlayerIDs(playerIDs: List<UUID>): List<SoulboundGroup> {
    val soulboundGroups = mutableListOf<SoulboundGroup>()
    if (playerIDs.size % 2 == 0) {
        for (pair in playerIDs.chunked(2)) {
            soulboundGroups.add(SoulboundGroup(pair))
        }
    } else if (playerIDs.size > 1) {
        for (pair in playerIDs.dropLast(3).chunked(2)) {
            soulboundGroups.add(SoulboundGroup(pair))
        }
        // (Thoust Worms aren't the only Battle Throuple in town Nowe...)
        soulboundGroups.add(SoulboundGroup(playerIDs.takeLast(3)))
    }
    return soulboundGroups
}

private fun scheduleGroupTP(level: ServerLevel, group: SoulboundGroup) {
    for (playerID in group.playerIDs) {
        val player = level.getPlayerByUUID(playerID) ?: continue
        val nextPlayerID = level.playerData.getSoulboundPlayerID(playerID) ?: continue
        val nextPos = level.getPlayerByUUID(nextPlayerID)?.position() ?: continue
        level.eventScheduler.queueEvent(GameEvent.PlayerTPEvent(10.seconds, playerID, nextPos))
        if (player is ServerPlayer) {
            player.sendSound(SoundEvents.NOTE_BLOCK_BIT.value())
            val nextPlayerName = level.getPlayerByUUID(nextPlayerID)?.name?.string ?: "???"
            player.sendTitle(Component.literal("Teleport incoming!"),
                Component.literal("You will teleport to $nextPlayerName."))
        }
    }

}

private fun calculateGroupTPFrequency(level: ServerLevel, group: SoulboundGroup): Double {
    val positions = group.playerIDs.map { level.getPlayerByUUID(it)?.position() }.filterNotNull()
    // gets list of distances between unique position pairs
    val distances = positions.flatMapIndexed { index, pos1 -> positions.subList(index + 1, group.size).map { pos2 -> pos1.distanceTo(pos2) } }
    val meanDistance = distances.sum() / distances.size
    return meanDistance / 100000 // this function should probably be tweaked a lot with testig
}