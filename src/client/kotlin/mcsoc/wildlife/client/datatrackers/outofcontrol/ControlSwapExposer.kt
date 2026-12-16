package mcsoc.wildlife.client.datatrackers.outofcontrol


enum class ControlSwapPhase(val motionScrambled: Boolean, val keybindShop: Boolean) {
    None(false, false) {
        override fun next() = ControlSwapPhase.Scramble
    },
    Scramble(true, false) {
        override fun next() = ControlSwapPhase.Shop
    },
    Shop(false, true) {
        override fun next() = ControlSwapPhase.Evil
    },
    Evil(true, true) {
        override fun next() = ControlSwapPhase.None
    };
    
    abstract fun next(): ControlSwapPhase
}


interface ControlSwapExposer {
    val phase: ControlSwapPhase
    
    fun progress()
}

internal interface ControlSwapHolder : ControlSwapExposer {
    override var phase: ControlSwapPhase

    override fun progress() {
        this.phase = this.phase.next()
    }
}