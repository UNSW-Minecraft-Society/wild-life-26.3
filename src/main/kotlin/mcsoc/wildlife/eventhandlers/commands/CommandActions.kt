package mcsoc.wildlife.eventhandlers.commands

import com.mojang.brigadier.arguments.BoolArgumentType
import com.mojang.brigadier.arguments.DoubleArgumentType
import com.mojang.brigadier.arguments.FloatArgumentType
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import mcsoc.wildlife.WildLife
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.network.chat.Component


object CommandActions {
    fun test(ctx: CommandContext<CommandSourceStack>): Int {
        return 1
    }

    fun track(ctx: CommandContext<CommandSourceStack>): Int {
        val source = ctx.source
//        val trackerPlayerData = source.level.player_data[EntityArgument.getPlayer(ctx, PLAYER_ARGUMENT).uuid]
//        source.sendSystemMessage(Component.literal("$trackerPlayerData"))
//        val trackedPlayerData = bruh

        return 1
    }
}