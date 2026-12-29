package mcsoc.wildlife.eventhandlers.commands

import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.context.CommandContext
import mcsoc.wildlife.WildLife
import mcsoc.wildlife.datatrackers.gameState
import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.datatrackers.gameState
import mcsoc.wildlife.datatrackers.teams.LifeState
import mcsoc.wildlife.gameeffects.broadcastTeamToAll
import mcsoc.wildlife.gameeffects.endCurrentRound
import mcsoc.wildlife.gameeffects.startCountdown
import mcsoc.wildlife.utils.ticks
import mcsoc.wildlife.wildcards.scheduleGroupTP
import mcsoc.wildlife.utils.PlayerTracker.track
import mcsoc.wildlife.utils.PlayerTracker.trackNearest
import mcsoc.wildlife.utils.PlayerTracker.tryTrack
import mcsoc.wildlife.utils.PlayerTracker.untrack
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.commands.arguments.StringArgument
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import java.util.UUID


object CommandActions {
    fun example(ctx: CommandContext<CommandSourceStack>): Int {
        WildLife.LOGGER.info("example command")
        return 1
    }

    fun test(ctx: CommandContext<CommandSourceStack>): Int {
        return 1
    }

    fun setPlayerTracking(ctx: CommandContext<CommandSourceStack>): Int {
        val source = ctx.source
        val sourcePlayer = EntityArgument.getPlayer(ctx, SOURCE_PLAYER_ARGUMENT)
        val targetPlayer = EntityArgument.getPlayer(ctx, TARGET_PLAYER_ARGUMENT)
        source.sendSystemMessage(Component.literal("${sourcePlayer.scoreboardName} is tracking ${targetPlayer.scoreboardName}"))

        sourcePlayer.track(targetPlayer)
        return 1
    }

    fun resetPlayerTracking(ctx: CommandContext<CommandSourceStack>): Int {
        val source = ctx.source
        val sourcePlayer = EntityArgument.getPlayer(ctx, SOURCE_PLAYER_ARGUMENT)
        source.sendSystemMessage(Component.literal("${sourcePlayer.scoreboardName} is no longer tracking anyone"))

        sourcePlayer.untrack()
        return 1
    }

    fun startTracking(ctx: CommandContext<CommandSourceStack>): Int {
        val source = ctx.source
        val sourcePlayer = ctx.source.player ?: run {
            ctx.source.sendFailure(Component.literal("This command must be run by a player!"))
            return 0
        }
        val targetPlayer = EntityArgument.getPlayer(ctx, TARGET_PLAYER_ARGUMENT)

        sourcePlayer.tryTrack(targetPlayer)
        return 1
    }

    fun trackNearest(ctx: CommandContext<CommandSourceStack>): Int {
        val sourcePlayer = ctx.source.player ?: run {
            ctx.source.sendFailure(Component.literal("This command must be run by a player!"))
            return 0
        }

        sourcePlayer.trackNearest()
        return 1
    }

    fun stopTracking(ctx: CommandContext<CommandSourceStack>): Int {
        val source = ctx.source
        val sourcePlayer = ctx.source.player ?: run {
            ctx.source.sendFailure(Component.literal("This command must be run by a player!"))
            return 0
        }
        source.sendSystemMessage(Component.literal("No longer tracking anyone"))

        sourcePlayer.untrack()
        return 1
    }

    fun startWildcard(ctx: CommandContext<CommandSourceStack>): Int {
        val datapack = StringArgumentType.getString(ctx, DATAPACK_ARGUMENT)

        return ctx.source.level.startCountdown(datapack).let{
            // TODO add more branches if
            when (it) {
                0 -> ctx.source.sendSuccess({Component.literal("Initiated $datapack.")}, true)
                1 -> ctx.source.sendFailure(Component.literal("No wildcard with that name is defined!"))
                else -> ctx.source.sendFailure(Component.literal("An error!"))
            }
            1 - it
        }
    }

    fun endWildcard(ctx: CommandContext<CommandSourceStack>): Int {

        // trusting that end and terminate are not malformed ig
        return ctx.source.level.endCurrentRound().let{
            when (it) {
                0 -> ctx.source.sendSuccess({Component.literal("Ended game")}, true)
                1 -> ctx.source.sendFailure(Component.literal("No game is currently running!"))
                else -> {}
            }

            1 - it
        }
    }

