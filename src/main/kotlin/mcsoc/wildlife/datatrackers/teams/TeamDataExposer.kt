package mcsoc.wildlife.datatrackers.teams

import com.mojang.serialization.Codec
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.world.scores.PlayerTeam
import net.minecraft.world.scores.Scoreboard
import java.util.Optional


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
                .also { it.color = Optional.of(state.teamColour) }
                .also { it.isAllowFriendlyFire = state.friendlyFire ?: false }
                .also { it.setPlayerPrefix(Component.literal("[${state.id.uppercase()[0]}] ")) }
        }
    }
}