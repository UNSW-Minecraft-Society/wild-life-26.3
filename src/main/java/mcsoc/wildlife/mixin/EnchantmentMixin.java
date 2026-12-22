package mcsoc.wildlife.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.item.enchantment.Enchantment;


@Mixin(Enchantment.class)
public class EnchantmentMixin {
    
    @Inject(method = "getMaxLevel", at = @At("HEAD"), cancellable = true)
    void cutEnchantmentMaxLevel(CallbackInfoReturnable<Integer> cir) {
        // if desired, the specific enchant can be checked
        // var self = (Enchantment)(Object) this;

        cir.setReturnValue(1);
    }
}
