package mcsoc.wildlife.eventhandlers.commands

import com.mojang.brigadier.arguments.StringArgumentType
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.commands.arguments.UuidArgument


const val ROOT_NODE = "wildlife"
 
internal const val EXAMPLE_ARGUMENT = "node"
private val EXAMPLE_ARG_EXAMPLE get() = Commands.argument(EXAMPLE_ARGUMENT, UuidArgument.uuid())

internal const val DATAPACK_ARGUMENT = "datapack"
private val DATAPACK_ARG get() = Commands.argument(DATAPACK_ARGUMENT, StringArgumentType.word())
    .suggests(DatapackSuggestionProvider())
    
internal const val WILDCARD_ARGUMENT = DATAPACK_ARGUMENT
private val WILDCARD_ARG get() = Commands.argument(WILDCARD_ARGUMENT, StringArgumentType.word())
    .suggests(WildcardSuggestionProvider())

const val SOULBOUND_NODE = "soulbound"

internal const val PLAYER_ARGUMENT = "player"
private val PLAYER_ARG get() = Commands.argument(PLAYER_ARGUMENT, EntityArgument.player())

fun registerCommands() {
    CommandRegistrationCallback.EVENT.register{dispatcher, buildContext, selection -> dispatcher.register(
    Commands.literal(ROOT_NODE)
        .then(Commands.literal("example")
            .executes(CommandActions::example)
        )
        .then(Commands.literal("game")
            .then(Commands.literal("start")
                .then(WILDCARD_ARG
                    .executes(CommandActions::startWildcard)
                )
            )
            .then(Commands.literal("end")
                .executes(CommandActions::endWildcard)
            )
        )
        .then(Commands.literal(SOULBOUND_NODE)
            .then(Commands.literal("clear")
                .executes(CommandActions::clearSoulboundGroups)
            )
            .then(Commands.literal("get")
                .executes(CommandActions::getSoulboundGroups
                )
                .then(Commands.literal("trigger_tp")
                    .then(PLAYER_ARG
                        .executes(CommandActions::triggerSoulboundTeleport)
                    )
                )
            )
        )
    )}
}