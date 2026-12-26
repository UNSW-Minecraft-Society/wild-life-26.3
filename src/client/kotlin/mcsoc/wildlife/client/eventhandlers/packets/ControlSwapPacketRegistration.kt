package mcsoc.wildlife.client.eventhandlers.packets

import mcsoc.wildlife.client.datatrackers.clientControlSwapData
import mcsoc.wildlife.eventhandlers.packets.payloads.ClientboundControlSwapPhasePayload
import mcsoc.wildlife.wildcards.ControlSwapPhase
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking


internal fun registerControlSwapPacketHandlers() {
    ClientPlayNetworking.registerGlobalReceiver(ClientboundControlSwapPhasePayload.TYPE){payload, context ->
        clientControlSwapData.phase = payload.phase
        if (payload.phase.keybindShop) {
            
        }
    }
}