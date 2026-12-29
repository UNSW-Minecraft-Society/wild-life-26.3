package mcsoc.wildlife.client.datatrackers.outofcontrol

import net.minecraft.client.KeyMapping
import mcsoc.wildlife.wildcards.ControlSwapPhase


interface ControlSwapExposer {
    val phase: ControlSwapPhase
    val ownedKeys: Set<KeyMapping>
    
    fun progressPhase()
    
    fun purchaseKey(key: KeyMapping): Boolean
    fun keyIsOwned(key: KeyMapping): Boolean
    fun clearPurchases()
}

internal interface ControlSwapHolder : ControlSwapExposer {
    override var phase: ControlSwapPhase
    override val ownedKeys: MutableSet<KeyMapping>

    override fun progressPhase() {
        this.phase = this.phase.next()
    }
    
    override fun purchaseKey(key: KeyMapping): Boolean {
        return ownedKeys.add(key)
    }
    
    override fun keyIsOwned(key: KeyMapping): Boolean {
        return ownedKeys.contains(key)
    }

    override fun clearPurchases() {
        ownedKeys.clear()
    }
}