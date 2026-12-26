package mcsoc.wildlife.wildcards

import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.StringRepresentable


enum class ControlSwapPhase(val motionScrambled: Boolean, val keybindShop: Boolean, val id: String) : StringRepresentable {
    None(false, false, "none") {
        override fun next() = ControlSwapPhase.Scramble
    },
    Scramble(true, false, "scramble") {
        override fun next() = ControlSwapPhase.Shop
    },
    Shop(false, true, "shop") {
        override fun next() = ControlSwapPhase.Evil
    },
    Evil(true, true, "evil") {
        override fun next() = ControlSwapPhase.None
    };
    
    companion object {
        val CODEC = StringRepresentable.fromEnum(ControlSwapPhase::values)
        val STREAM_CODEC = ByteBufCodecs.fromCodecTrusted(CODEC)
    }
    
    abstract fun next(): ControlSwapPhase
    override fun getSerializedName(): String = id
}


fun initControlSwap(level: ServerLevel) {
    // save keybinds
}
fun startControlSwap(level: ServerLevel) {
    // start swapping motion
    // schedule transition @ 1 hr
}
fun endControlSwap(level: ServerLevel) {
    // restore keybinds
}
fun terminateControlSwap(level: ServerLevel) {
    // none
}