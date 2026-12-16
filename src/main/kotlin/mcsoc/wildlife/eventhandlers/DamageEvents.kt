package mcsoc.wildlife.eventhandlers

import mcsoc.wildlife.datatrackers.gameState
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents
import net.minecraft.server.level.ServerPlayer


fun registerDamageEvents() {
    ServerLivingEntityEvents.AFTER_DAMAGE.register{damaged, source, baseDamageTaken, damageTaken, blocked ->
        if (blocked || damaged !is ServerPlayer) return@register
        
        val level = damaged.level()
        level.gameState.activeCard?.onPlayerDamaged(level, damaged)
    }
}
