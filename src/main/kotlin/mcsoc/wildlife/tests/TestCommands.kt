package mcsoc.wildlife.tests

import mcsoc.wildlife.WildLife
import mcsoc.wildlife.eventhandlers.commands.PLAYERS_ARGUMENT
import mcsoc.wildlife.gameeffects.spoofAsPlayer
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.commands.arguments.coordinates.RotationArgument
import net.minecraft.commands.arguments.coordinates.Vec3Argument
import net.minecraft.network.chat.Component


private const val ROOT_NODE = "wildlifetest"

internal const val PLAYER_ARGUMENT = "player"
private val PLAYER_ARG get() = Commands.argument(PLAYER_ARGUMENT, EntityArgument.player())

fun registerTestCommands() {
    CommandRegistrationCallback.EVENT.register{dispatcher, buildContext, selection -> dispatcher.register(
    Commands.literal(ROOT_NODE)
        .then(Commands.literal("test")
            .executes {
                WildLife.LOGGER.info("test command")
                1
            }
        )
        .then(Commands.literal("ss_spoof")
            .then(PLAYER_ARG
                .executes{ctx ->
                    try {
                    val runner = ctx.source.player ?: run {
                        ctx.source.sendFailure(Component.literal("Must be run by player!"))
                        return@executes 1
                    }
                    
                    val target = EntityArgument.getPlayer(ctx, PLAYER_ARGUMENT)
                    runner.spoofAsPlayer(target)
                    ctx.source.sendSuccess({Component.literal("Now disgused as ${target.scoreboardName}")}, true)
                    
                    return@executes 0
                    } catch (e: Exception) {
                        WildLife.LOGGER.error("spoof err: ", e)
                        1
                    }
                }
            )
            
        )
    )}
}