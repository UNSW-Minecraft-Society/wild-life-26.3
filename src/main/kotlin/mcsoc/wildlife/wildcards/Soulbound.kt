package mcsoc.wildlife.wildcards

import mcsoc.wildlife.WildLife
import mcsoc.wildlife.datatrackers.eventScheduler
import mcsoc.wildlife.datatrackers.gameClock
import mcsoc.wildlife.datatrackers.gameState
import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.datatrackers.playerdata.LifeState
import mcsoc.wildlife.datatrackers.playerdata.SoulboundGroup
import mcsoc.wildlife.utils.broadcastTitle
import mcsoc.wildlife.utils.sendSound
import mcsoc.wildlife.utils.sendTitle
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import java.util.UUID
import kotlin.collections.chunked
import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds

val GAME_DURATION = 1.hours
const val TP_POINT_AWARD = 10
const val TP_DAMAGE_PERCENTAGE = 0.01
val TP_FREQUENCY_MULTIPLIER = { lifeState : LifeState -> when (lifeState) {
    LifeState.Green -> 1/100000.0
    LifeState.Red -> 1/1000000.0
    LifeState.Inactive -> 0.0
} }

val TP_COUNTDOWN_TIME = { phase : SoulboundPhase -> when (phase) {
    SoulboundPhase.FIRST_HALF -> 7.seconds
    SoulboundPhase.SECOND_HALF -> 4.seconds
    SoulboundPhase.INACTIVE -> 1.seconds
} }

enum class SoulboundPhase {
    INACTIVE, FIRST_HALF, SECOND_HALF
}

fun getTargetSoulboundPhase(gameTime: Duration): SoulboundPhase {
    return if (gameTime < 0.seconds) SoulboundPhase.INACTIVE
    else if (gameTime < GAME_DURATION / 2) SoulboundPhase.FIRST_HALF
    else if (gameTime < GAME_DURATION) SoulboundPhase.SECOND_HALF
    else SoulboundPhase.INACTIVE
}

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
//    if (Wildcard.Soulbound.phase == SoulboundPhase.INACTIVE) return
    updateSoulboundGroups(level)
    updateSoulboundPhase(level)
    val soulboundGroups = level.playerData.soulboundGroups
    for (group in soulboundGroups) {
        val rand = Random.nextDouble()
        WildLife.LOGGER("R: $rand, ")
        if (!group.isTeleporting && rand < calculateGroupTPFrequency(level, group)) {
            group.isTeleporting = true
            scheduleGroupTP(level, group)
        }
    }
}

fun onDeathSoulbound(level: ServerLevel, killed: ServerPlayer) {
    val group = level.playerData.getSoulboundPlayerGroup(killed.uuid) ?: return
    if (!group.isDying) {
        group.isDying = true
        group.lifestate = LifeState.Red
        for (uuid in group.playerIDs) {
            val player = level.getPlayerInAnyDimension(uuid)
            if (player != null && uuid != killed.uuid) {
                player.kill(level)
                player.sendSystemMessage(Component.literal("Oops! Seems like you were soulbound to ${killed.name.string} who has died."))
            }
        }
        level.eventScheduler.queueSoulboundDeathCooldown(killed.uuid, 1.seconds)
    }
}

fun onPlayerDamagedSoulbound(level: ServerLevel, damaged: ServerPlayer) {
    val group = level.playerData.getSoulboundPlayerGroup(damaged.uuid) ?: return
    if (!group.isTeleporting && Random.nextDouble() < TP_DAMAGE_PERCENTAGE) {
//        if (Wildcard.Soulbound.phase == SoulboundPhase.SECOND_HALF && !group.isTeleporting && Random.nextDouble() < TP_DAMAGE_PERCENTAGE) {
            group.isTeleporting = true
            scheduleGroupTP(level, group)
    }
}

fun shuffleSoulboundGroups(level: ServerLevel) {
    val activePlayerIDs = level.playerData.activePlayers.shuffled()
    val (redPlayerIDs, nonRedPlayerIDs) = activePlayerIDs.partition { level.playerData.getPlayerData(it).lifestate == LifeState.Red }
    val soulboundGroups = level.playerData.soulboundGroups
    soulboundGroups.clear()
    soulboundGroups.addAll(groupPlayerIDs(nonRedPlayerIDs, LifeState.Green))
    soulboundGroups.addAll(groupPlayerIDs(redPlayerIDs, LifeState.Red))
}

