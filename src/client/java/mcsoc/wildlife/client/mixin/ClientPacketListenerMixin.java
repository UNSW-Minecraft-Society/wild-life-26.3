package mcsoc.wildlife.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.mojang.authlib.minecraft.client.MinecraftClient;

import net.minecraft.client.Options;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.KeyboardInput;

import net.minecraft.world.phys.Vec2;
import net.minecraft.world.entity.player.Input;

import mcsoc.wildlife.client.datatrackers.ClientData;


@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {

    private class ScrambledKeyboardInput extends KeyboardInput {
        public ScrambledKeyboardInput(Options options) {
            super(options);
        }

        // thanks Mojang!
        @Unique
        private static float calculateImpulse(final boolean positive, final boolean negative) {
            if (positive == negative) {
                return 0.0F;
            } else {
                return positive ? 1.0F : -1.0F;
            }
        }

        @Override
        public void tick() {
            super.tick();
            var controlSwapPhase = ClientData.clientControlSwapData.getPhase();
            if (!(controlSwapPhase.getMotionScrambled())) return;

            // forward backward left right jump sneak sprint
            this.keyPresses = new Input(this.keyPresses.left(), this.keyPresses.backward(), this.keyPresses.right(), this.keyPresses.forward(), this.keyPresses.shift(), this.keyPresses.sprint(), this.keyPresses.jump());
            
            float forwardImpulse = calculateImpulse(this.keyPresses.forward(), this.keyPresses.backward());
            float leftImpulse = calculateImpulse(this.keyPresses.left(), this.keyPresses.right());
            this.moveVector = new Vec2(leftImpulse, forwardImpulse).normalized();
        }
    }
    
    @Redirect(method = "handleLogin", at = @At(value = "NEW", target = "net/minecraft/client/player/KeyboardInput"))
    public KeyboardInput interceptNewInput(Options ops) {
        return new ScrambledKeyboardInput(ops);
    }
}
