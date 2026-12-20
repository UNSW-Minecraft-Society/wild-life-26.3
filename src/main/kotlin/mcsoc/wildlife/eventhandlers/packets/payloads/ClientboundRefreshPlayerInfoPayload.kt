package mcsoc.wildlife.eventhandlers.packets.payloads

import mcsoc.wildlife.WildLife
import net.minecraft.core.BlockPos
import net.minecraft.core.UUIDUtil
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier
import java.util.UUID


data class ClientboundRefreshPlayerInfoPayload(val id: UUID) : CustomPacketPayload { 
    companion object {
        val ID: Identifier = WildLife.id("refresh_player_info")
        val TYPE: CustomPacketPayload.Type<ClientboundRefreshPlayerInfoPayload> = CustomPacketPayload.Type(ID)
        val CODEC: StreamCodec<RegistryFriendlyByteBuf, ClientboundRefreshPlayerInfoPayload> = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, ClientboundRefreshPlayerInfoPayload::id, 
			::ClientboundRefreshPlayerInfoPayload
        )
    }
    
	override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> = TYPE
}