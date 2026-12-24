package com.skd.piglinaccord.data;

import com.mojang.serialization.Dynamic;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.ai.gossip.GossipContainer;
import net.neoforged.neoforge.common.util.INBTSerializable;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public final class PiglinReputationData implements INBTSerializable<CompoundTag> {

    private final GossipContainer gossipManager = new GossipContainer();
    private long lastGossipTime;
    private long lastGossipDecay;
    @Nullable
    private UUID previousInteractor;

    public GossipContainer getGossipManager() {
        return this.gossipManager;
    }

    public long getLastGossipTime() {
        return this.lastGossipTime;
    }

    public void setLastGossipTime(long lastGossipTime) {
        this.lastGossipTime = lastGossipTime;
    }

    public long getLastGossipDecay() {
        return this.lastGossipDecay;
    }

    public void setLastGossipDecay(long lastGossipDecay) {
        this.lastGossipDecay = lastGossipDecay;
    }

    @Nullable
    public UUID getPreviousInteractor() {
        return this.previousInteractor;
    }

    public void setPreviousInteractor(@Nullable UUID previousInteractor) {
        this.previousInteractor = previousInteractor;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.put("Gossips", this.gossipManager.store(NbtOps.INSTANCE));
        tag.putLong("LastGossipTime", this.lastGossipTime);
        tag.putLong("LastGossipDecay", this.lastGossipDecay);
        if (this.previousInteractor != null) {
            tag.putUUID("PreviousInteractor", this.previousInteractor);
        }
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        this.gossipManager.update(new Dynamic<>(NbtOps.INSTANCE, nbt.getList("Gossips", Tag.TAG_COMPOUND)));
        this.lastGossipTime = nbt.getLong("LastGossipTime");
        this.lastGossipDecay = nbt.getLong("LastGossipDecay");
        if (nbt.hasUUID("PreviousInteractor")) {
            this.setPreviousInteractor(nbt.getUUID("PreviousInteractor"));
        }
    }
}
