package mcsoc.wildlife.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;


@Mixin(Entity.class)
public class EntityNameTagMixin {
    
    @Inject(at = @At("HEAD"), method = "getDisplayName", cancellable = true)
    void getNameTagDisplayName(CallbackInfoReturnable<Component> cir) {}
}
