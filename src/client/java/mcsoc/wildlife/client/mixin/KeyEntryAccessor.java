package mcsoc.wildlife.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList.KeyEntry;


@Mixin(KeyEntry.class)
public interface KeyEntryAccessor {
    
    @Accessor @Mutable 
    KeyMapping getKey();
}
