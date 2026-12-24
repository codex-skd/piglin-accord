package com.skd.piglinaccord.life;

import com.skd.piglinaccord.data.PiglinAgeData;
import com.skd.piglinaccord.registry.ModAttachments;
import com.skd.piglinaccord.reputation.PiglinReputation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.neoforged.neoforge.event.EventHooks;

public final class PiglinGrowth {

    public static final int BIRTH_AGE = -24000;
    public static final int BREEDING_COOLDOWN = 6000;

    public static void tick(Piglin piglin) {
        PiglinAgeData data = piglin.isBaby() ? piglin.getData(ModAttachments.PIGLIN_AGE) : piglin.getExistingDataOrNull(ModAttachments.PIGLIN_AGE);
        if (data == null) {
            return;
        }
        if (piglin.isBaby() && !data.wasBorn()) {
            data.setBorn(true);
            data.setGrowingAge(BIRTH_AGE);
        }
        if (data.canSelfAge()) {
            data.depleteFoodValue();
            data.ageUp((int) (-data.getGrowingAge() / 20 * 0.1F), true);
        }
        if (data.getForcedAgeTimer() > 0) {
            if (data.getForcedAgeTimer() % 4 == 0) {
                PiglinEmotes.show(piglin, PiglinEmotes.GROW);
            }
            data.setForcedAgeTimer(data.getForcedAgeTimer() - 1);
        }
        int age = data.getGrowingAge();
        if (age < 0) {
            data.setGrowingAge(age + 1);
        } else if (age > 0) {
            data.setGrowingAge(age - 1);
        }
        if (piglin.isBaby() && data.getGrowingAge() >= 0) {
            piglin.setBaby(false);
            data.setBorn(false);
        }
    }

    public static boolean canBreed(Piglin piglin) {
        PiglinAgeData data = piglin.getExistingDataOrNull(ModAttachments.PIGLIN_AGE);
        return piglin.isAdult() && data != null && data.canBreed();
    }

    public static void breed(ServerLevel level, Piglin parent, Piglin partner) {
        Piglin child = EntityType.PIGLIN.create(level);
        if (child == null) {
            return;
        }
        child.setBaby(true);
        child.moveTo(parent.getX(), parent.getY(), parent.getZ(), 0.0F, 0.0F);
        EventHooks.finalizeMobSpawn(child, level, level.getCurrentDifficultyAt(child.blockPosition()), MobSpawnType.BREEDING, null);
        PiglinReputation.inheritGossip(child, parent);
        PiglinReputation.inheritGossip(child, partner);
        if (parent.isPersistenceRequired() || partner.isPersistenceRequired()) {
            child.setPersistenceRequired();
        }
        level.addFreshEntityWithPassengers(child);
        if (!child.isAddedToLevel()) {
            return;
        }
        parent.getData(ModAttachments.PIGLIN_AGE).depleteFoodValue();
        partner.getData(ModAttachments.PIGLIN_AGE).depleteFoodValue();
        parent.getData(ModAttachments.PIGLIN_AGE).setGrowingAge(BREEDING_COOLDOWN);
        partner.getData(ModAttachments.PIGLIN_AGE).setGrowingAge(BREEDING_COOLDOWN);
        PiglinEmotes.show(child, PiglinEmotes.LOVE);
    }

    private PiglinGrowth() {
    }
}
