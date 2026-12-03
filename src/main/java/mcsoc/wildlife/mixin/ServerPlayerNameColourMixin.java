package mcsoc.wildlife.mixin;

import mcsoc.wildlife.WildLife;
import mcsoc.wildlife.datatrackers.LevelData;
import mcsoc.wildlife.datatrackers.playerdata.LifeState;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;


@Mixin(ServerPlayer.class)
public class ServerPlayerNameColourMixin extends PlayerNameColourMixin {

    @Unique 
    private Component getColouredName() {
        ServerPlayer player = (ServerPlayer)(Object)this;
        LifeState lifestate = LevelData.getPlayerData(player.level()).getPlayerData(player).getLifestate();

        return ((MutableComponent) player.getName()).withStyle(lifestate.getColour());
    }


    @Override
    void getDisplayName(CallbackInfoReturnable<Component> cir) {
        Component name = getColouredName();
        
        WildLife.LOGGER.info("name: {}", name);
        cir.setReturnValue(name);
        // cir.setReturnValue(name);
    }

    @Inject(at = @At("HEAD"), method = "getTabListDisplayName", cancellable = true)
    void getNameTagDisplayName(CallbackInfoReturnable<@Nullable Component> cir) {
        Component name = getColouredName();
        
        WildLife.LOGGER.info("name2: {}", name);
        cir.setReturnValue(name);
    }
}
