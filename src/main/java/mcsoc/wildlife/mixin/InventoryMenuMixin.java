package mcsoc.wildlife.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ArmorSlot;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;


@Mixin(InventoryMenu.class)
public class InventoryMenuMixin extends AbstractContainerMenuMixin {

    @Override
    void doClick(int slotIndex, int buttonNum, ContainerInput containerInput, Player player, CallbackInfo ci) {
        InventoryMenu self = (InventoryMenu) (Object) this;

        if (slotIndex < 0 || slotIndex >= self.slots.size()) {
            return;
        }

        Slot clickedSlot = self.slots.get(slotIndex);

        if (containerInput == ContainerInput.QUICK_MOVE) {
            if (!clickedSlot.hasItem()) return;
            ItemStack clickedItem = clickedSlot.getItem();

            Slot headSlot = self.slots.get(InventoryMenu.ARMOR_SLOT_START);
            if (slotIndex >= InventoryMenu.INV_SLOT_START && clickedItem.is(ItemTags.HEAD_ARMOR) &&
                player.getEquipmentSlotForItem(clickedItem) == EquipmentSlot.HEAD && !headSlot.hasItem()
            ) ci.cancel();
        } else if (containerInput == ContainerInput.PICKUP) {
            ItemStack carried = self.getCarried();
            if (slotIndex == InventoryMenu.ARMOR_SLOT_START && !carried.isEmpty() && 
                carried.is(ItemTags.HEAD_ARMOR)
            ) ci.cancel();
        }
    }
}
