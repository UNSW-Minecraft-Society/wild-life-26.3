package mcsoc.wildlife.eventhandlers.commands

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.context.CommandContext
import mcsoc.wildlife.WildLife
import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.gameeffects.endCurrentRound
import mcsoc.wildlife.gameeffects.startCountdown
import net.minecraft.commands.CommandSourceStack
import net.minecraft.network.chat.Component
import net.minecraft.commands.arguments.EntityArgument


object CommandActions {
    fun example(ctx: CommandContext<CommandSourceStack>): Int {
        WildLife.LOGGER.info("example command")
        return 1
    }

    fun test(ctx: CommandContext<CommandSourceStack>): Int {
        return 1
    }

    fun track(ctx: CommandContext<CommandSourceStack>): Int {
        val source = ctx.source
        val sourcePlayer = EntityArgument.getPlayer(ctx, SOURCE_PLAYER_ARGUMENT)
        val targetPlayer = EntityArgument.getPlayer(ctx, TARGET_PLAYER_ARGUMENT)
        source.sendSystemMessage(Component.literal("${sourcePlayer.name} is tracking ${targetPlayer.name}"))

        mcsoc.wildlife.utils.track(source.level, sourcePlayer, targetPlayer)
        return 1
    }

    fun untrack(ctx: CommandContext<CommandSourceStack>): Int {
        val source = ctx.source
        val sourcePlayer = EntityArgument.getPlayer(ctx, SOURCE_PLAYER_ARGUMENT)
        source.sendSystemMessage(Component.literal("${sourcePlayer.name} is no longer tracking anyone"))

        mcsoc.wildlife.utils.untrack(source.level, sourcePlayer)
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
}