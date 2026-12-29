package mcsoc.wildlife.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList.KeyEntry;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;

import mcsoc.wildlife.client.datatrackers.ClientData;


@Mixin(KeyEntry.class)
public abstract class KeyEntryMixin {
    @ModifyArg(method = "updateChangeButtonMessage", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/Button;setMessage(Lnet/minecraft/network/chat/Component;)V"))
    Component setBindingBlockedMessage(Component msg) {
        var controlSwapData = ClientData.clientControlSwapData;
        var controlSwapPhase = controlSwapData.getPhase();
        var this_bind = (KeyEntryAccessor) this;
        
        if (this_bind.getKey().getCategory().equals(Category.MOVEMENT)) {
            if (controlSwapPhase.getMotionScrambled()) {
                // this.setBindingBlockedMessage(Component.literal("No."));
                return Component.literal("No.");
            } else if (controlSwapPhase.getKeybindShop() && !controlSwapData.keyIsOwned(this_bind.getKey())) {
                return Component.literal("500 p");
            }
        }
        return msg;
    }
}
