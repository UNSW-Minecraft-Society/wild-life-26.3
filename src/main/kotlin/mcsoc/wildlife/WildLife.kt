package mcsoc.wildlife

import mcsoc.wildlife.eventhandlers.registerEvents
import mcsoc.wildlife.tests.registerTests
import net.fabricmc.api.ModInitializer
import net.minecraft.resources.Identifier
import org.slf4j.LoggerFactory

object WildLife : ModInitializer {
	const val MOD_ID: String = "wild-life"
	
	@JvmField
	val LOGGER = LoggerFactory.getLogger(MOD_ID)!!

	override fun onInitialize() {
		// runs as soon as Minecraft is in a mod-load-ready state.
		LOGGER.info("Hello Fabric world!")

        registerEvents()
        registerTests()
	}

	fun id(path: String): Identifier = Identifier.fromNamespaceAndPath(MOD_ID, path)
}
