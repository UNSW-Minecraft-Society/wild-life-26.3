package mcsoc.wildlife.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;


@Mixin(AbstractContainerMenu.class)
public class AbstractContainerMenuMixin {
    
    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    void doClick(final int slotIndex, final int buttonNum, final ContainerInput containerInput, final Player player, CallbackInfo ci) {
        
    }
}
