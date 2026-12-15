package mcsoc.wildlife.eventhandlers

import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.gameeffects.broadcastTeamOfPlayer
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket
import net.minecraft.server.level.ServerPlayer

fun registerPlayerDeathEvent() {
    ServerLivingEntityEvents.AFTER_DEATH.register{killed, source ->
        if (killed !is ServerPlayer) return@register
        val level = killed.level()
        level.playerData.getPlayerData(killed).let{
            val next = it.lifestate.next ?: return@let
            it.lifestate = next
            
            for (activePlayerId in level.playerData.activePlayers) {
                val activePlayer: ServerPlayer = level.server.playerList.getPlayer(activePlayerId) ?: continue
                
                activePlayer.broadcastTeamOfPlayer(killed, next)
            }
        }
        
        if (source.entity is ServerPlayer) {
             // TODO handle killer 
        }
    }
}
