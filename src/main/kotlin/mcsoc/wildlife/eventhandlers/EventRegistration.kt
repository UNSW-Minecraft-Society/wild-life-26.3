package mcsoc.wildlife.eventhandlers

import mcsoc.wildlife.eventhandlers.commands.registerCommands
import mcsoc.wildlife.eventhandlers.packets.registerCustomPayloads
import mcsoc.wildlife.eventhandlers.packets.registerPayloadHandlers


fun registerEvents() {
    registerCommands()
    registerTickEvents()
    registerPlayerConnectionEvents()
    registerCustomPayloads()
    registerPayloadHandlers()
    registerPlayerDeathEvent()
    registerDamageEvents()

    registerCustomPayloads()
    registerPayloadHandlers()
}
