package mcsoc.wildlife.eventhandlers.packets.payloads

import mcsoc.wildlife.WildLife
import mcsoc.wildlife.wildcards.ControlSwapPhase
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier


data class ClientboundControlSwapPhasePayload(val phase: ControlSwapPhase) : CustomPacketPayload { 
    companion object {
        val ID: Identifier = WildLife.id("cs_phase")
        val TYPE: CustomPacketPayload.Type<ClientboundControlSwapPhasePayload> = CustomPacketPayload.Type(ID)
        val CODEC: StreamCodec<RegistryFriendlyByteBuf, ClientboundControlSwapPhasePayload> = StreamCodec.composite(
            ControlSwapPhase.STREAM_CODEC, ClientboundControlSwapPhasePayload::phase, 
			::ClientboundControlSwapPhasePayload
        )
    }
    
	override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> = TYPE
}