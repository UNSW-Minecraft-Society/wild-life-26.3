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
import java.util.HashMap
import java.util.Map
import java.util.UUID
import java.util.function.Function

val MUTABLE_MAP_CODEC: Codec<MutableMap<UUID, Float>> = Codec.unboundedMap(UUIDUtil.CODEC, Codec.FLOAT).xmap({it.toMutableMap()}, {it})

class DragonDataTracker() : LevelTiedData(), DragonDataHolder {
    override fun getType() = LevelDataType.DragonData
    companion object {
        val CODEC: MapCodec<DragonDataTracker> = RecordCodecBuilder.mapCodec{it.group(
            MUTABLE_MAP_CODEC.fieldOf("dragon_attackers").forGetter(DragonDataTracker::attackers),
            Codec.BOOL.fieldOf("dragon_killed").forGetter(DragonDataTracker::killed),
        ).apply(it, ::DragonDataTracker)}
    }
    private constructor(attackers: MutableMap<UUID, Float>, killed: Boolean) : this() {
        this.attackers = attackers
        this.killed = killed
    }

    override var attackers: MutableMap<UUID, Float> = mutableMapOf()
    override var killed: Boolean = false
}