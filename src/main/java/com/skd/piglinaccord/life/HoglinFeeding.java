package com.skd.piglinaccord.life;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class HoglinFeeding {

    public static boolean wantsFood(Hoglin hoglin) {
        return hoglin.isBaby() || hoglin.getAge() == 0 && hoglin.canFallInLove();
    }

    public static void eat(Hoglin hoglin, ItemEntity itemEntity) {
        Entity owner = itemEntity.getOwner();
        ItemStack stack = itemEntity.getItem();
        hoglin.take(itemEntity, 1);
        ItemStack rest = stack.copy();
        rest.shrink(1);
        if (rest.isEmpty()) {
            itemEntity.discard();
        } else {
            itemEntity.setItem(rest);
        }
        hoglin.getBrain().setMemoryWithExpiry(MemoryModuleType.ATE_RECENTLY, true, 200L);
        Player player = owner instanceof Player p ? p : null;
        if (player != null) {
            hoglin.setPersistenceRequired();
        }
        if (hoglin.isBaby()) {
            hoglin.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-hoglin.getAge()), true);
        } else {
            hoglin.setInLove(player);
        }
        hoglin.makeSound(SoundEvents.HOGLIN_AMBIENT);
    }

    public static void onOffered(Hoglin hoglin, boolean accepted) {
        if (hoglin.level().isClientSide) {
            return;
        }
        if (accepted) {
            hoglin.makeSound(SoundEvents.HOGLIN_AMBIENT);
        } else if (hoglin.ambientSoundTime >= -40) {
            hoglin.ambientSoundTime = -hoglin.getAmbientSoundInterval();
            hoglin.makeSound(SoundEvents.HOGLIN_ANGRY);
        }
    }

    private HoglinFeeding() {
    }
}
