package mcsoc.wildlife.client

import com.mojang.authlib.minecraft.client.MinecraftClient
import com.mojang.blaze3d.platform.InputConstants

import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents

import mcsoc.wildlife.WildLife.LOGGER
import mcsoc.wildlife.client.eventhandlers.packets.registerPayloadHandlers
import net.minecraft.resources.Identifier


object WildLifeClient : ClientModInitializer {
	override fun onInitializeClient() {
		// runs as soon as the client is in a mod-load-ready state.
		LOGGER.info("Hello Fabric client!")

		val oldJumpKey: KeyMapping? = null
        registerPayloadHandlers()
    }
}
