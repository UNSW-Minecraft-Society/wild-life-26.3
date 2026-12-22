package mcsoc.wildlife.gameeffects

import com.mojang.authlib.GameProfile
import mcsoc.wildlife.datatrackers.playerData
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket
import net.minecraft.world.entity.player.PlayerModelPart
import net.minecraft.server.level.ServerPlayer

import mcsoc.wildlife.datatrackers.teamData
import mcsoc.wildlife.datatrackers.playerdata.LifeState
import mcsoc.wildlife.mixin.ClientboundPlayerInfoUpdatePacketAccessor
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


fun createPlayerInfoSpoofPacket(
    player: ServerPlayer,
    target: ServerPlayer
): ClientboundPlayerInfoUpdatePacket {
    val packet = ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(listOf(player))
    val original = packet.entries().first()

    val spoofedProfile = GameProfile(original.profileId, target.gameProfile.name, target.gameProfile.properties)

    val spoofedEntry = ClientboundPlayerInfoUpdatePacket.Entry(
        original.profileId,
        spoofedProfile,
        original.listed,
        target.connection.latency(),
        original.gameMode,
        target.tabListDisplayName,
        target.isModelPartShown(PlayerModelPart.HAT),
        target.tabListOrder,
        original.chatSession
    )

    (packet as ClientboundPlayerInfoUpdatePacketAccessor).setEntries(listOf(spoofedEntry))
    return packet
}


fun List<ServerPlayer>.broadcastPlayerSkinSpoof(player: ServerPlayer, target: ServerPlayer) {
    val removePacket = ClientboundPlayerInfoRemovePacket(listOf(player.uuid))
    val updatePacket = createPlayerInfoSpoofPacket(player, target)
    val removeEntityPacket = ClientboundRemoveEntitiesPacket(player.id)

    for (receiver in this) {
        receiver.connection.send(removePacket)
        receiver.connection.send(updatePacket)

        if (receiver != player) {
            receiver.connection.send(removeEntityPacket)
        } else {
            // ClientboundRespawnPacket and stuff
        }
    }
}