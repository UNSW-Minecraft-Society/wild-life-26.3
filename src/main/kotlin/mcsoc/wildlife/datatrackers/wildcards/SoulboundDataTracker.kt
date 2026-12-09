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

class SoulboundDataTracker() : LevelTiedData(), SoulboundDataExposer {
    override var soulboundPairs: MutableMap<UUID, UUID> = mutableMapOf()

    override fun getType() = LevelDataType.SoulboundData
    companion object {
        val CODEC: MapCodec<SoulboundDataTracker> = RecordCodecBuilder.mapCodec{it.group(
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, UUIDUtil.STRING_CODEC)
                .fieldOf("soulbound_pairs")
                .forGetter(SoulboundDataTracker::soulboundPairs)
        ).apply(it, ::SoulboundDataTracker)}
    }

    private constructor(soulboundPairs: MutableMap<UUID, UUID>) : this() {
        this.soulboundPairs = soulboundPairs
    }

    override fun resetData() {
        soulboundPairs = mutableMapOf()
    }

    override fun pairPlayerIDs(playerIDs: List<UUID>) {
        val shuffledPlayers = playerIDs.shuffled()
        for (pair in shuffledPlayers.zipWithNext()) {
            soulboundPairs[pair.first] = pair.second
            soulboundPairs[pair.second] = pair.first
        }


        val N = shuffledPlayers.size
        if (N % 2 == 1) {
            val tripleFirst = shuffledPlayers[N - 3]
            val tripleSecond = shuffledPlayers[N - 2]
            val tripleThird = shuffledPlayers[N - 1]

            soulboundPairs[tripleFirst] = tripleSecond
            soulboundPairs[tripleSecond] = tripleThird
            soulboundPairs[tripleThird] = tripleFirst
            // (Thoust Worms aren't the only Battle Throuple in town Nowe...)
        }
    }

    override fun getSoulboundPlayerID(playerID: UUID): UUID? {
        return soulboundPairs[playerID]
    }
}