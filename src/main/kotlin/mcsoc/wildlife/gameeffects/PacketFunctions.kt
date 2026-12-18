package mcsoc.wildlife.gameeffects

import com.mojang.authlib.GameProfile

import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.PlayerModelPart

import mcsoc.wildlife.datatrackers.teamData
import mcsoc.wildlife.datatrackers.playerdata.LifeState
import mcsoc.wildlife.mixin.ClientboundPlayerInfoUpdatePacketAccessor
import net.minecraft.network.protocol.game.ClientboundRespawnPacket
import net.minecraft.network.protocol.game.CommonPlayerSpawnInfo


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
    val respawnPlayerPacket = ClientboundRespawnPacket(player.createCommonSpawnInfo(player.level()), ClientboundRespawnPacket.KEEP_ALL_DATA)

    for (receiver in this) {
        receiver.connection.send(removePacket)
        receiver.connection.send(updatePacket)

        if (receiver != player) {
            receiver.connection.send(removeEntityPacket)
        } 
        receiver.connection.send(respawnPlayerPacket)
    }
}