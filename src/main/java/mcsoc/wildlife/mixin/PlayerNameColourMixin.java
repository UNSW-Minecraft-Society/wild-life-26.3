package mcsoc.wildlife.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.Team;

import mcsoc.wildlife.datatrackers.LevelData;


@Mixin(Player.class)
public class PlayerNameColourMixin {
    @ModifyArg(method = "getDisplayName", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/scores/PlayerTeam;formatNameForTeam(Lnet/minecraft/world/scores/Team;Lnet/minecraft/network/chat/Component;)Lnet/minecraft/network/chat/MutableComponent;"))
    Team modifyDisplayTeam(Team real) {
        var this_player = (Player)(Object) this;
        if (!(this_player instanceof ServerPlayer player)) return real;

        var lifestate = LevelData.getPlayerData(player.level()).getPlayerData(player).getLifestate();
        Team lifeTeam = LevelData.getTeamData(player.level()).getOrInitTeam(lifestate);

        return lifeTeam;
    }
}
