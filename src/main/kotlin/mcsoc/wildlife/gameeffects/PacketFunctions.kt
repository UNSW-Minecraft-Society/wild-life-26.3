package mcsoc.wildlife.gameeffects

import mcsoc.wildlife.datatrackers.teamData
import mcsoc.wildlife.datatrackers.teams.LifeState
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket
import net.minecraft.server.level.ServerPlayer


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