package mcsoc.wildlife.eventhandlers

import mcsoc.wildlife.datatrackers.dragonData
import mcsoc.wildlife.datatrackers.gameState
import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.gameeffects.broadcastTeamOfPlayer
import mcsoc.wildlife.utils.PlayerTracker
import mcsoc.wildlife.utils.PlayerTracker.canTrack
import mcsoc.wildlife.utils.PlayerTracker.untrack
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.boss.enderdragon.EnderDragon
import java.util.UUID


// percentage of killed player's score awarded for kill
const val KILL_CREDIT = 0.1

fun registerDeathEvents() {
    fun playerDeathEvent(killed: ServerPlayer, source: DamageSource) {
        val level = killed.level()
        val killedData = level.playerData.getPlayerData(killed)

        val killer = source.entity
        level.gameState.activeCard?.onPlayerKill(level, killed, source.entity as? ServerPlayer)
        if (killer is ServerPlayer) {
            val killerData = level.playerData.getPlayerData(killer)
            if (killerData.lifestate.getsPointsForKill(killedData.lifestate) == true &&
                killerData.pointsThisRound < killedData.pointsThisRound
            ) {
                killerData.pointsThisRound += (killedData.pointsThisRound * KILL_CREDIT).toInt()
            }

            // run some onKill
        }

        // run some onDeath that displays title and stuff

        killedData.let{
            val next = it.lifestate.next ?: return@let
            it.lifestate = next

            for (activePlayerId in level.playerData.activePlayers) {
                val activePlayer: ServerPlayer = level.server.playerList.getPlayer(activePlayerId) ?: continue

                activePlayer.broadcastTeamOfPlayer(killed, next)
            }
        }

        killedData.trackingPlayers.forEach {
            val tracker = (level.getPlayerInAnyDimension(it) ?: return@forEach) as ServerPlayer
            when (val res = tracker.canTrack(killed)) {
                is PlayerTracker.TrackableResult.Error -> {
                    tracker.untrack()
                    tracker.sendSystemMessage(Component.literal("The player you were tracking is no longer trackable."))
                    tracker.sendSystemMessage(Component.literal(res.message))
                }
                else -> {}
            }
        }
    }

    fun dragonDeathEvent(dragon: EnderDragon, source: DamageSource) {
        val level = dragon.level() as ServerLevel

        if (level.dragonData.killed) return

        level.dragonData.killed = true

        var attackers : List<Pair<UUID, Float>> = level.dragonData.attackers.toList()
        attackers = attackers.sortedByDescending { it.second }
        var message = "\n - Dragon Damage Leaderboard - \n"
        for (i in attackers.indices) {
            val attacker = attackers[i].first
            val attackerName = level.getPlayerInAnyDimension(attacker)?.scoreboardName ?: "Offline Player"
            var points = 0
            when (i) {
                // change points as needed
                0 -> points = 2000
                1 -> points = 1500
                2 -> points = 1000
                else -> points = 500
            }
            message += "${(i + 1)}: $attackerName scored $points points!\n"
            level.playerData.getPlayerData(attacker).scorePoints(points)
        }

        level.players().forEach { it.sendSystemMessage(Component.literal(message)) }
    }

    ServerLivingEntityEvents.AFTER_DEATH.register { killed, source ->
        when (killed) {
            is ServerPlayer -> playerDeathEvent(killed, source)
            is EnderDragon -> dragonDeathEvent(killed, source)
        }
    }
}



