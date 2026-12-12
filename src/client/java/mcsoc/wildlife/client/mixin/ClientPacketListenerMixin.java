package mcsoc.wildlife.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.mojang.authlib.minecraft.client.MinecraftClient;

import net.minecraft.client.Options;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.phys.Vec2;

import mcsoc.wildlife.client.datatrackers.ClientData;


@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {

    private class ScrambledKeyboardInput extends KeyboardInput {
        public ScrambledKeyboardInput(Options options) {
            super(options);
        }
        
        @Override
        public Vec2 getMoveVector() {
            var vec = super.getMoveVector();
            var controlSwapPhase = ClientData.clientControlSwapData.getPhase();
            if (controlSwapPhase.getMotionScrambled()) return new Vec2(vec.y, vec.x);
            else return vec;
        }
    }
    
    @Redirect(method = "handleLogin", at = @At(value = "NEW", target = "net/minecraft/client/player/KeyboardInput"))
    public KeyboardInput interceptNewInput(Options ops) {
        return new ScrambledKeyboardInput(ops);
    }
}
