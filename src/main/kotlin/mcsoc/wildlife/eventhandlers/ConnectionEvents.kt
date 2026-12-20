package mcsoc.wildlife.eventhandlers

import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.datatrackers.playerdata.LifeState
import mcsoc.wildlife.datatrackers.scoreboardDisplay
import mcsoc.wildlife.datatrackers.teamData
import mcsoc.wildlife.gameeffects.PLAYER_SCORES_SCOREBOARD
import mcsoc.wildlife.gameeffects.broadcastTeamOfPlayer
import mcsoc.wildlife.gameeffects.registerClientsidePlayerTeam
import mcsoc.wildlife.utils.PlayerTracker.updateGlowing
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.scores.DisplaySlot
import net.minecraft.world.scores.PlayerTeam
import net.minecraft.world.scores.Team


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

        // send all life teams
        for (lifestate in LifeState.values) {
            player.registerClientsidePlayerTeam(lifestate)
        }

        for (activePlayerId in level.playerData.activePlayers) {
            val activePlayer: ServerPlayer = level.server.playerList.getPlayer(activePlayerId) ?: continue
            activePlayer.broadcastTeamOfPlayer(player, playerLifestate)

            val activePlayerLifeState = level.playerData.getPlayerData(activePlayerId).lifestate
            player.broadcastTeamOfPlayer(activePlayer, activePlayerLifeState)
        }

        player.updateGlowing()
    }
    
    ServerPlayerEvents.LEAVE.register{player ->        
        player.level().scoreboardDisplay.removePlayerFromTracking(
            player.uuid, PLAYER_SCORES_SCOREBOARD
        )
    }
}