package mcsoc.wildlife.eventhandlers


import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.scores.DisplaySlot
import net.minecraft.world.scores.PlayerTeam
import net.minecraft.world.scores.Team
import net.minecraft.network.chat.Component

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents

import mcsoc.wildlife.datatrackers.gameClock
import mcsoc.wildlife.datatrackers.gameState
import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.datatrackers.scoreboardDisplay
import mcsoc.wildlife.datatrackers.teamData
import mcsoc.wildlife.datatrackers.teams.LifeState
import mcsoc.wildlife.eventhandlers.packets.payloads.ClientboundControlSwapPhasePayload
import mcsoc.wildlife.gameeffects.PLAYER_SCORES_SCOREBOARD
import mcsoc.wildlife.utils.PlayerTracker
import mcsoc.wildlife.utils.PlayerTracker.canTrack
import mcsoc.wildlife.utils.PlayerTracker.untrack
import mcsoc.wildlife.utils.PlayerTracker.updateGlowing
import mcsoc.wildlife.utils.TrackableResult
import mcsoc.wildlife.wildcards.ControlSwapPhase
import mcsoc.wildlife.wildcards.Wildcard
import mcsoc.wildlife.gameeffects.broadcastPlayerSkinSpoof
import mcsoc.wildlife.gameeffects.broadcastTeamOfPlayer
import mcsoc.wildlife.gameeffects.registerClientsidePlayerTeam
import mcsoc.wildlife.gameeffects.spoofAsPlayerTo
import mcsoc.wildlife.gameeffects.spoofAsPlayerToAll


fun registerPlayerConnectionEvents() {
    ServerPlayerEvents.JOIN.register{player ->
        val level = player.level()
        
        level.scoreboardDisplay.addPlayerToTracking(
            player.uuid, PLAYER_SCORES_SCOREBOARD, 
            setOf(DisplaySlot.SIDEBAR)
        )

        val playerData = level.playerData.getPlayerData(player)
        level.playerData.activePlayers.add(player.uuid)
        val playerLifestate = playerData.lifestate

        playerData.trackingPlayers.forEach {
            val tracker = (level.getPlayerInAnyDimension(it) ?: return@forEach) as ServerPlayer
            when (val res = tracker.canTrack(player)) {
                is TrackableResult.Error -> {
                    tracker.untrack()
                    tracker.sendSystemMessage(Component.literal("The player you were tracking is no longer trackable."))
                    tracker.sendSystemMessage(Component.literal(res.message))
                    // niche case where an online player is tracking an offline player, the online player changes teams (can no longer track offline player) and the offline player rejoins.
                }
                else -> {}
            }
        }

        player.updateGlowing()

        val trackedPlayer = playerData.trackedPlayer
        if (trackedPlayer != null) {
            val trackedServerPlayer = level.getPlayerInAnyDimension(trackedPlayer)
            if (trackedServerPlayer != null) {
                when (val res = player.canTrack(trackedServerPlayer as ServerPlayer)) {
                    is TrackableResult.Error -> {
                        player.untrack()
                        player.sendSystemMessage(Component.literal("The player you were tracking is no longer trackable."))
                        player.sendSystemMessage(Component.literal(res.message))
                    }
                    else -> {}
                }
            }
        }
        
        if (level.gameState.activeCard == Wildcard.ControlSwap) {
            if (level.gameState.ticksPassed > (20 * 60 * 60).toUInt()) {
                ServerPlayNetworking.send(player, ClientboundControlSwapPhasePayload(ControlSwapPhase.Shop))
            } else {
                ServerPlayNetworking.send(player, ClientboundControlSwapPhasePayload(ControlSwapPhase.Scramble))
            }
        }
        
        transmitSpoofOnJoin(player)
    }
    
    ServerPlayerEvents.LEAVE.register{player ->        
        player.level().scoreboardDisplay.removePlayerFromTracking(
            player.uuid, PLAYER_SCORES_SCOREBOARD
        )
    }
}

fun transmitSpoofOnJoin(player: ServerPlayer) {
    val level = player.level()
    level.playerData.getPlayerData(player).spoofing
        ?.let{ level.server.playerList.getPlayer(it) }
        ?.let{ player.spoofAsPlayerToAll(it) }
    
    for (other in level.server.playerList.players) {
        level.playerData.getPlayerData(other).spoofing
            ?.let{ level.server.playerList.getPlayer(it) }
            ?.let{ other.spoofAsPlayerTo(it, player) }
    }
}