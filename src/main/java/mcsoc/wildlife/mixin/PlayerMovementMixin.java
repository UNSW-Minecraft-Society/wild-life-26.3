package mcsoc.wildlife.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.server.network.ServerGamePacketListenerImpl;


@Mixin(ServerGamePacketListenerImpl.class)
public class PlayerMovementMixin {
    
    @ModifyVariable(method = "handleMovePlayer", argsOnly = true, at = @At("HEAD"))
    ServerboundMovePlayerPacket scrambleMotion(ServerboundMovePlayerPacket input) {
        ((PlayerMovementPacketMixin)(Object)input).setX(0.05);
        
        return input;
    }
}
