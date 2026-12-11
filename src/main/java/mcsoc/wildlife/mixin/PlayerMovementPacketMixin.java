package mcsoc.wildlife.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;


@Mixin(ServerboundMovePlayerPacket.class) 
public interface PlayerMovementPacketMixin {
    @Accessor
    void setX(double x);
    
    @Accessor
    void setY(double y);
}
