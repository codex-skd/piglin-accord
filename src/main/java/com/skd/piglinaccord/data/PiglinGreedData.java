package com.skd.piglinaccord.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.SimpleContainer;
import net.neoforged.neoforge.common.util.INBTSerializable;

public final class PiglinGreedData implements INBTSerializable<CompoundTag> {

    private final SimpleContainer greedInventory = new SimpleContainer(8);

    public SimpleContainer getGreedInventory() {
        return this.greedInventory;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.put("GreedInventory", this.greedInventory.createTag(provider));
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        this.greedInventory.fromTag(nbt.getList("GreedInventory", Tag.TAG_COMPOUND), provider);
    }
}
