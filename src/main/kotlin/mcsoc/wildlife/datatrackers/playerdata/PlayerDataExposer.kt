package mcsoc.wildlife.datatrackers.playerdata

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.datatrackers.timer.MutableTimeHolder
import mcsoc.wildlife.utils.CODEC
import mcsoc.wildlife.utils.PlayerTracker
import mcsoc.wildlife.utils.ticks
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.player.Player
import java.util.*
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import net.minecraft.core.UUIDUtil
import kotlin.collections.mutableListOf


val POINT_TIME_REQUIREMENT = 100.minutes

class PlayerData(val playerName: String) {

    fun <T> Codec<T>.mutableSetOf(): Codec<MutableSet<T>> {
        return this.listOf().xmap(
            { list -> list.toMutableSet() }, // Decode: List -> MutableSet
            { set -> set.toList() }          // Encode: MutableSet -> List
        )
    }

    companion object {
        val CODEC: Codec<PlayerData> = RecordCodecBuilder.create{it.group(
            Codec.STRING.fieldOf("player_name").forGetter(PlayerData::playerName),
            Codec.INT.listOf().fieldOf("points").forGetter(PlayerData::points),
            Codec.INT.fieldOf("multiplier").forGetter(PlayerData::multiplier),
            LifeState.CODEC.fieldOf("lifestate").forGetter(PlayerData::lifestate),
            Duration.CODEC.fieldOf("timer").forGetter { p -> p.timer.time },
            UUIDUtil.CODEC.fieldOf("trackedPlayer").forGetter(PlayerData::trackedPlayer),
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

    private constructor(playerName: String, points: List<Int>, multiplier: Int, lifestate: LifeState, timer: Duration, trackedPlayer: UUID?, trackingPlayers: MutableList<UUID>) : this(playerName) {
        this.points.addAll(points)
        this.multiplier = multiplier
        this.lifestate = lifestate
        this.timer.time = timer
        this.trackedPlayer = trackedPlayer
        this.trackingPlayers = trackingPlayers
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


interface PlayerDataExposer {
    val player_data: Map<UUID, PlayerData>
    
    fun resetData()
    fun onRoundEnd()
    fun getPlayerData(player: UUID, playerName: String = "Err"): PlayerData
    fun getPlayerData(player: Player) = getPlayerData(player.uuid, player.displayName.string)
    
    val activePlayers: MutableCollection<UUID>
    val activePlayerData: Iterable<PlayerData>
        get() = player_data.filter{it.key in activePlayers}.values
}

fun ServerLevel.getActivePlayers() = this.playerData.activePlayers.shuffled().mapNotNull(this.server.playerList::getPlayer)

internal interface PlayerDataHolder : PlayerDataExposer {
    override val player_data: MutableMap<UUID, PlayerData>
    override fun getPlayerData(player: UUID, playerName: String): PlayerData = player_data.getOrPut(player){PlayerData(playerName)}

    override fun resetData() {
        activePlayerData.forEach(PlayerData::resetData)
        activePlayers.clear()

        // if anyone ends up calling this function, make sure that whatever calls this also runs PlayerTracker.clearGlowing()
    }

    override fun onRoundEnd() {
        activePlayerData.forEach { it.onRoundEnd() }
    }
}