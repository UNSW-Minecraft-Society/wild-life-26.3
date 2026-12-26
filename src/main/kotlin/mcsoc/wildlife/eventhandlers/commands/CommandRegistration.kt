package mcsoc.wildlife.eventhandlers.commands

import mcsoc.wildlife.datatrackers.gameState
import mcsoc.wildlife.datatrackers.playerdata.pointTimeRequirement
import mcsoc.wildlife.eventhandlers.packets.payloads.ClientboundControlSwapPhasePayload
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.StringArgument
import net.minecraft.commands.arguments.IntegerArgument
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.commands.arguments.UuidArgument

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback

import mcsoc.wildlife.permissions.checkSourceAdminPerms
import mcsoc.wildlife.permissions.checkSourceRunnerPerms
import mcsoc.wildlife.utils.ticks
import mcsoc.wildlife.wildcards.ControlSwapPhase
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.commands.arguments.TimeArgument


const val ROOT_NODE = "wildlife"

internal const val EXAMPLE_ARGUMENT = "node"
private val EXAMPLE_ARG_EXAMPLE get() = Commands.argument(EXAMPLE_ARGUMENT, UuidArgument.uuid())

internal const val PLAYER_ARGUMENT = "player"
private val PLAYER_ARG get() = Commands.argument(PLAYER_ARGUMENT, EntityArgument.player())

internal const val PLAYERS_ARGUMENT = "players"
private val PLAYERS_ARG get() = Commands.argument(PLAYERS_ARGUMENT, EntityArgument.players())

internal const val POINTS_ARGUMENT = "points"
private val POINTS_ARG get() = Commands.argument(POINTS_ARGUMENT, IntegerArgument.integer())

internal const val DATAPACK_ARGUMENT = "datapack"
private val DATAPACK_ARG get() = Commands.argument(DATAPACK_ARGUMENT, StringArgument.word())
    .suggests(datapackSuggestionProvider)
    
internal const val WILDCARD_ARGUMENT = DATAPACK_ARGUMENT
private val WILDCARD_ARG get() = Commands.argument(WILDCARD_ARGUMENT, StringArgument.word())
    .suggests(wildcardSuggestionProvider)

internal const val SOURCE_PLAYER_ARGUMENT = "sourcePlayer"
private val SOURCE_PLAYER_ARGUMENT_NODE get() = Commands.argument(SOURCE_PLAYER_ARGUMENT, EntityArgument.player())

internal const val TARGET_PLAYER_ARGUMENT = "targetPlayer"
private val TARGET_PLAYER_ARGUMENT_NODE get() = Commands.argument(TARGET_PLAYER_ARGUMENT, EntityArgument.player())

internal const val TIME_ARGUMENT = "time"
private val TIME_ARG get() = Commands.argument(TIME_ARGUMENT, TimeArgument.time(0, 144000))

internal const val LIFESTATE_ARGUMENT = "lifestate"
private val LIFESTATE_ARG get() = Commands.argument(LIFESTATE_ARGUMENT, StringArgument.word())
    .suggests(lifestateSuggestionProvider)


fun registerCommands() {
    CommandRegistrationCallback.EVENT.register{dispatcher, buildContext, selection -> dispatcher.register(
    Commands.literal(ROOT_NODE)
        .then(Commands.literal("example")
            .executes(CommandActions::example)
        )
        .then(Commands.literal("settings")
            .requires(checkSourceRunnerPerms)
            .then(Commands.literal("pointsTime")
                .then(TIME_ARG
                    // TODO move this to CommandActions
                    .executes{ctx ->
                        val time = IntegerArgument.getInteger(ctx, TIME_ARGUMENT).ticks
                        pointTimeRequirement = time
                        1
                    }
                )
            )
        )
        .then(Commands.literal("game")
            .requires(checkSourceRunnerPerms)
            .then(Commands.literal("start")
                .then(WILDCARD_ARG
                    .executes(CommandActions::startWildcard)
                )
            )
            .then(Commands.literal("end")
                .executes(CommandActions::endWildcard)
            )
        )
        .then(Commands.literal("points")
            .then(Commands.literal("get")
                .executes(CommandActions::querySelfPoints)
                .then(PLAYER_ARG
                    .executes(CommandActions::queryPlayerPoints)
                )
            )
            .then(Commands.literal("add")
                .requires(checkSourceAdminPerms)
                .then(PLAYER_ARG
                    .then(POINTS_ARG
                        .executes(CommandActions::addPointsToPlayer)
                    )
                )
            )
            .then(Commands.literal("remove")
                .requires(checkSourceAdminPerms)
                .then(PLAYER_ARG
                    .then(POINTS_ARG
                        .executes(CommandActions::removePointsFromPlayer)
                    )
                )
            )
        )
        .then(Commands.literal("time")
            .then(Commands.literal("get")
                .executes(CommandActions::querySessionTime)
            )
        )
        .then(Commands.literal("tracker")
        .requires(checkSourceAdminPerms)
            .then(SOURCE_PLAYER_ARGUMENT_NODE
                .then(Commands.literal("track")
                    .then(TARGET_PLAYER_ARGUMENT_NODE
                        .executes(CommandActions::setPlayerTracking)
                    )
                )
                .then(Commands.literal("reset")
                    .executes(CommandActions::resetPlayerTracking)
                )
            )
        )
        .then(Commands.literal("track")
            .then(TARGET_PLAYER_ARGUMENT_NODE
                .executes(CommandActions::startTracking)
            )
            .then(Commands.literal("nearest")
                .executes(CommandActions::trackNearest)
            )
            .then(Commands.literal("none")
                .executes(CommandActions::stopTracking)
            )
        )
        .then(Commands.literal("lifestate")
            .then(PLAYER_ARG
                .then(Commands.literal("get")
                    .executes(CommandActions::getPlayerLifestate)
                )
                .then(Commands.literal("set")
                .requires(checkSourceAdminPerms)
                    .then(LIFESTATE_ARG
                        .executes(CommandActions::setPlayerLifestate)
                    )
                )
            )
        )
        .then(Commands.literal("cs_test")
            .executes{ctx ->
                val level = ctx.source.level
                
                for (player in level.server.playerList.players) {
                    if (level.gameState.ticksPassed > (20 * 60 * 60).toUInt()) {
                        ServerPlayNetworking.send(player, ClientboundControlSwapPhasePayload(ControlSwapPhase.Shop))
                    } else {
                        ServerPlayNetworking.send(player, ClientboundControlSwapPhasePayload(ControlSwapPhase.Scramble))
                    }
                }
                
                1
            }
        )
    )}
}