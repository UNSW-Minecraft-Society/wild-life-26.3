package mcsoc.wildlife.client

import com.mojang.authlib.minecraft.client.MinecraftClient
import com.mojang.blaze3d.platform.InputConstants
import mcsoc.wildlife.WildLife.LOGGER
import mcsoc.wildlife.client.datatrackers.clientControlSwapData
import mcsoc.wildlife.eventhandlers.commands.ROOT_NODE
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier


object WildLifeClient : ClientModInitializer {
	override fun onInitializeClient() {
		// runs as soon as the client is in a mod-load-ready state.
		LOGGER.info("Hello Fabric client!")

		val oldJumpKey: KeyMapping? = null
		
        ClientCommandRegistrationCallback.EVENT.register {dispatcher, buildContext -> 
			dispatcher.register(
			ClientCommands.literal(ROOT_NODE + "_test")
				.then(ClientCommands.literal("rebindKey").executes { ctx ->
					val jumpKey = Minecraft.getInstance().options.keyJump
					jumpKey.setKey(InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_M))
					KeyMapping.resetMapping()
					
					ctx.source.sendFeedback(Component.literal("Rebound jump."))
					1
				})
				.then(ClientCommands.literal("progressControlSwap").executes { ctx ->
					clientControlSwapData.progress()
					ctx.source.sendFeedback(Component.literal("Progressed CS to ${clientControlSwapData.phase}."))
					1
				})
			)
		}
	}
}
