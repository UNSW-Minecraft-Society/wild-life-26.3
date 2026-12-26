package mcsoc.wildlife.datatrackers.teams

import com.mojang.serialization.Codec
import net.minecraft.ChatFormatting
import net.minecraft.util.StringRepresentable
import net.minecraft.world.scores.TeamColor


sealed class LifeState(
    val id: String, val intId: Int, val next: LifeState?, 
    val friendlyFire: Boolean?, val teamColour: TeamColor, val chatColour: ChatFormatting
) : StringRepresentable {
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
    
    object Green : LifeState("green", 1, LifeState.Red, false, TeamColor.GREEN, ChatFormatting.GREEN) {
        override fun getsPointsForKill(target: LifeState): Boolean = (target == Green)
    }
    object Red : LifeState("red", 2, null, true, TeamColor.RED, ChatFormatting.RED) {
        override fun getsPointsForKill(target: LifeState): Boolean {
            return true
        }
    }
    object Inactive : LifeState("spectator", 0, null, null, TeamColor.GRAY, ChatFormatting.GRAY) {
        override fun getsPointsForKill(target: LifeState): Boolean? {
            return null
        }
    }
    
    abstract fun getsPointsForKill(target: LifeState): Boolean?
    override fun getSerializedName(): String = id
}