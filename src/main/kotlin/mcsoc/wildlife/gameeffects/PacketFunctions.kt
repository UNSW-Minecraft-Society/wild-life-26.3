package mcsoc.wildlife.gameeffects

import mcsoc.wildlife.datatrackers.playerData
import com.mojang.authlib.GameProfile

import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.PlayerModelPart

import mcsoc.wildlife.datatrackers.teamData
import mcsoc.wildlife.datatrackers.playerdata.getActivePlayers
import mcsoc.wildlife.datatrackers.teams.LifeState

import mcsoc.wildlife.eventhandlers.packets.payloads.ClientboundRefreshPlayerInfoPayload
import mcsoc.wildlife.mixin.ClientboundPlayerInfoUpdatePacketAccessor
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket
import net.minecraft.network.protocol.game.ClientboundRespawnPacket
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket
import net.minecraft.network.protocol.game.CommonPlayerSpawnInfo
import net.minecraft.server.TickTask
import net.minecraft.world.level.portal.TeleportTransition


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
        0,
        original.gameMode,
        target.tabListDisplayName,
        target.isModelPartShown(PlayerModelPart.HAT),
        target.tabListOrder,
        original.chatSession
    )

    (packet as ClientboundPlayerInfoUpdatePacketAccessor).setEntries(listOf(spoofedEntry))
    return packet
}


private fun ServerPlayer.sendAllSpoofPacketsTo(
    player: ServerPlayer,
    removePlayerInfoPacket: ClientboundPlayerInfoRemovePacket, updatePlayerInfoPacket: ClientboundPlayerInfoUpdatePacket,
    removeEntityPacket: ClientboundRemoveEntitiesPacket, addEntityPacket: ClientboundAddEntityPacket,
    updatePlayerDataPacket: ClientboundSetEntityDataPacket?
) {
    this.connection.send(removePlayerInfoPacket)
    this.connection.send(updatePlayerInfoPacket)
    updatePlayerDataPacket?.let{ this.connection.send(it) }
    
    if (this != player) {
        this.connection.send(removeEntityPacket)
        this.connection.send(addEntityPacket)
    } else {
        // self skin update is handled client-side
        ServerPlayNetworking.send(this, ClientboundRefreshPlayerInfoPayload(this.uuid))
    }
}

fun ServerPlayer.broadcastPlayerSkinSpoof(player: ServerPlayer, target: ServerPlayer) {
    val removePacket = ClientboundPlayerInfoRemovePacket(listOf(player.uuid))
    val updatePacket = createPlayerInfoSpoofPacket(player, target)
    val removeEntityPacket = ClientboundRemoveEntitiesPacket(player.id)
    val addEntityPacket = ClientboundAddEntityPacket(
        player.id, player.uuid, player.x, player.y, player.z, player.xRot, player.yRot, 
        player.type, 0, player.knownMovement, player.yHeadRot.toDouble()
    )
    val updateDataPacket = target.entityData.nonDefaultValues?.let{ ClientboundSetEntityDataPacket(player.id, it) }

    this.sendAllSpoofPacketsTo(player, removePacket, updatePacket, removeEntityPacket, addEntityPacket, updateDataPacket)
}

fun Iterable<ServerPlayer>.broadcastPlayerSkinSpoof(player: ServerPlayer, target: ServerPlayer) {
    val removePacket = ClientboundPlayerInfoRemovePacket(listOf(player.uuid))
    val updatePacket = createPlayerInfoSpoofPacket(player, target)
    val removeEntityPacket = ClientboundRemoveEntitiesPacket(player.id)
    val addEntityPacket = ClientboundAddEntityPacket(
        player.id, player.uuid, player.x, player.y, player.z, player.xRot, player.yRot, 
        player.type, 0, player.knownMovement, player.yHeadRot.toDouble()
    )
    val updateDataPacket = target.entityData.nonDefaultValues?.let{ ClientboundSetEntityDataPacket(player.id, it) }

    for (receiver in this) {
        receiver.sendAllSpoofPacketsTo(player, removePacket, updatePacket, removeEntityPacket, addEntityPacket, updateDataPacket)
    }
}
