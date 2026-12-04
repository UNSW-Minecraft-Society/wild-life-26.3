package mcsoc.client.wildlife

import mcsoc.wildlife.WildLife.LOGGER
import net.fabricmc.api.ClientModInitializer
import net.minecraft.resources.Identifier


object WildLifeClient : ClientModInitializer {
	override fun onInitializeClient() {
		// runs as soon as the client is in a mod-load-ready state.
		LOGGER.info("Hello Fabric client!")
		
	}
}
