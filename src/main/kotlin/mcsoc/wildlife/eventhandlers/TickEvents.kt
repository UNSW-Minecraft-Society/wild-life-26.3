package mcsoc.wildlife.eventhandlers

import mcsoc.wildlife.datatrackers.eventScheduler
import mcsoc.wildlife.datatrackers.gameClock
import mcsoc.wildlife.datatrackers.gameState
import mcsoc.wildlife.gameeffects.tickGame
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents


fun registerTickEvents() {
    registerGameClockTick()
    registerGameEventsTick()
    registerPlayerTrackerTick()
}

fun registerGameClockTick() {
    ServerTickEvents.START_SERVER_TICK.register{ it.overworld().gameClock.tick() }
}

fun registerGameEventsTick() {
    ServerTickEvents.START_SERVER_TICK.register{ it.overworld().eventScheduler.tick() }
}

fun registerPlayerTrackerTick() {
    ServerTickEvents.END_SERVER_TICK.register{
        val level = it.overworld()
        for (i in 0u until level.gameClock.timerTick) {
            level.tickGame()
        }
    }
}