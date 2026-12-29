package mcsoc.wildlife.client.gamefunctions

import mcsoc.wildlife.client.mixin.AbstractClientPlayerAccessor
import net.minecraft.client.Minecraft


fun refreshCachedSkin() {
    val client = Minecraft.getInstance()
    // this forces the client to re-fetch PlayerInfo from connection
    (client.player as? AbstractClientPlayerAccessor)?.setPlayerInfo(null)
}