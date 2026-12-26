package mcsoc.wildlife.client.datatrackers.outofcontrol

import net.minecraft.client.KeyMapping
import mcsoc.wildlife.wildcards.ControlSwapPhase


class ControlSwapTracker : ControlSwapHolder {
    override var phase: ControlSwapPhase = ControlSwapPhase.None
    override val ownedKeys: MutableSet<KeyMapping> = mutableSetOf(KeyMapping.get("key.forward")!!)
}