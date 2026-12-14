package mcsoc.wildlife.utils

import mcsoc.wildlife.datatrackers.playerData
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import kotlin.math.roundToInt
import net.minecraft.world.level.Level

object PlayerTracker {
    sealed interface TrackableResult {
        data object Success : TrackableResult
        data class Error(val message: String) : TrackableResult
    }

    private fun canTrack(source: ServerPlayer, target: ServerPlayer): TrackableResult {
        if (source == target) {
            return TrackableResult.Error("Cannot track yourself")
        }

        // if tracker disabled return false?
        // If source is green return false?
        // If trying to track red as a yellow return false?
        // other restrictions?

        return TrackableResult.Success
    }


    fun tryTrack(level: ServerLevel, source: ServerPlayer, target: ServerPlayer) {
        when (val result = canTrack(source, target)) {
            is TrackableResult.Success -> track(level, source, target)
            is TrackableResult.Error -> source.sendSystemMessage(Component.literal(result.message))
        }
    }

    fun trackNearest(level: ServerLevel, source: ServerPlayer) {
        val sourcePos = source.position()
        var nearest: Player? = null
        var nearestDist: Double? = null
        level.playerData.activePlayers.forEach {
            val curr = level.getPlayerByUUID(it) ?: return@forEach
            val dist = sourcePos.distanceTo(curr.position())

            if (nearestDist == null) {
                nearest = curr
                nearestDist = dist
            } else if (dist < nearestDist) {
                if (canTrack(source, curr as ServerPlayer) == TrackableResult.Success) {
                    nearestDist = dist
                    nearest = curr
                }

            }

        }

        if (nearest == null) {
            source.sendSystemMessage(Component.literal("No nearest player found"))
        } else {
            source.sendSystemMessage(Component.literal("Started tracking ${nearest.scoreboardName}"))
            track(level, source, nearest as ServerPlayer)
        }
    }

    fun track(level: ServerLevel, source: ServerPlayer, target: ServerPlayer) {
        level.playerData.getPlayerData(source).trackedPlayer = target.uuid
    }

    fun untrack(level: ServerLevel, source: ServerPlayer) {
        level.playerData.getPlayerData(source).trackedPlayer = null
    }

    fun tickTracker(level: ServerLevel) {
        level.playerData.activePlayers.forEach {
            val player = (level.getPlayerInAnyDimension(it) ?: return@forEach) as ServerPlayer

            val trackedPlayer = level.playerData.getPlayerData(it).trackedPlayer
            if (trackedPlayer != null) {
                val targetPlayer = level.getPlayerInAnyDimension(trackedPlayer)
                if (targetPlayer != null) {
                    val targetDimension = targetPlayer.level().dimension()
                    val dimensionString = when (targetDimension) {
                        Level.OVERWORLD -> "Overworld"
                        Level.NETHER -> "Nether"
                        Level.END -> "End"
                        else -> "Unknown"
                    }

                    player.connection.send(
                        ClientboundSetActionBarTextPacket (
                            Component.literal(
                                "Dimension: $dimensionString X: ${targetPlayer.x.roundToInt()} Y: ${targetPlayer.y.roundToInt()} Z: ${targetPlayer.z.roundToInt()}")
                        )
                    )
                } else {
                    player.connection.send(
                        ClientboundSetActionBarTextPacket (
                            Component.literal(
                                "Tracked Player Not Found")
                        )
                    )
                }
            }
        }
    }
}