package mcsoc.wildlife.datatrackers.teams

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder

import net.minecraft.server.level.ServerLevel
import net.minecraft.world.scores.PlayerTeam
import net.minecraft.world.scores.Scoreboard

import mcsoc.wildlife.datatrackers.LevelDataType
import mcsoc.wildlife.datatrackers.LevelTiedData
import mcsoc.wildlife.datatrackers.playerdata.LifeState
import mcsoc.wildlife.datatrackers.scoreboardDisplay


class TeamDataTracker() : LevelTiedData(), TeamDataHolder {
    override fun getType(): LevelDataType<*> = LevelDataType.PlayerData
    companion object {
        val CODEC: MapCodec<TeamDataTracker> = MapCodec.unit(TeamDataTracker())
    }
    
    override lateinit var scoreboard: Scoreboard

    override fun setTiedLevel(level: ServerLevel) {
        super.setTiedLevel(level)
        scoreboard = level.scoreboardDisplay.scoreboard
    }
    
    override val lifeTeams: MutableMap<LifeState, PlayerTeam> = mutableMapOf()
}