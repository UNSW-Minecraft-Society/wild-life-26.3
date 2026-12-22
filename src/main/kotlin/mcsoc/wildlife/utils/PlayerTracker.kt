package mcsoc.wildlife.utils

import mcsoc.wildlife.datatrackers.gameState
import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.datatrackers.playerdata.LifeState
import mcsoc.wildlife.wildcards.Wildcard
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import kotlin.math.roundToInt
import net.minecraft.world.level.Level
import me.superneon4ik.selectiveglowing.SelectiveGlowing
import java.util.UUID

object PlayerTracker {
    sealed interface TrackableResult {
        data object Success : TrackableResult
        data class Error(val message: String) : TrackableResult
        data object Soulmate : TrackableResult
    }

    fun ServerPlayer.canTrack(target: ServerPlayer): TrackableResult {
        if (this.uuid == target.uuid) {
            return TrackableResult.Error("Cannot track yourself")
        }
        val level = this.level()
        val activeCard = level.gameState.activeCard ?: return TrackableResult.Error("No Wildcard active, player tracker disabled.")

        when (activeCard.serializedName) {
            "mobinfection" -> {
                return if (this.team != target.team) {
                    TrackableResult.Success
                } else {
                    TrackableResult.Error("Cannot track players on your mob's team during Mob Infection.")
                }
            }
            "soulbound" -> {
                val group = level.playerData.soulboundGroups.find { it.playerIDs.contains(this.uuid) }
                if (group != null && group.playerIDs.contains(target.uuid)) {
                    return TrackableResult.Soulmate
                }
            }
            "flowerpower", "rulesforfools", "festivalnights" -> return TrackableResult.Error("Player tracker is disabled for this wildcard.")
            "sneakyspies", "controlswap", "brilliantbehemoth", "finale" -> {
                // Player Tracker Enabled
            }
            else -> {
                // unregistered wildcard so whatever
            }
        }

        val sourceLifeState = level.playerData.getPlayerData(this).lifestate
        val targetLifeState = level.playerData.getPlayerData(target).lifestate
        when (val res = sourceLifeState.canTrack(targetLifeState, activeCard)) {
            is TrackableResult.Error -> return res
            else -> {}
        }

        // other restrictions?

        return TrackableResult.Success
    }

    private fun LifeState.canTrack(target: LifeState, activeCard: Wildcard): TrackableResult {
        when (this) {
            LifeState.Green -> return TrackableResult.Error("Cannot track players while green during this wildcard.") // Modify later maybe?
            LifeState.Red -> {
                when (target) {
                    LifeState.Green -> {}
                    LifeState.Red -> {
                        if (activeCard.serializedName != "finale") {
                            return TrackableResult.Error("Cannot track other red players during this wildcard.")
                        }
                    }
                    else -> {}
                }
            }

            else -> {}
        }

        return TrackableResult.Success
    }


    fun ServerPlayer.tryTrack(target: ServerPlayer) {
        when (val result = this.canTrack(target)) {
            is TrackableResult.Success -> {
                this.sendSystemMessage(Component.literal("Now tracking ${target.scoreboardName}"))
                this.track(target)
            }
            is TrackableResult.Soulmate -> {
                this.sendSystemMessage(Component.literal("Now tracking ${target.scoreboardName} <3"))
                this.track(target)
            }
            is TrackableResult.Error -> {
                this.sendSystemMessage(Component.literal(result.message))
            }
        }
    }

    fun ServerPlayer.trackNearest() {
        val level = this.level()

        val sourcePos = this.position()
        var nearest: Player? = null
        var nearestDist: Double? = null
        level.playerData.activePlayers.forEach {
            val curr = level.getPlayerByUUID(it) ?: return@forEach
            val dist = sourcePos.distanceTo(curr.position())

            if (this.canTrack(curr as ServerPlayer) == TrackableResult.Success) {
                if (nearestDist == null) {
                    nearest = curr
                    nearestDist = dist
                } else if (dist < nearestDist) {
                    nearestDist = dist
                    nearest = curr

                }
            }

        }

        if (nearest == null) {
            this.sendSystemMessage(Component.literal("No nearest player found"))
        } else {
            this.sendSystemMessage(Component.literal("Started tracking ${nearest.scoreboardName}"))
            this.track(nearest as ServerPlayer)
        }
    }

    fun ServerPlayer.track(target: ServerPlayer) {
        val level = this.level()

        val sourcePlayerData = level.playerData.getPlayerData(this)

        val prevTrackedPlayerUUID = sourcePlayerData.trackedPlayer
        if (prevTrackedPlayerUUID != null) {
            val prevTrackedData = level.playerData.getPlayerData(prevTrackedPlayerUUID)
            prevTrackedData.trackingPlayers.remove(this.uuid)
            val prevTrackedPlayer = level.getPlayerInAnyDimension(prevTrackedPlayerUUID)
            if (prevTrackedPlayer != null) {
                (prevTrackedPlayer as ServerPlayer).updateGlowing()
            }
        }

        sourcePlayerData.trackedPlayer = target.uuid

        val trackedPlayerList = level.playerData.getPlayerData(target).trackingPlayers
        if (!trackedPlayerList.contains(this.uuid)) {
            trackedPlayerList.add(this.uuid)
        }

        target.updateGlowing()
    }

    fun ServerPlayer.untrack() {
        val level = this.level()

        val trackedPlayerUUID = level.playerData.getPlayerData(this).trackedPlayer ?: return

        level.playerData.getPlayerData(trackedPlayerUUID).trackingPlayers.remove(this.uuid)
        level.playerData.getPlayerData(this).trackedPlayer = null

        val trackedPlayer = level.getPlayerInAnyDimension(trackedPlayerUUID)
        if (trackedPlayer != null) {
            (trackedPlayer as ServerPlayer).updateGlowing()
        }
        
    }

    fun ServerPlayer.updateGlowing() {
        val level = this.level()
        SelectiveGlowing.setGlowingUUID(this, level.playerData.getPlayerData(this).trackingPlayers.toSet())
    }

    fun clearGlowing(level: ServerLevel, players: MutableCollection<UUID>) {
        players.forEach {
            SelectiveGlowing.resetGlowing(level.getPlayerInAnyDimension(it) ?: return@forEach)
        }
    }

    fun ServerLevel.tickTracker() {
        this.playerData.activePlayers.forEach {
            val player = (this.getPlayerInAnyDimension(it) ?: return@forEach) as ServerPlayer

            val trackedPlayer = this.playerData.getPlayerData(it).trackedPlayer
            if (trackedPlayer != null) {
                val targetPlayer = this.getPlayerInAnyDimension(trackedPlayer)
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