package mcsoc.wildlife.mixin;

import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.world.entity.Entity;


@Mixin(Entity.class)
public class EntityNameTagMixin {
    
    // @Inject(at = @At("HEAD"), method = "getDisplayName", cancellable = true)
    // void getNameTagDisplayName(CallbackInfoReturnable<Component> cir) {}
}
