package com.skd.piglinaccord.registry;

import com.skd.piglinaccord.PiglinAccord;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Optional;

public final class ModMemoryModuleTypes {

    public static final DeferredRegister<MemoryModuleType<?>> MEMORY_MODULE_TYPES =
            DeferredRegister.create(Registries.MEMORY_MODULE_TYPE, PiglinAccord.MOD_ID);

    public static final DeferredHolder<MemoryModuleType<?>, MemoryModuleType<Piglin>> BREEDING_TARGET =
            MEMORY_MODULE_TYPES.register("breeding_target", () -> new MemoryModuleType<>(Optional.empty()));

    public static final DeferredHolder<MemoryModuleType<?>, MemoryModuleType<Boolean>> FED_RECENTLY =
            MEMORY_MODULE_TYPES.register("fed_recently", () -> new MemoryModuleType<>(Optional.of(Codec.BOOL)));

    private ModMemoryModuleTypes() {
    }
}
