package mcsoc.wildlife.eventhandlers

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents
import net.fabricmc.fabric.api.event.player.UseEntityCallback

import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.GameType
import net.minecraft.world.level.Level
import net.minecraft.world.phys.EntityHitResult


fun registerEntityInteractEvents() {
    UseEntityCallback.EVENT.register(::blockVillagerTrading)
}


fun blockVillagerTrading(
    player: Player, level: Level, hand: InteractionHand, 
    entity: Entity, hitResult: EntityHitResult
): InteractionResult {
    return if (player.gameMode() == GameType.SPECTATOR) InteractionResult.PASS
    else if (entity.`is`(EntityTypes.VILLAGER)) InteractionResult.FAIL
    else InteractionResult.PASS
}