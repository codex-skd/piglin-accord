package com.skd.piglinaccord.registry;

import com.skd.piglinaccord.PiglinAccord;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

public final class ModLootTables {

    public static final ResourceKey<LootTable> PIGLIN_BARTERING_CHEAP =
            ResourceKey.create(Registries.LOOT_TABLE, PiglinAccord.id("gameplay/piglin_bartering_cheap"));

    public static final ResourceKey<LootTable> PIGLIN_BARTERING_EXPENSIVE =
            ResourceKey.create(Registries.LOOT_TABLE, PiglinAccord.id("gameplay/piglin_bartering_expensive"));

    private ModLootTables() {
    }
}
