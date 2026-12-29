package mcsoc.wildlife.client.eventhandlers.packets

import mcsoc.wildlife.client.gamefunctions.refreshCachedSkin
import mcsoc.wildlife.eventhandlers.packets.payloads.ClientboundRefreshPlayerInfoPayload
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking


internal fun registerSneakySpiesPayloadHandlers() {
    ClientPlayNetworking.registerGlobalReceiver(ClientboundRefreshPlayerInfoPayload.TYPE){ payload, context ->
        refreshCachedSkin()
    }
}
