package mcsoc.wildlife.eventhandlers

import mcsoc.wildlife.datatrackers.dragonData
import mcsoc.wildlife.datatrackers.gameState
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.boss.enderdragon.EnderDragon


fun registerDamageEvents() {

    fun playerDamageEvent(damaged : ServerPlayer, source : DamageSource, baseDamageTaken : Float, damageTaken : Float) {
        val level = damaged.level()
        level.gameState.activeCard?.onPlayerDamaged(level, damaged)
    }

    fun dragonDamageEvent(dragon : EnderDragon, source : DamageSource, baseDamageTaken : Float, damageTaken : Float) {
        val level = dragon.level() as ServerLevel

        if (level.dragonData.killed || source.entity !is ServerPlayer) return

        val player = source.entity as ServerPlayer
        val damage = level.dragonData.attackers.getOrPut(player.uuid) { 0.0F }
        level.dragonData.attackers.replace(player.uuid, damage + damageTaken)
    }

    ServerLivingEntityEvents.AFTER_DAMAGE.register{damaged, source, baseDamageTaken, damageTaken, blocked ->
        if (blocked) return@register

        when (damaged) {
            is ServerPlayer -> playerDamageEvent(damaged, source, baseDamageTaken, damageTaken)
            is EnderDragon -> dragonDamageEvent(damaged, source, baseDamageTaken, damageTaken)
        }

    }
}
