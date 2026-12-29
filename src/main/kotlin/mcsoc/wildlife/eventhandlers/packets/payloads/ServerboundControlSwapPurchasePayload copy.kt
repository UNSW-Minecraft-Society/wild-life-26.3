package mcsoc.wildlife.eventhandlers.packets.payloads

import mcsoc.wildlife.WildLife
import mcsoc.wildlife.wildcards.ControlSwapPhase
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier


data object ServerboundControlSwapPurchasePayload : CustomPacketPayload { 
    val ID: Identifier = WildLife.id("purchase_keybind")
    val TYPE: CustomPacketPayload.Type<ServerboundControlSwapPurchasePayload> = CustomPacketPayload.Type(ID)
    val CODEC: StreamCodec<RegistryFriendlyByteBuf, ServerboundControlSwapPurchasePayload> = 
            StreamCodec.unit(ServerboundControlSwapPurchasePayload)
    
	override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> = TYPE
}