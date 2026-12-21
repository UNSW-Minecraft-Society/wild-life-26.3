package mcsoc.wildlife.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;


@Mixin(Potions.class)
public class PotionsMixin {

    // TODO populate this with evile effectes
    @Unique
    private static List<Holder<MobEffect>> evilEffects;

    @Unique
    private static boolean isEffectEvil(Holder<MobEffect> effect) {
        if (evilEffects == null) evilEffects = List.of(
            MobEffects.STRENGTH, MobEffects.INSTANT_DAMAGE
        );
        return evilEffects.contains(effect);
    }

    public static class FobEffectInstance extends MobEffectInstance {
        public FobEffectInstance(MobEffectInstance copy) {
            super(copy);
        }

        @Override
        public int getAmplifier() {
            // 0 corresponds to level I
            return 0;
        }
    }

    private static MobEffectInstance fobEffect(MobEffectInstance effect) {
        return new MobEffectInstance(effect.getEffect(), effect.getDuration(), 1, effect.isAmbient(), effect.isVisible(), effect.showIcon());
    }

    private static MobEffectInstance conditionalReduceLevel(MobEffectInstance effect) {
        return isEffectEvil(effect.getEffect()) ? fobEffect(effect) : effect;
    }

    
    @ModifyVariable(method = "register", at = @At("HEAD"), argsOnly = true)
    private static Potion restrictLevel(Potion potion) {
        return new Potion(
            potion.name(), 
            (MobEffectInstance[]) potion.getEffects().stream()
                .map(PotionsMixin::conditionalReduceLevel)
                .toArray(MobEffectInstance[]::new)
        );
        
    }
}
