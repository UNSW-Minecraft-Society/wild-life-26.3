package mcsoc.wildlife.eventhandlers.packets

import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.eventhandlers.packets.payloads.ClientboundControlSwapPhasePayload
import mcsoc.wildlife.eventhandlers.packets.payloads.ServerboundControlSwapPurchasePayload
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking


fun registerCustomPayloads() {
    
    PayloadTypeRegistry.clientboundPlay().register(
        ClientboundControlSwapPhasePayload.TYPE, 
        ClientboundControlSwapPhasePayload.CODEC
    )
    
    PayloadTypeRegistry.serverboundPlay().register(
        ServerboundControlSwapPurchasePayload.TYPE, 
        ServerboundControlSwapPurchasePayload.CODEC
    )
}

fun registerPayloadHandlers() {
    ServerPlayNetworking.registerGlobalReceiver(ServerboundControlSwapPurchasePayload.TYPE){ payload, context ->
        val level = context.server().overworld()
        val player = context.player()
        level.playerData.getPlayerData(player).scorePoints(-500)
    }
}    