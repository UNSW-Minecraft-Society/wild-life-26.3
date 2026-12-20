package mcsoc.wildlife.eventhandlers.packets

import mcsoc.wildlife.eventhandlers.packets.payloads.ClientboundRefreshPlayerInfoPayload
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry


fun registerCustomPayloads() {
    
    PayloadTypeRegistry.clientboundPlay().register(
        ClientboundRefreshPlayerInfoPayload.TYPE, 
        ClientboundRefreshPlayerInfoPayload.CODEC
    )
}

fun registerPayloadHandlers() {
}    