package mcsoc.wildlife.wildcards

import com.mojang.serialization.Codec
import mcsoc.wildlife.datatrackers.playerData
import mcsoc.wildlife.utils.TrackableResult
import mcsoc.wildlife.utils.runFunction
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.StringRepresentable


/* WILDCARDS:
 *  1: Spring Bloom
 *  2: Mob Infection
 *  3: Sneaky Spies
 *
 *  4: Rules for Fools
 *  5: Soulbound
 *  6: Out of Control
 *
 *  7: Brilliant Behemoth
 *  8: Festival Nights
 *  9: Finale
 */
sealed class Wildcard(protected val namespace: String) : StringRepresentable {
    
    // Example wildcard impl to test w/ the example datapack and showcase usage
    data object Example : DatapackWildcard("example") {
        override fun start(level: ServerLevel) {
            // call some plugin function
            super.start(level)
        }
    }
    
    // Spring Bloom
    // data object SpringBloom : DatapackWildcard("flowerpower")

    // Mob Infection
    data object MobInfection : DatapackWildcard("mobinfection") {
        override fun allowsTracking(player: ServerPlayer, target: ServerPlayer): TrackableResult {
            return if (player.team != target.team) {
                TrackableResult.MobInfectionSuccess
            } else {
                TrackableResult.MobInfectionSameTeam
            }
        }
    }

    
    // Sneaky Spies
    // data object SneakySpies : DatapackWildcard("sneakyspies")

    // Rules for Fools
    data object RulesForFools : DatapackWildcard("rulesforfools")

    // Soulbound
    data object Soulbound : Wildcard("soulbound") {
        var phase: SoulboundPhase = SoulboundPhase.INACTIVE
        override fun init(level: ServerLevel) = initSoulbound(level)
        override fun start(level: ServerLevel) = startSoulbound(level)
        override fun end(level: ServerLevel) = endSoulbound(level)
        override fun terminate(level: ServerLevel) = terminateSoulbound(level)
        override fun onTick(level: ServerLevel) = tickSoulbound(level)
        override fun onPlayerKill(level: ServerLevel, killed: ServerPlayer, killer: ServerPlayer?) = onDeathSoulbound(level, killed)
        override fun onPlayerDamaged(level: ServerLevel, damaged: ServerPlayer) = onPlayerDamagedSoulbound(level, damaged)
        override fun allowsTracking(player: ServerPlayer, target: ServerPlayer): TrackableResult {
            val group = player.level().playerData.getSoulboundPlayerGroup(player.uuid)
            return if (group != null && group.playerIDs.contains(target.uuid)) {
                TrackableResult.SoulboundSuccess
            } else {
                TrackableResult.Success()
            }
        }
    }

    // Out of Control 
    data object ControlSwap : Wildcard("controlswap") {
        override fun init(level: ServerLevel) = initControlSwap(level)
        override fun start(level: ServerLevel) = startControlSwap(level)
        override fun end(level: ServerLevel) = endControlSwap(level)
        override fun terminate(level: ServerLevel) = terminateControlSwap(level)
    }

    // Festival Nights
    // data object FestivalNights : DatapackWildcard("festivalnights")

    // Brilliant Behemoth
    // data object BrilliantBehemoth : DatapackWildcard("brilliantbehemoth")

    // Finale
    // data object Finale : Wildcard("finale")


    // For constructing DatapackWildcards for unknown namespaces (testing). Will not serialise.
    // DO NOT RELY ON THIS!!!
    private class Unregistered(namespace: String) : DatapackWildcard(namespace)

    sealed class DatapackWildcard(namespace: String) : Wildcard(namespace) {
        override fun init(level: ServerLevel) {
            // run function namespace/initialise
            runFunction(namespace, "interface/initialise", level.server, level = level)
        }
        override fun start(level: ServerLevel) {
            // run function namespace/start
            runFunction(namespace, "interface/start", level.server, level = level)
        }
        override fun end(level: ServerLevel) {
            // run function namespace/end
            runFunction(namespace, "interface/end", level.server, level = level)
        }
        override fun terminate(level: ServerLevel) {
            // run function namespace/terminate
            runFunction(namespace, "interface/terminate", level.server, level = level)
        }
        override fun onTick(level: ServerLevel) {
            // run function namespace/tick
            runFunction(namespace, "interface/tick", level.server, level = level)
        }
        override fun onPlayerKill(level: ServerLevel, killed: ServerPlayer, killer: ServerPlayer?) {
            killer?.let{ runFunction(namespace, "interface/onkill", killer, level = level) }
            runFunction(namespace, "interface/ondeath", killed, level = level)
        }
        override fun onPlayerDamaged(level: ServerLevel, damaged: ServerPlayer) {
            runFunction(namespace, "interface/ondamage", damaged, level = level)
        }
    }
    
    companion object {
        val cardList = (Wildcard::class.sealedSubclasses + DatapackWildcard::class.sealedSubclasses)
            .mapNotNull { it.objectInstance }
            .toTypedArray()
            
        val CODEC: Codec<Wildcard> = StringRepresentable.fromValues{cardList}
        
        fun fromNamespace(name: String): Wildcard? {
            for (card in cardList) {
                if (card.serializedName == name) return card
            }
            // TODO check if namespace is valid
            return Unregistered(name)
        }
    }
    
    abstract fun init(level: ServerLevel)
    abstract fun start(level: ServerLevel)
    abstract fun end(level: ServerLevel)
    abstract fun terminate(level: ServerLevel)

    open fun onTick(level: ServerLevel) {}
    open fun onPlayerKill(level: ServerLevel, killed: ServerPlayer, killer: ServerPlayer? = null) {}
    open fun onPlayerDamaged(level: ServerLevel, damaged: ServerPlayer) {}

    open fun allowsTracking(player: ServerPlayer, target: ServerPlayer): TrackableResult = TrackableResult.TrackerDisabled

    override fun getSerializedName(): String = namespace
}