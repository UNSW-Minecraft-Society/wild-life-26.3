package mcsoc.wildlife.datatrackers.gamedata

import com.mojang.serialization.Codec
import mcsoc.wildlife.utils.runFunction
import mcsoc.wildlife.wildcards.Wildcard
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.StringRepresentable


enum class GamePhase(val isRunning: Boolean, val isActive: Boolean) : StringRepresentable {
    Inactive(false, false),
    Countdown(true, false),
    Active(true, true),
    PostGame(true, false);

    override fun getSerializedName(): String = this.name
    
    companion object {
        val CODEC = StringRepresentable.fromEnum(GamePhase::values)
    }
}


interface GameStateExposer {
    val phase: GamePhase
    val pointMultiplier: Int
    val sessionNumber: UInt
    val ticks: Int
    
    val activeCard: Wildcard?
    
    fun startCountdown(wildcard: Wildcard)
    fun startGame()
    fun endGame()
    fun terminate()
    
    fun tick()
    fun resetTicks()
    
    fun resetPointMultiplier()
}

internal interface GameDataHolder : GameStateExposer {
    val tiedLevel: ServerLevel
    override var phase: GamePhase
    override var pointMultiplier: Int
    override var sessionNumber: UInt
    override var activeCard: Wildcard?
    
    override fun startCountdown(wildcard: Wildcard) {
        activeCard = wildcard
        phase = GamePhase.Countdown
        activeCard?.init(tiedLevel)
        sessionNumber++
    }
    
    override fun startGame() {
        phase = GamePhase.Active
        activeCard?.start(tiedLevel)
        resetTicks()
    }
    
    override fun endGame() {
        phase = GamePhase.PostGame
        activeCard?.end(tiedLevel)
    }

    override fun terminate() {
        activeCard?.terminate(tiedLevel)
        activeCard = null
        phase = GamePhase.Inactive
    }

    override fun resetPointMultiplier() {
        pointMultiplier = 1
    }
}