    fun querySelfPoints(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.source.player ?: run {
            ctx.source.sendFailure(Component.literal("This command must be run by a player!"))
            return 1
        }
        val level = ctx.source.level
        val points = level.playerData.getPlayerData(player).pointsThisRound
        ctx.source.sendSuccess({Component.literal("You have $points Session Points.")}, false)

        return points
    }
    fun queryPlayerPoints(ctx: CommandContext<CommandSourceStack>): Int {
        val player = EntityArgument.getPlayer(ctx, PLAYER_ARGUMENT)
        val level = ctx.source.level
        val points = level.playerData.getPlayerData(player).pointsThisRound
        ctx.source.sendSuccess({Component.empty().append(player.displayName).append(" has $points Session Points.")}, false)

        return points
    }

    private fun ServerLevel.addPoints(player: UUID, points: Int) {
        this.playerData.getPlayerData(player).pointsThisRound += points
    }

    fun addPointsToPlayer(ctx: CommandContext<CommandSourceStack>): Int {
        val player = EntityArgument.getPlayer(ctx, PLAYER_ARGUMENT)
        val pointsDelta = IntegerArgumentType.getInteger(ctx, POINTS_ARGUMENT)
        ctx.source.level.addPoints(player.uuid, pointsDelta)
        ctx.source.sendSuccess({Component.literal("Awarded $pointsDelta Session Points to ").append(player.displayName).append(".")}, true)

        return 0
    }

    fun removePointsFromPlayer(ctx: CommandContext<CommandSourceStack>): Int {
        val player = EntityArgument.getPlayer(ctx, PLAYER_ARGUMENT)
        val pointsDelta = IntegerArgumentType.getInteger(ctx, POINTS_ARGUMENT)
        ctx.source.level.addPoints(player.uuid, -pointsDelta)
        ctx.source.sendSuccess({Component.literal("Removed $pointsDelta Session Points from ").append(player.displayName).append(".")}, true)

        return 0
    }

    fun querySessionTime(ctx: CommandContext<CommandSourceStack>): Int {
        val time = ctx.source.level.gameState.ticksPassed.toInt()
        
        ctx.source.sendSuccess({ Component.literal("The session has progressed $time ticks") }, false)
        return time
    }

    fun clearSoulboundGroups(ctx: CommandContext<CommandSourceStack>): Int {
        ctx.source.level.playerData.soulboundGroups.clear()
        return 1
    }

    fun getSoulboundGroups(ctx: CommandContext<CommandSourceStack>): Int {
        val level = ctx.source.level
        ctx.source.sendSystemMessage(Component.literal("Active players:"))
        ctx.source.sendSystemMessage(Component.literal(level.playerData.activePlayers.map{
                id -> level.getPlayerInAnyDimension(id)?.name?.string ?: id.toString()
        }.joinToString()))
        ctx.source.sendSystemMessage(Component.literal("Soulbound groups:"))
        for (group in level.playerData.soulboundGroups) {
            ctx.source.sendSystemMessage(Component.literal(group.playerIDs.map {
                id -> level.getPlayerInAnyDimension(id)?.name?.string ?: id.toString()
            }.joinToString()))
        }
        return 1
    }

    fun triggerSoulboundTeleport(ctx: CommandContext<CommandSourceStack>): Int {
        val player = EntityArgument.getPlayer(ctx, PLAYER_ARGUMENT)
        val level = ctx.source.level
        val group = level.playerData.getSoulboundPlayerGroup(player.uuid)
        if (group == null) {
            ctx.source.sendFailure(Component.literal("No soulbound group."))
            return 0
        } else if (group.isTeleporting) {
            ctx.source.sendFailure(Component.literal("Group is already teleporting."))
            return 0
        }
        group.isTeleporting = true
        scheduleGroupTP(level, group)
        return 1
    }

    // 0 = Spectator, 1 = Green, 2 = Red, (3 = Yellow?)
    fun getPlayerLifestate(ctx: CommandContext<CommandSourceStack>): Int {
        val level = ctx.source.level
        val player = EntityArgument.getPlayer(ctx, PLAYER_ARGUMENT)
        val state = level.playerData.getPlayerData(player).lifestate

        ctx.source.sendSystemMessage(Component.literal("Lifestate is ${state.serializedName}."))
        return state.intId
    }

    fun setPlayerLifestate(ctx: CommandContext<CommandSourceStack>): Int {
        val level = ctx.source.level
        val player = EntityArgument.getPlayer(ctx, PLAYER_ARGUMENT)
        val state = LifeState.fromId(StringArgument.getString(ctx, LIFESTATE_ARGUMENT).lowercase())?.also{
            level.playerData.getPlayerData(player).lifestate = it
        } ?: run {
            ctx.source.sendFailure(Component.literal("Invalid Lifestate!"))
            return 0
        }
        player.broadcastTeamToAll()

        ctx.source.sendSuccess({Component.literal("Lifestate is now ${state.serializedName}.")}, true)
        return state.intId
    }
}