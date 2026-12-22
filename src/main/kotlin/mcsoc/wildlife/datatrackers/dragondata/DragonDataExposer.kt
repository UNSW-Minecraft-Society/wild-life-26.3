package mcsoc.wildlife.datatrackers.dragondata

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.datatrackers.timer.MutableTimeHolder
import mcsoc.wildlife.utils.CODEC
import mcsoc.wildlife.utils.ticks
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.player.Player
import java.util.*
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import net.minecraft.core.UUIDUtil
import kotlin.collections.mutableListOf
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

class DragonData(val playerName: String) {

    companion object {
        val CODEC: Codec<PlayerData> = RecordCodecBuilder.create{ it ->
            it.group(
                Codec.STRING.fieldOf("player_name").forGetter(PlayerData::playerName),
                Codec.INT.listOf().fieldOf("points").forGetter(PlayerData::points),
                Codec.INT.fieldOf("points").forGetter(PlayerData::pointsThisRound),
                Codec.INT.fieldOf("multiplier").forGetter(PlayerData::multiplier),
                LifeState.CODEC.fieldOf("lifestate").forGetter(PlayerData::lifestate),
                Duration.CODEC.fieldOf("timer").forGetter { p -> p.timer.time },
                UUIDUtil.CODEC.optionalFieldOf("trackedPlayer").forGetter { Optional.ofNullable(it.trackedPlayer) },
                UUIDUtil.CODEC.listOf().fieldOf("trackingPlayers").forGetter(PlayerData::trackingPlayers),
            ).apply(it, ::PlayerData)}
    }

    private var points: MutableList<Int> = mutableListOf()
    val totalPoints get() = points.sum()

    var pointsThisRound = 0
    var multiplier = 1
    var lifestate: LifeState = LifeState.Green
    var timer = object : MutableTimeHolder {
        override var time: Duration = Duration.ZERO
        override fun tick() { time += 1.ticks }
        override fun reset() { time = Duration.ZERO }
    }

    var trackedPlayer: UUID? = null
    var trackingPlayers: MutableList<UUID> = mutableListOf()

    private constructor(playerName: String, points: List<Int>, pointsThisRound: Int, multiplier: Int, lifestate: LifeState, timer: Duration, trackedPlayer: Optional<UUID>, trackingPlayers: MutableList<UUID>) : this(playerName) {
        this.points.addAll(points)
        this.multiplier = multiplier
        this.lifestate = lifestate
        this.timer.time = timer
        this.trackedPlayer = trackedPlayer.getOrNull()
        this.trackingPlayers = trackingPlayers.toMutableList()
    }

    fun onDeath() {
        lifestate = lifestate.next ?: lifestate
    }

    fun restoreLife() {
        lifestate = LifeState.Green
    }

    fun resetData() {
        timer.reset()
        points.clear()
        pointsThisRound = 0
        multiplier = 1
        lifestate = LifeState.Green
        trackedPlayer = null
        trackingPlayers.clear()
    }

    // should be only ticked when active (from level.tickgame())
    fun tickTimer() {
        timer.tick()
    }


    fun scorePoints(amount: Int) {
        pointsThisRound += amount * multiplier
        if (pointsThisRound < 0) pointsThisRound = 0
    }

    fun onRoundEnd() {
        points.addLast(if (isEligibleForPoints()) pointsThisRound else 0)
        resetRoundData()
    }

    private fun isEligibleForPoints(): Boolean {
        return timer.time > POINT_TIME_REQUIREMENT
    }

    private fun resetRoundData() {
        timer.reset()
        multiplier = 1
        lifestate = LifeState.Green
        pointsThisRound = 0
        restoreLife()
        trackedPlayer = null
        trackingPlayers.clear()
    }

    override fun toString(): String =
        "Player Info:\n" +
                "  time: ${timer.time}\n" +
                "  points: ${points}\n" +
                "  round points: ${pointsThisRound}\n" +
                "  multiplier: ${multiplier}\n" +
                "  lifestate: ${lifestate}\n" +
                "  trackedPlayer: ${trackedPlayer}\n" +
                "  tracked by: ${trackingPlayers}\n"
}


interface DragonDataExposer {
    val attackers: MutableMap<UUID, Float>
    val killed: Boolean
}

internal interface DragonDataHolder : DragonDataExposer {
    override var attackers: MutableMap<UUID, Float>
    override var killed: Boolean
}