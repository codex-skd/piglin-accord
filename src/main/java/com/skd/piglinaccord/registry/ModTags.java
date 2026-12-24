package com.skd.piglinaccord.registry;

import com.skd.piglinaccord.PiglinAccord;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

public final class ModTags {

    public static final class Items {
        public static final TagKey<Item> HOGLIN_FOOD_ITEMS = tag("hoglin_food_items");
        public static final TagKey<Item> PIGLINS_BARTER = tag("piglins_barter");
        public static final TagKey<Item> PIGLINS_BARTER_CHEAP = tag("piglins_barter_cheap");
        public static final TagKey<Item> PIGLINS_BARTER_EXPENSIVE = tag("piglins_barter_expensive");

        private static TagKey<Item> tag(String name) {
            return TagKey.create(Registries.ITEM, PiglinAccord.id(name));
        }
    }

    public static final class EntityTypes {
        public static final TagKey<EntityType<?>> PIGLINS_AVOID = tag("piglins_avoid");
        public static final TagKey<EntityType<?>> PIGLINS_HATE = tag("piglins_hate");
        public static final TagKey<EntityType<?>> PIGLINS_HUNT = tag("piglins_hunt");
        public static final TagKey<EntityType<?>> ZOGLINS_IGNORE = tag("zoglins_ignore");

        private static TagKey<EntityType<?>> tag(String name) {
            return TagKey.create(Registries.ENTITY_TYPE, PiglinAccord.id(name));
        }
    }

    private ModTags() {
    }
}