// updates soulbound groups to pair up any new players
fun updateSoulboundGroups(level: ServerLevel) {
    val playerData = level.playerData
    val activePlayerIDs = playerData.activePlayers.shuffled()
    val (redPlayerIDs, nonRedPlayerIDs) = activePlayerIDs.partition { level.playerData.getPlayerData(it).lifestate == LifeState.Red }
    val soulboundGroups = playerData.soulboundGroups
    soulboundGroups.removeAll { it.size != 2 }
    val unpairedPlayerIDs = nonRedPlayerIDs.filter { playerData.getSoulboundPlayerGroup(it) == null }
    if (unpairedPlayerIDs.size == 1) {
        val lastGroup = soulboundGroups.last()
        soulboundGroups.remove(lastGroup)
        soulboundGroups.add(SoulboundGroup(lastGroup.playerIDs.plus(unpairedPlayerIDs[0]), lastGroup.isTeleporting, lastGroup.isDying))
    }
    soulboundGroups.addAll(groupPlayerIDs(unpairedPlayerIDs, LifeState.Green))
}

fun updateSoulboundPhase(level: ServerLevel) {
    val wildcard = level.gameState.activeCard
    if (wildcard !is Wildcard || wildcard != Wildcard.Soulbound) return
    val gameTime = level.gameClock.time
    WildLife.LOGGER.info("Game Time: $gameTime, Current phase: ${Wildcard.Soulbound.phase}, Target phase: ${getTargetSoulboundPhase(gameTime)}")
    if (Wildcard.Soulbound.phase == getTargetSoulboundPhase(gameTime)) {
        return
    }
    when (getTargetSoulboundPhase(gameTime)) {
        SoulboundPhase.INACTIVE -> {
            broadcastTitle(level.server, Component.literal("Wildcard Deactivated"))
        }
        SoulboundPhase.FIRST_HALF -> {
            broadcastTitle(level.server, Component.literal("Wildcard Activated"), Component.literal("You have been soulbound to someone."))
        }
        SoulboundPhase.SECOND_HALF -> {
            broadcastTitle(level.server, Component.literal("Soulbindings Reshuffled"), Component.literal("TP Countdown reduced."))
            shuffleSoulboundGroups(level)
        }
    }
    Wildcard.Soulbound.phase = getTargetSoulboundPhase(gameTime)
}

private fun groupPlayerIDs(playerIDs: List<UUID>, lifeState: LifeState = LifeState.Green): List<SoulboundGroup> {

    val soulboundGroups = mutableListOf<SoulboundGroup>()
    if (playerIDs.size % 2 == 0) {
        for (pair in playerIDs.chunked(2)) {
            soulboundGroups.add(SoulboundGroup(pair))
        }
    } else if (playerIDs.size > 1) {
        for (pair in playerIDs.dropLast(3).chunked(2)) {
            soulboundGroups.add(SoulboundGroup(pair, false, false, lifeState))
        }
        // (Thoust Worms aren't the only Battle Throuple in town Nowe...)
        soulboundGroups.add(SoulboundGroup(playerIDs.takeLast(3), false, false, lifeState))
    }
    return soulboundGroups
}

fun scheduleGroupTP(level: ServerLevel, group: SoulboundGroup) {
    for (playerID in group.playerIDs) {
        val player = level.getPlayerInAnyDimension(playerID) ?: continue
        val nextPlayerID = level.playerData.getSoulboundPlayerID(playerID) ?: continue
        val nextPlayer = level.getPlayerInAnyDimension(nextPlayerID) ?: continue

        level.eventScheduler.queuePlayerTPCountdown(playerID, nextPlayer.position(),
            nextPlayer.level().dimension(), 4.seconds)
//        level.eventScheduler.queuePlayerTPCountdown(playerID, nextPlayer.position(),
//            nextPlayer.level().dimension(), TP_COUNTDOWN_TIME(Wildcard.Soulbound.phase))

        if (player is ServerPlayer) {
            player.sendSound(SoundEvents.NOTE_BLOCK_BIT.value())
            val nextPlayerName = level.getPlayerInAnyDimension(nextPlayerID)?.name?.string ?: "???"
            player.sendTitle(Component.literal("Teleport incoming!"),
                Component.literal("You will teleport to $nextPlayerName."))
        }
    }

}

private fun calculateGroupTPFrequency(level: ServerLevel, group: SoulboundGroup): Double {
    val groupPlayers = group.playerIDs.mapNotNull { level.getPlayerInAnyDimension(it) }
    val getDistance = { i: Int, j: Int -> groupPlayers[i].distanceTo(groupPlayers[j]) }
    return when (groupPlayers.size) {
        2 -> getDistance(0, 1) * TP_FREQUENCY_MULTIPLIER(group.lifestate)
        3 -> (getDistance(0, 1) + getDistance(0, 2) + getDistance(1, 2)) * TP_FREQUENCY_MULTIPLIER(group.lifestate) / 3
        else -> 0.0
    }
}