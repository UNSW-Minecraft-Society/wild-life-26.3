package mcsoc.wildlife.datatrackers.gameevents

import mcsoc.wildlife.datatrackers.gameevents.GameEvent
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import java.util.Queue
import java.util.UUID
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds


interface GameEventsExposer {
    fun queueEvent(event: GameEvent)
    fun queueEvents(events: Iterable<GameEvent>)
    fun reset()
    
    fun queueGameStartCounter(countdownTime: Duration)
    fun queuePlayerTP(playerID: UUID, pos: Vec3, dim: ResourceKey<Level>)
    fun queuePlayerTPCountdown(playerID: UUID, pos: Vec3, dim: ResourceKey<Level>, countdownTime: Duration)
    fun queueSoulboundDeathCooldown(playerID: UUID, cooldownTime: Duration)

    fun tick()
}

interface GameEventsHolder : GameEventsExposer {
    val eventQueue: Queue<GameEvent>
    fun getCurrTime(): Duration
    fun triggerGameEvent(event: GameEvent)
    
    override fun queueEvent(event: GameEvent) {
        eventQueue.add(event)
    }
    override fun queueEvents(events: Iterable<GameEvent>) {
        eventQueue.addAll(events)
    }
    
    override fun queueGameStartCounter(countdownTime: Duration) {
        queueEvent(GameEvent.GameStartCounterEvent(getCurrTime(), countdownTime))
    }

    override fun queuePlayerTP(playerID: UUID, pos: Vec3, dim: ResourceKey<Level>) {
        queueEvent(GameEvent.PlayerTPEvent(getCurrTime(), playerID, pos, dim))
    }

    override fun queuePlayerTPCountdown(playerID: UUID, pos: Vec3, dim: ResourceKey<Level>, countdownTime: Duration) {
        queueEvent(GameEvent.PlayerTPCountdownEvent(getCurrTime(), playerID, pos, dim, countdownTime))
    }

    override fun queueSoulboundDeathCooldown(playerID: UUID, cooldownTime: Duration) {
        queueEvent(GameEvent.SoulboundDeathCooldownEvent(getCurrTime() + cooldownTime, playerID))
    }
    
    private fun dequeueEventsToTrigger(): Iterable<GameEvent> {
        val eventsToTrigger: MutableCollection<GameEvent> = mutableSetOf()
        while (eventQueue.isNotEmpty() && eventQueue.peek().hasExpired(getCurrTime()))
            eventsToTrigger.add(eventQueue.poll() ?: break)
        return eventsToTrigger
    }

    override fun reset() {
        this.eventQueue.clear()
    }
    
    override fun tick() {
        for (event in dequeueEventsToTrigger()) triggerGameEvent(event)
    }
}