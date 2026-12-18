package mcsoc.wildlife.gameeffects

import net.minecraft.server.level.ServerPlayer


fun ServerPlayer.spoofAsPlayer(target: ServerPlayer) {
    this.level().server.playerList.players.broadcastPlayerSkinSpoof(this, target)
}