package mcsoc.wildlife.datatrackers.gameevents

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import mcsoc.wildlife.datatrackers.eventScheduler
import mcsoc.wildlife.datatrackers.gameevents.GameEvent.GameStartCounterEvent
import mcsoc.wildlife.datatrackers.gameevents.GameEvent.GameStartCounterEvent.Companion.INTERVAL
import mcsoc.wildlife.datatrackers.gameevents.GameEvent.PlayerTPEvent
import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.gameeffects.endCurrentRound
import mcsoc.wildlife.gameeffects.startActiveCard
import mcsoc.wildlife.utils.CODEC
import mcsoc.wildlife.utils.sendSound
import mcsoc.wildlife.utils.sendTitle
import mcsoc.wildlife.wildcards.TP_POINT_AWARD
import net.minecraft.core.UUIDUtil
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.Relative
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.portal.TeleportTransition
import net.minecraft.world.phys.Vec3
import java.util.UUID
import kotlin.reflect.KClass
import kotlin.reflect.full.companionObjectInstance
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Interface for the companion object of a GameEvent to implement
 */
private interface GameEventCompanion<T : GameEvent> {
    val id: String
    val codec: MapCodec<T>
}

fun <T : GameEvent> KClass<T>.getAllSealedSubclasses(): List<KClass<out T>> {
    return this.sealedSubclasses.flatMap {
        if (it.isSealed) {
            it.getAllSealedSubclasses()
        } else {
            listOf(it)
        }
    }
}

/**
 * Class to represent game events; actions that can be scheduled to trigger after some time (once `triggerTime` has
 * passed). These are queued up to the `GameEventTracker`.
 */
sealed class GameEvent(protected val triggerTime: Duration, private val id: String): Comparable<GameEvent> {
    companion object {
        val REGISTRY: Map<String, MapCodec<out GameEvent>> by lazy {
            GameEvent::class.getAllSealedSubclasses()
                .mapNotNull { it.companionObjectInstance as? GameEventCompanion<*> }
                .associate { it.id to it.codec }
        }
        
        val CODEC: Codec<GameEvent> = Codec.STRING.dispatch(GameEvent::id, REGISTRY::getValue)
    }
    

    abstract fun trigger(level: ServerLevel)
    
    fun hasExpired(currTime: Duration): Boolean {
        return triggerTime <= currTime
    }

    override fun compareTo(other: GameEvent): Int {
        return triggerTime.compareTo(other.triggerTime)
    }

    /**
     * Class to represent repeating game events, actions that repeat every `interval`, `count` amount of times.
     */
    sealed class RecursiveGameEvent<T: GameEvent>(triggerTime: Duration, id: String, protected val count: Long, private val interval: Duration) : GameEvent(triggerTime, id) {
        protected abstract fun recurseTrigger(level: ServerLevel)
        protected abstract fun concludeTrigger(level: ServerLevel)

        protected abstract fun createEvent(triggerTime: Duration, count: Long): RecursiveGameEvent<T>
        
        override fun trigger(level: ServerLevel) {
            if (count > 0) {
                recurseTrigger(level)
                level.eventScheduler.queueEvent(createEvent(triggerTime + interval, count - 1))
            } else {
                concludeTrigger(level)
            }
        }
    }

    /**
     * Class to represent game events which buffer till a player is online.
     */
    sealed class PlayerScheduledGameEvent<T: GameEvent>(triggerTime: Duration, id: String, protected val playerID: UUID) : GameEvent(triggerTime, id) {
        protected abstract fun recurseTrigger(level: ServerLevel)
        protected abstract fun concludeTrigger(level: ServerLevel, player: Player)

        protected abstract fun createEvent(triggerTime: Duration, playerID: UUID): PlayerScheduledGameEvent<T>

        override fun trigger(level: ServerLevel) {
            val player = level.getPlayerInAnyDimension(playerID)
            if (player == null) {
                recurseTrigger(level)
                level.eventScheduler.queueEvent(createEvent(triggerTime + 1.seconds, playerID))
            } else {
                concludeTrigger(level, player)
            }
        }
    }
    
    class GameStartCounterEvent private constructor(triggerTime: Duration, count: Long) :
        RecursiveGameEvent<GameStartCounterEvent>(triggerTime, id, count, INTERVAL) {
            
        constructor(triggerTime: Duration, startTime: Duration, _d: Unit = Unit) : this(triggerTime, (startTime / INTERVAL).toLong())
        companion object : GameEventCompanion<GameStartCounterEvent> {
            val INTERVAL = 1.seconds
            
            override val id: String = "gameStart"
            override val codec: MapCodec<GameStartCounterEvent> = RecordCodecBuilder.mapCodec{it.group(
                Duration.CODEC.fieldOf("time").forGetter(GameStartCounterEvent::triggerTime),
                Codec.LONG.fieldOf("second").forGetter(GameStartCounterEvent::count)
            ).apply(it, ::GameStartCounterEvent)}
        }
        
        override fun recurseTrigger(level: ServerLevel) {
            for (playerId in level.playerData.activePlayers) {
                val player = level.server.playerList.getPlayer(playerId) ?: continue
                
                player.sendTitle(Component.literal(count.toString()))
                player.sendSound(SoundEvents.NOTE_BLOCK_PLING.value())
            }
        }
        override fun concludeTrigger(level: ServerLevel) {
            level.startActiveCard()
        }
        override fun createEvent(triggerTime: Duration, count: Long) = GameStartCounterEvent(triggerTime, count)
    }
    
    
    class WildcardEndEvent private constructor(triggerTime: Duration) : 
        GameEvent(triggerTime, id) {
                
        companion object : GameEventCompanion<WildcardEndEvent> {            
            override val id: String = "wildcardStart"
            override val codec: MapCodec<WildcardEndEvent> = RecordCodecBuilder.mapCodec{it.group(
                Duration.CODEC.fieldOf("time").forGetter(WildcardEndEvent::triggerTime),
            ).apply(it, ::WildcardEndEvent)}
        }
        
        override fun trigger(level: ServerLevel) {
            level.endCurrentRound()
        }
    }

