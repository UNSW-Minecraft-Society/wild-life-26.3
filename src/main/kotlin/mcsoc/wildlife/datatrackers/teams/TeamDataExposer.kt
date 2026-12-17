package mcsoc.wildlife.datatrackers.teams

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.util.StringRepresentable
import net.minecraft.world.scores.PlayerTeam
import net.minecraft.world.scores.Scoreboard
import net.minecraft.world.scores.Team
import net.minecraft.world.scores.TeamColor
import java.util.Optional


sealed class LifeState(val id: String, val next: LifeState?, val friendlyFire: Boolean?, val colour: TeamColor) : StringRepresentable {
    companion object {
        val values: Set<LifeState> = LifeState::class.sealedSubclasses
            .mapNotNull{ it.objectInstance }.toSet()
        
        fun fromId(id: String): LifeState? {
            return values.find{ it.id == id }
        }
            
        val CODEC: Codec<LifeState> = StringRepresentable.fromValues{
            values.toTypedArray()
        }
    }
    
    object Green : LifeState("green", Red, false, TeamColor.GREEN)
    object Red : LifeState("red", null, true, TeamColor.RED)
    object Inactive : LifeState("spectator", null, null, TeamColor.GRAY)

    override fun getSerializedName(): String = id
}


interface TeamDataExposer {
    val lifeTeams: Map<LifeState, PlayerTeam>
    val scoreboard: Scoreboard
    
    fun getOrInitTeam(state: LifeState): PlayerTeam
}

internal interface TeamDataHolder : TeamDataExposer {
    override val lifeTeams: MutableMap<LifeState, PlayerTeam>

    override fun getOrInitTeam(state: LifeState): PlayerTeam {
        return lifeTeams.getOrPut(state){
            PlayerTeam(scoreboard, state.id)
                .also { it.color = Optional.of(state.colour) }
                .also { it.isAllowFriendlyFire = state.friendlyFire ?: false }
                .also { it.setPlayerPrefix(Component.literal("[${state.id.uppercase()[0]}] ")) }
        }
    }
}