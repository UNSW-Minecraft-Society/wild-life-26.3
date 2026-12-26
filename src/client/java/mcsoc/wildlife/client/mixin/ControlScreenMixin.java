package mcsoc.wildlife.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import mcsoc.wildlife.client.datatrackers.ClientData;
import mcsoc.wildlife.WildLife;
import mcsoc.wildlife.eventhandlers.packets.payloads.ServerboundControlSwapPurchasePayload;


@Mixin(ControlsScreen.class)
public abstract class ControlScreenMixin extends OptionsSubScreen {

    public ControlScreenMixin(Screen lastScreen, Options options, Component title) {super(lastScreen, options, title);}

    private class LockedKeybindsScreen extends KeyBindsScreen {
        public LockedKeybindsScreen(Screen lastScreen, Options options) {
            super(lastScreen, options);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            boolean res = super.mouseClicked(event, doubleClick);
            var controlSwapData = ClientData.clientControlSwapData;
            var controlSwapPhase = controlSwapData.getPhase();
            if (this.selectedKey.getCategory().equals(KeyMapping.Category.MOVEMENT)) {
                if (controlSwapPhase.getMotionScrambled()) {
                    this.selectedKey = null;
                    return false;
                } else if (controlSwapPhase.getKeybindShop() && !controlSwapData.keyIsOwned(this.selectedKey)) {
                    WildLife.LOGGER.info("key purchase attempt");
                    // send purchase packet
                    ClientPlayNetworking.send(ServerboundControlSwapPurchasePayload.INSTANCE);
                    controlSwapData.purchaseKey(this.selectedKey);
                    // this.selectedKey = null;
                    // return false;
                }
            }
            
            return res;
        }
    }

    
    @ModifyArg(method = "addOptions", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/Button;builder(Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/components/Button$Builder;"), index = 1)
    public Button.OnPress redirectKeybindScreen(final Button.OnPress onPress) {
        return (_ -> this.minecraft.gui.setScreen(new LockedKeybindsScreen(this, this.options)));
    }
}
