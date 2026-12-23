package mcsoc.wildlife.wildcards

import mcsoc.wildlife.WildLife
import mcsoc.wildlife.datatrackers.eventScheduler
import mcsoc.wildlife.datatrackers.gameClock
import mcsoc.wildlife.datatrackers.gameState
import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.datatrackers.playerdata.LifeState
import mcsoc.wildlife.datatrackers.playerdata.SoulboundGroup
import mcsoc.wildlife.utils.broadcastTitle
import mcsoc.wildlife.utils.inWholeTicks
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
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

val GAME_DURATION = 2.hours.inWholeTicks.toUInt()
const val TP_POINT_AWARD = 10
const val TP_DAMAGE_PERCENTAGE = 0.01

enum class SoulboundPhase(val isTPOnDamage : Boolean) {
    INACTIVE(false),
    FIRST_QUARTER(false),
    SECOND_QUARTER(false),
    THIRD_QUARTER(true),
    FOURTH_QUARTER(true)
}

val LifeState.TP_FREQUENCY_MULTIPLIER : Double get() { return when (this) {
    LifeState.Green -> 1/100000.0
    LifeState.Red -> 1/1000000.0
    LifeState.Inactive -> 0.0
} }

val SoulboundPhase.TP_COUNTDOWN_TIME : Duration get() { return when (this) {
    SoulboundPhase.FIRST_QUARTER -> 10.seconds
    SoulboundPhase.SECOND_QUARTER -> 5.seconds
    SoulboundPhase.THIRD_QUARTER -> 5.seconds
    SoulboundPhase.FOURTH_QUARTER -> 3.seconds
    else -> 1.seconds
} }

fun getTargetSoulboundPhase(ticksPassed: UInt): SoulboundPhase {
    return if (ticksPassed < 5.seconds.inWholeTicks.toUInt()) SoulboundPhase.INACTIVE
    else if (ticksPassed < GAME_DURATION / 4u) SoulboundPhase.FIRST_QUARTER
    else if (ticksPassed < GAME_DURATION * 2u / 4u) SoulboundPhase.SECOND_QUARTER
    else if (ticksPassed < GAME_DURATION * 3u / 4u) SoulboundPhase.THIRD_QUARTER
    else if (ticksPassed < GAME_DURATION) SoulboundPhase.FOURTH_QUARTER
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
    updateSoulboundGroups(level)
    updateSoulboundPhase(level)
    if (Wildcard.Soulbound.phase == SoulboundPhase.INACTIVE) return
    val soulboundGroups = level.playerData.soulboundGroups
    for (group in soulboundGroups) {
        val rand = Random.nextDouble()
        WildLife.LOGGER.info("R: $rand, ")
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
    if (Wildcard.Soulbound.phase.isTPOnDamage && !group.isTeleporting && Random.nextDouble() < TP_DAMAGE_PERCENTAGE) {
            group.isTeleporting = true
            scheduleGroupTP(level, group)
    }
}

fun shuffleSoulboundGroups(level: ServerLevel) {
    val activePlayerIDs = level.playerData.activePlayers.shuffled()
    val activeAndPresentPlayerIDs = activePlayerIDs.filter { level.getPlayerInAnyDimension(it) != null }
    val (redPlayerIDs, nonRedPlayerIDs) = activeAndPresentPlayerIDs.partition { level.playerData.getPlayerData(it).lifestate == LifeState.Red }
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
    val ticksPassed = level.gameState.ticksPassed
    WildLife.LOGGER.info("Ticks Passed: $ticksPassed, Current phase: ${Wildcard.Soulbound.phase}, Target phase: ${getTargetSoulboundPhase(ticksPassed)}")
    if (Wildcard.Soulbound.phase == getTargetSoulboundPhase(ticksPassed)) {
        return
    }
    when (getTargetSoulboundPhase(ticksPassed)) {
        SoulboundPhase.INACTIVE -> {
            broadcastTitle(level.server, Component.literal("Wildcard Deactivated"), Component.literal("The game will end shortly."))
        }
        SoulboundPhase.FIRST_QUARTER -> {
            broadcastTitle(level.server, Component.literal("Soulbound"), Component.literal("You have been soulbound to someone."))
            for (player in level.server.playerList.players) {
                player.sendSystemMessage(Component.literal("You are soulbound to ${getBoundPlayerName(level, player.uuid)}!"))
                player.sendSystemMessage(Component.literal("You will teleport randomly to your soulbound player, this happens more often the further away you are from each other."))
                player.sendSystemMessage(Component.literal("Additionally your deaths are linked to the player you are bound to, so try to keep yourselves alive!"))
            }
        }
        SoulboundPhase.SECOND_QUARTER -> {
            shuffleSoulboundGroups(level)
            broadcastTitle(level.server, Component.literal("Soulbound Reshuffled"), Component.literal("TP Countdown reduced."))
            for (player in level.server.playerList.players) {
                player.sendSystemMessage(Component.literal("You are now soulbound to ${getBoundPlayerName(level, player.uuid)}"))
                player.sendSystemMessage(Component.literal("The countdown before teleporting is now faster."))
            }
        }
        SoulboundPhase.THIRD_QUARTER -> {
            shuffleSoulboundGroups(level)
            broadcastTitle(level.server, Component.literal("Soulbound Reshuffled"), Component.literal("You may now TP when taking damage."))
            for (player in level.server.playerList.players) {
                player.sendSystemMessage(Component.literal("You are now soulbound to ${getBoundPlayerName(level, player.uuid)}"))
                player.sendSystemMessage(Component.literal("There is now a chance to teleport if you take damage."))
            }
        }
        SoulboundPhase.FOURTH_QUARTER -> {
            shuffleSoulboundGroups(level)
            broadcastTitle(level.server, Component.literal("Soulbound Reshuffled"), Component.literal("TP Countdown reduced further."))
            for (player in level.server.playerList.players) {
                player.sendSystemMessage(Component.literal("You are now soulbound to ${getBoundPlayerName(level, player.uuid)}"))
                player.sendSystemMessage(Component.literal("The countdown before teleporting is now even faster."))
            }
        }
    }
    Wildcard.Soulbound.phase = getTargetSoulboundPhase(ticksPassed)
}

private fun getBoundPlayerName(level : ServerLevel, playerID: UUID) : String {
    val boundPlayerID = level.playerData.getSoulboundPlayerID(playerID) ?: return "???"
    return level.getPlayerInAnyDimension(boundPlayerID)?.name?.string ?: "???"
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
            nextPlayer.level().dimension(), Wildcard.Soulbound.phase.TP_COUNTDOWN_TIME)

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
        2 -> getDistance(0, 1) * group.lifestate.TP_FREQUENCY_MULTIPLIER
        3 -> (getDistance(0, 1) + getDistance(0, 2) + getDistance(1, 2)) * group.lifestate.TP_FREQUENCY_MULTIPLIER / 3
        else -> 0.0
    }
}