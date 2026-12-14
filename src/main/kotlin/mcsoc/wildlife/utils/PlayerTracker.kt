package mcsoc.wildlife.utils

import mcsoc.wildlife.datatrackers.playerData
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import kotlin.math.roundToInt
import net.minecraft.world.level.Level

object PlayerTracker {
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