package mcsoc.wildlife.datatrackers.wildcards

import mcsoc.wildlife.datatrackers.playerdata.PlayerDataExposer
import java.util.UUID

interface SoulboundDataExposer {
    var soulboundPairs: MutableMap<UUID, UUID>

    fun resetData()
    fun pairPlayerIDs(playerIDs: List<UUID>)
    fun getSoulboundPlayerID(playerID: UUID): UUID?
}