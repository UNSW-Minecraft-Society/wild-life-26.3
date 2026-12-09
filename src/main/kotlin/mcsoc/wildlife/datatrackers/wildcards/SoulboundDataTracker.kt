package mcsoc.wildlife.datatrackers.wildcards

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import mcsoc.wildlife.datatrackers.LevelDataType
import mcsoc.wildlife.datatrackers.LevelTiedData
import mcsoc.wildlife.datatrackers.gamedata.GamePhase
import mcsoc.wildlife.datatrackers.gamedata.GameStateTracker
import mcsoc.wildlife.wildcards.Wildcard
import net.minecraft.core.UUIDUtil
import java.util.UUID

class SoulboundDataTracker() : LevelTiedData() {
    var soulboundPairs: Map<UUID, UUID> = mutableMapOf()

    override fun getType() = LevelDataType.SoulboundData
    companion object {
        val CODEC: MapCodec<SoulboundDataTracker> = RecordCodecBuilder.mapCodec{it.group(
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, UUIDUtil.STRING_CODEC)
                .fieldOf("soulbound_pairs")
                .forGetter(SoulboundDataTracker::soulboundPairs)
        ).apply(it, ::SoulboundDataTracker)}
    }

    private constructor(soulboundPairs: Map<UUID, UUID>) : this() {
        this.soulboundPairs = soulboundPairs
    }
}