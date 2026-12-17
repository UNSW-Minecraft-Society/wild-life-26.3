package mcsoc.wildlife.eventhandlers.commands

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.context.CommandContext
import mcsoc.wildlife.WildLife
import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.gameeffects.endCurrentRound
import mcsoc.wildlife.gameeffects.startCountdown
import mcsoc.wildlife.wildcards.scheduleGroupTP
import mcsoc.wildlife.wildcards.shuffleSoulboundGroups
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.network.chat.Component


object CommandActions {
    fun example(ctx: CommandContext<CommandSourceStack>): Int {
        WildLife.LOGGER.info("example command")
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

    fun clearSoulboundGroups(ctx: CommandContext<CommandSourceStack>): Int {
        ctx.source.level.playerData.soulboundGroups.clear()
        return 1
    }

    fun getSoulboundGroups(ctx: CommandContext<CommandSourceStack>): Int {
        val level = ctx.source.level
        for (group in level.playerData.soulboundGroups) {
            ctx.source.sendSystemMessage(Component.literal(group.playerIDs.map {
                id -> level.getPlayerInAnyDimension(id)?.toString() ?: id.toString()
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
}