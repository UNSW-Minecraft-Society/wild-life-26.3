package mcsoc.wildlife.gameeffects

import mcsoc.wildlife.datatrackers.playerData
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket
import net.minecraft.server.level.ServerPlayer

import mcsoc.wildlife.datatrackers.teamData
import mcsoc.wildlife.datatrackers.playerdata.LifeState
import mcsoc.wildlife.datatrackers.playerdata.getActivePlayers


fun ServerPlayer.registerClientsidePlayerTeam(state: LifeState) {
    this.connection.send(ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(
        this.level().teamData.getOrInitTeam(state), true
    ))
}

fun ServerPlayer.broadcastTeamOfPlayer(player: ServerPlayer, state: LifeState) {
    this.connection.send(ClientboundSetPlayerTeamPacket.createPlayerPacket(
        this.level().teamData.getOrInitTeam(state), player.scoreboardName,
        ClientboundSetPlayerTeamPacket.Action.ADD
    ))
}

fun ServerPlayer.broadcastTeamOfAll() {
    val level = this.level()
    for (player in level.getActivePlayers()) {
        this.broadcastTeamOfPlayer(player, level.playerData.getPlayerData(player).lifestate)
    }
}

fun ServerPlayer.broadcastTeamToAll() {
    val level = this.level()
    val lifestate = level.playerData.getPlayerData(this).lifestate
    for (player in level.getActivePlayers()) {
        player.broadcastTeamOfPlayer(this, lifestate)
    }
}