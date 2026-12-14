package mcsoc.wildlife.eventhandlers.commands

import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.context.CommandContext
import mcsoc.wildlife.WildLife
import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.datatrackers.gameClock
import mcsoc.wildlife.datatrackers.gameState
import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.gameeffects.endCurrentRound
import mcsoc.wildlife.gameeffects.startCountdown
import mcsoc.wildlife.utils.inWholeTicks
import mcsoc.wildlife.utils.ticks
import mcsoc.wildlife.utils.PlayerTracker
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.arguments.EntityArgument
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
        source.sendSystemMessage(Component.literal("${sourcePlayer.name} is tracking ${targetPlayer.name}"))

        PlayerTracker.track(source.level, sourcePlayer, targetPlayer)
        return 1
    }

    fun resetPlayerTracking(ctx: CommandContext<CommandSourceStack>): Int {
        val source = ctx.source
        val sourcePlayer = EntityArgument.getPlayer(ctx, SOURCE_PLAYER_ARGUMENT)
        source.sendSystemMessage(Component.literal("${sourcePlayer.name} is no longer tracking anyone"))

        PlayerTracker.untrack(source.level, sourcePlayer)
        return 1
    }

    fun startTracking(ctx: CommandContext<CommandSourceStack>): Int {
        val source = ctx.source
        val sourcePlayer = ctx.source.player ?: run {
            ctx.source.sendFailure(Component.literal("This command must be run by a player!"))
            return 1
        }
        val targetPlayer = EntityArgument.getPlayer(ctx, TARGET_PLAYER_ARGUMENT)
        source.sendSystemMessage(Component.literal("Now tracking ${targetPlayer.scoreboardName}"))

        PlayerTracker.tryTrack(source.level, sourcePlayer, targetPlayer)
        return 1
    }

    fun trackNearest(ctx: CommandContext<CommandSourceStack>): Int {
        val source = ctx.source
        val sourcePlayer = ctx.source.player ?: run {
            ctx.source.sendFailure(Component.literal("This command must be run by a player!"))
            return 1
        }

        PlayerTracker.trackNearest(source.level, sourcePlayer)
        return 1
    }

    fun stopTracking(ctx: CommandContext<CommandSourceStack>): Int {
        val source = ctx.source
        val sourcePlayer = ctx.source.player ?: run {
            ctx.source.sendFailure(Component.literal("This command must be run by a player!"))
            return 1
        }
        source.sendSystemMessage(Component.literal("No longer tracking anyone"))

        PlayerTracker.untrack(source.level, sourcePlayer)
        return 1
    }

    fun startWildcard(ctx: CommandContext<CommandSourceStack>): Int {
        val datapack = StringArgumentType.getString(ctx, DATAPACK_ARGUMENT)

        // val out1 = runFunction(datapack, "interface/initialise", ctx.source)
        // if (!out1) {
        //     ctx.source.sendFailure(Component.literal("Function initialise doesn't exist"))
        //     return 0
        // }

        // val out2 = runFunction(datapack, "interface/start", ctx.source)
        // if (!out2) {
        //     ctx.source.sendFailure(Component.literal("Function start doesn't exist"))
        //     return 0
        // }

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
        ctx.source.sendSystemMessage(Component.literal("You have $points Session Points."))

        return 0
    }
    fun queryPlayerPoints(ctx: CommandContext<CommandSourceStack>): Int {
        val player = EntityArgument.getPlayer(ctx, PLAYER_ARGUMENT)
        val level = ctx.source.level
        val points = level.playerData.getPlayerData(player).pointsThisRound
        ctx.source.sendSystemMessage(Component.empty().append(player.displayName).append(" has $points Session Points."))

        return 0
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
        val time = ctx.source.level.gameState.ticks

        ctx.source.sendSystemMessage(Component.literal("The session has progressed $time ticks"))
        return 0
    }
}