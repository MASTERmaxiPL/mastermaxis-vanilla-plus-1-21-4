package net.mastermaxi.mastermaxisvanillaplus.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvent;
import net.minecraft.world.World;

public interface BeltStorageItem {
    void dropStoredItems(World world, PlayerEntity player, ItemStack stack);

    SoundEvent getEquipSound();
}