    class PlayerTPEvent(
        triggerTime: Duration, playerID: UUID, private val pos: Vec3, private val dim: ResourceKey<Level>
    ) : PlayerScheduledGameEvent<PlayerTPEvent>(triggerTime, id, playerID) {

        companion object : GameEventCompanion<PlayerTPEvent> {
            override val id: String = "playerTP"
            override val codec: MapCodec<PlayerTPEvent> = RecordCodecBuilder.mapCodec {it.group(
                Duration.CODEC.fieldOf("time").forGetter(PlayerTPEvent::triggerTime),
                UUIDUtil.STRING_CODEC.fieldOf("player_id").forGetter(PlayerTPEvent::playerID),
                Vec3.CODEC.fieldOf("pos").forGetter(PlayerTPEvent::pos),
                ResourceKey.codec(Registries.DIMENSION).fieldOf("dim").forGetter(PlayerTPEvent::dim)
            ).apply(it, ::PlayerTPEvent)}
        }

        override fun recurseTrigger(level: ServerLevel) {}

        override fun concludeTrigger(
            level: ServerLevel,
            player: Player
        ) {
            val targetLevel = level.server.getLevel(dim) ?: return
            val teleportTransition = TeleportTransition(targetLevel, pos, player.deltaMovement, player.yRot, player.xRot,
                TeleportTransition.PLAY_PORTAL_SOUND)
            player.teleport(teleportTransition)
            if (player is ServerPlayer) player.sendSound(SoundEvents.PLAYER_TELEPORT)
            level.playerData.getPlayerData(player).scorePoints(TP_POINT_AWARD)
            level.playerData.getSoulboundPlayerGroup(player.uuid)?.isTeleporting = false
        }

        override fun createEvent(triggerTime: Duration, playerID: UUID) = PlayerTPEvent(triggerTime, playerID, pos, dim)

    }

    class PlayerTPCountdownEvent private constructor(
        triggerTime: Duration, private val playerID: UUID, private val pos: Vec3,
        private val dim: ResourceKey<Level>, count: Long
    ) : RecursiveGameEvent<PlayerTPCountdownEvent>(triggerTime, id, count, INTERVAL) {
        constructor(
            triggerTime: Duration, playerID: UUID, pos: Vec3, dim: ResourceKey<Level>, startTime: Duration, _d: Unit = Unit
        ) : this(triggerTime, playerID, pos, dim, (startTime / GameStartCounterEvent.INTERVAL).toLong())

        companion object : GameEventCompanion<PlayerTPCountdownEvent> {
            val INTERVAL = 1.seconds

            override val id: String = "playerTPCountdown"
            override val codec: MapCodec<PlayerTPCountdownEvent> = RecordCodecBuilder.mapCodec {it.group(
                Duration.CODEC.fieldOf("time").forGetter(PlayerTPCountdownEvent::triggerTime),
                UUIDUtil.STRING_CODEC.fieldOf("player_id").forGetter(PlayerTPCountdownEvent::playerID),
                Vec3.CODEC.fieldOf("pos").forGetter(PlayerTPCountdownEvent::pos),
                ResourceKey.codec(Registries.DIMENSION).fieldOf("dim").forGetter(PlayerTPCountdownEvent::dim),
                Codec.LONG.fieldOf("count").forGetter(PlayerTPCountdownEvent::count)
            ).apply(it, ::PlayerTPCountdownEvent)}
        }

        override fun recurseTrigger(level: ServerLevel) {
            val player = level.getPlayerInAnyDimension(playerID) ?: return
            player.sendSystemMessage(Component.literal("Teleporting in $count..."))
        }

        override fun concludeTrigger(level: ServerLevel) {
            level.eventScheduler.queuePlayerTP(playerID, pos, dim)
        }

        override fun createEvent(triggerTime: Duration, count: Long) = PlayerTPCountdownEvent(triggerTime, playerID, pos, dim, count)
    }

    class SoulboundDeathCooldownEvent(triggerTime: Duration, private val playerID: UUID) : GameEvent(triggerTime, id) {

        companion object : GameEventCompanion<SoulboundDeathCooldownEvent> {
            override val id: String = "soulboundDeathCooldown"
            override val codec: MapCodec<SoulboundDeathCooldownEvent> = RecordCodecBuilder.mapCodec {it.group(
                Duration.CODEC.fieldOf("time").forGetter(SoulboundDeathCooldownEvent::triggerTime),
                UUIDUtil.STRING_CODEC.fieldOf("player_id").forGetter(SoulboundDeathCooldownEvent::playerID),
            ).apply(it, ::SoulboundDeathCooldownEvent)}
        }

        override fun trigger(level: ServerLevel) {
            val group = level.playerData.getSoulboundPlayerGroup(playerID) ?: return
            group.isDying = false
        }
    }
}