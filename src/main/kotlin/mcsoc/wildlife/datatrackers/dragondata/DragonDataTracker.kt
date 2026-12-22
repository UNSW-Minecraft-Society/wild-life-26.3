package mcsoc.wildlife.datatrackers.dragondata

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import mcsoc.wildlife.datatrackers.LevelDataType
import mcsoc.wildlife.datatrackers.LevelTiedData
import mcsoc.wildlife.datatrackers.gamedata.GamePhase
import mcsoc.wildlife.datatrackers.gamedata.GameStateTracker
import mcsoc.wildlife.datatrackers.gamedata.codec
import mcsoc.wildlife.wildcards.Wildcard
import net.minecraft.core.UUIDUtil
import java.util.UUID


class DragonDataTracker() : LevelTiedData(), DragonDataHolder {
    override fun getType(): LevelDataType<*> = LevelDataType.PlayerData
    companion object {
        val CODEC: MapCodec<DragonDataTracker> = RecordCodecBuilder.mapCodec{it.group(
            MutableMap.CODEC.fieldOf("dragon_attackers").forGetter(DragonDataTracker::attackers),
            Codec.BOOL.fieldOf("dragon_killed").forGetter(DragonDataTracker::killed),
        ).apply(it, ::DragonDataTracker)}
    }
    private constructor(attackers: Map<UUID, Float>, killed: Boolean) : this() {
        this.attackers = attackers
        this.killed = killed

    override val attackers: MutableMap<UUID, Float> = mutableMapOf()
    override val killed: Boolean = false
}