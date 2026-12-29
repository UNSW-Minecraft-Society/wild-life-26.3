package mcsoc.wildlife.gameeffects

import mcsoc.wildlife.datatrackers.playerData
import net.minecraft.server.level.ServerPlayer


fun ServerPlayer.spoofAsPlayerTo(target: ServerPlayer, reciever: ServerPlayer) {
    reciever.broadcastPlayerSkinSpoof(this, target)
}

fun ServerPlayer.spoofAsPlayerTo(target: ServerPlayer, recievers: Iterable<ServerPlayer>) {
    recievers.broadcastPlayerSkinSpoof(this, target)
}
fun ServerPlayer.spoofAsPlayerToAll(target: ServerPlayer) {
    this.spoofAsPlayerTo(target, this.level().server.playerList.players)
    this.level().playerData.getPlayerData(this).spoofing = target.uuid
}

