package mcsoc.wildlife.datatrackers.playerdata

import java.util.Optional

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.UUIDUtil
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.player.Player

import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.datatrackers.teams.LifeState
import mcsoc.wildlife.datatrackers.timer.MutableTimeHolder
import mcsoc.wildlife.utils.CODEC
import mcsoc.wildlife.utils.ticks
import java.util.UUID



val DEFAULT_POINT_TIME_REQUIREMENT = 100.minutes
// This is meant to be ephemeral
var pointTimeRequirement = DEFAULT_POINT_TIME_REQUIREMENT

class PlayerData(val playerName: String) {

    companion object {
        val CODEC: Codec<PlayerData> = RecordCodecBuilder.create{ it ->
            it.group(
            Codec.STRING.fieldOf("player_name").forGetter(PlayerData::playerName),
            Codec.INT.listOf().fieldOf("points").forGetter(PlayerData::points),
            Codec.INT.fieldOf("pointsThisRound").forGetter(PlayerData::pointsThisRound),
            Codec.INT.fieldOf("killPointsThisRound").forGetter(PlayerData::killPointsThisRound),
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
    var killPointsThisRound = 0
    var multiplier = 1
    var lifestate: LifeState = LifeState.Green
    var timer = object : MutableTimeHolder {
        override var time: Duration = Duration.ZERO
        override fun tick() { time += 1.ticks }
        override fun reset() { time = Duration.ZERO }
    }

    var trackedPlayer: UUID? = null
    var trackingPlayers: MutableList<UUID> = mutableListOf()

    private constructor(playerName: String, points: List<Int>, pointsThisRound: Int, killedPointsThisRound: Int, multiplier: Int, lifestate: LifeState, timer: Duration, trackedPlayer: Optional<UUID>, trackingPlayers: MutableList<UUID>) : this(playerName) {
        this.points.addAll(points)
        this.pointsThisRound = pointsThisRound
        this.killPointsThisRound = killedPointsThisRound
        this.multiplier = multiplier
        this.lifestate = lifestate
        this.timer.time = timer
        this.trackedPlayer = trackedPlayer.orElse(null)
        this.trackingPlayers = trackingPlayers.toMutableList()
    }
    
    fun onDeath() {
        lifestate = lifestate.next ?: lifestate
    }
    
    fun restoreLife() {
        lifestate = LifeState.Green
    }

    private fun resetRoundData() {
        timer.reset()
        multiplier = 1
        lifestate = LifeState.Green
        pointsThisRound = 0
        killPointsThisRound = 0
        restoreLife()
        trackedPlayer = null
        trackingPlayers.clear()
    }

    fun resetData() {
        resetRoundData()
        points.clear()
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
        return timer.time > pointTimeRequirement
    }
    
    override fun toString(): String = 
        "Player Info:\n" +
        "  time: ${timer.time}\n" +
        "  points: ${points}\n" +
        "  round points: ${pointsThisRound}\n" +
        "  killed points: ${killPointsThisRound}\n" +
        "  multiplier: ${multiplier}\n" +
        "  lifestate: ${lifestate}\n" +
        "  trackedPlayer: ${trackedPlayer}\n" +
        "  tracked by: ${trackingPlayers}\n"
}

class SoulboundGroup(
    val playerIDs: List<UUID>, var isTeleporting: Boolean = false,
    var isDying: Boolean = false, var lifestate: LifeState = LifeState.Green
) {
    companion object {
        val CODEC: Codec<SoulboundGroup> = RecordCodecBuilder.create{it.group(
            UUIDUtil.STRING_CODEC.listOf()
                .fieldOf("player_ids")
                .forGetter(SoulboundGroup::playerIDs),
            Codec.BOOL.fieldOf("is_teleporting").forGetter(SoulboundGroup::isTeleporting),
            Codec.BOOL.fieldOf("is_dying").forGetter(SoulboundGroup::isDying),
            LifeState.CODEC.fieldOf("lifestate").forGetter(SoulboundGroup::lifestate)
        ).apply(it, ::SoulboundGroup)}
    }
    val size = playerIDs.size
}

interface PlayerDataExposer {
    val player_data: Map<UUID, PlayerData>
    
    fun resetData()
    fun onRoundEnd()
    fun getPlayerData(player: UUID, playerName: String = "Err"): PlayerData
    fun getPlayerData(player: Player) = getPlayerData(player.uuid, player.plainTextName)
    
    val activePlayers: MutableCollection<UUID>
    val activePlayerData: Iterable<PlayerData>
        get() = player_data.filter{it.key in activePlayers}.values

    fun getSoulboundPlayerGroup(playerID: UUID): SoulboundGroup?
    fun getSoulboundPlayerID(playerID: UUID): UUID?
    fun lifestateSoulboundGroups(lifestate: LifeState): Collection<SoulboundGroup>

    val soulboundGroups: MutableCollection<SoulboundGroup>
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

    override fun getSoulboundPlayerGroup(playerID: UUID): SoulboundGroup? = soulboundGroups.find { it.playerIDs.contains(playerID) }

    override fun getSoulboundPlayerID(playerID: UUID): UUID? {
        val groupIDs = getSoulboundPlayerGroup(playerID)?.playerIDs
        val index = groupIDs?.indexOf(playerID)
        return if (index != null && index != -1) {
            groupIDs[(index + 1) % groupIDs.size]
        } else null
    }

    override fun lifestateSoulboundGroups(lifestate: LifeState) = soulboundGroups.filter { it.lifestate == lifestate }
}