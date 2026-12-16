package mcsoc.wildlife.datatrackers.gamedata

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import mcsoc.wildlife.datatrackers.LevelDataType
import mcsoc.wildlife.datatrackers.LevelTiedData
import mcsoc.wildlife.wildcards.Wildcard
import mcsoc.wildlife.utils.CODEC
import mcsoc.wildlife.utils.inWholeTicks
import net.minecraft.server.level.ServerLevel
import java.util.Optional
import kotlin.jvm.optionals.getOrNull
import kotlin.time.Duration
import kotlin.time.TimeSource


class GameStateTracker() : LevelTiedData(), GameDataHolder {
    override fun getType() = LevelDataType.GameState
    companion object {
        val CODEC: MapCodec<GameStateTracker> = RecordCodecBuilder.mapCodec{it.group(
            GamePhase.CODEC.fieldOf("game_phase").forGetter(GameStateTracker::phase),
            Codec.INT.fieldOf("point_multiplier").forGetter(GameStateTracker::pointMultiplier),
            Wildcard.CODEC.optionalFieldOf("activeCard").forGetter(GameStateTracker::activeCardOptional),
            Codec.INT.fieldOf("time").forGetter(GameStateTracker::ticks)
        ).apply(it, ::GameStateTracker)}
    }
    private constructor(phase: GamePhase, multiplier: Int, activeCard: Optional<Wildcard>, ticks: Int) : this() {
        this.phase = phase
        pointMultiplier = multiplier
        this.activeCard = activeCard.getOrNull()
        this.ticks = ticks
    }

    override fun setTiedLevel(level: ServerLevel) {
        super.setTiedLevel(level)
        this.tiedLevel = level
    }
    override lateinit var tiedLevel: ServerLevel
    override var phase: GamePhase = GamePhase.Inactive
    override var pointMultiplier = 1
    override var sessionNumber: UInt = 0u
    override var activeCard: Wildcard? = null
        get() = if (phase.isRunning) field else null
    private val activeCardOptional get() = Optional.ofNullable(activeCard)

    override var ticks: Int = 0
    override fun tick() { ticks++ }
    override fun resetTicks() { ticks = 0 }
}