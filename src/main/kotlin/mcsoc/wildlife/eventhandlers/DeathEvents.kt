package mcsoc.wildlife.eventhandlers

import mcsoc.wildlife.datatrackers.gameState
import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.utils.PlayerTracker
import mcsoc.wildlife.utils.PlayerTracker.canTrack
import mcsoc.wildlife.utils.PlayerTracker.untrack
import mcsoc.wildlife.utils.TrackableResult
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket
import net.minecraft.server.level.ServerPlayer


// percentage of killed player's score awarded for kill
const val KILL_CREDIT = 0.1

fun registerPlayerDeathEvent() {
    ServerLivingEntityEvents.AFTER_DEATH.register{ killed, source ->
        if (killed !is ServerPlayer) return@register
        val level = killed.level()
        val killedData = level.playerData.getPlayerData(killed)
        
        val killer = source.entity
        level.gameState.activeCard?.onPlayerKill(level, killed, source.entity as? ServerPlayer)
        if (killer is ServerPlayer) {
            val killerData = level.playerData.getPlayerData(killer)
            val killPoints = (killedData.pointsThisRound * KILL_CREDIT).toInt()
            if (killerData.lifestate.getsPointsForKill(killedData.lifestate) == true &&
                killerData.pointsThisRound < killedData.pointsThisRound &&
                killPoints > killerData.killPointsThisRound
            ) {
                killerData.pointsThisRound += (killPoints - killerData.killPointsThisRound)
                killerData.killPointsThisRound = killPoints
            }
            
            // run some onKill
        }
        
        // run some onDeath that displays title and stuff
        
        killedData.let{
            val next = it.lifestate.next ?: return@let
            it.lifestate = next
            
            for (activePlayerId in level.playerData.activePlayers) {
                val activePlayer: ServerPlayer = level.server.playerList.getPlayer(activePlayerId) ?: continue
            }
        }

        killedData.trackingPlayers.forEach {
            val tracker = (level.getPlayerInAnyDimension(it) ?: return@forEach) as ServerPlayer
            when (val res = tracker.canTrack(killed)) {
                is TrackableResult.Error -> {
                    tracker.untrack()
                    tracker.sendSystemMessage(Component.literal("The player you were tracking is no longer trackable."))
                    tracker.sendSystemMessage(Component.literal(res.message))
                }
                else -> {}
            }
        }
    }
}
