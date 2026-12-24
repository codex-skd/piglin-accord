package com.skd.piglinaccord.data;

import com.skd.piglinaccord.PiglinAccordConfig;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

public final class PiglinAgeData implements INBTSerializable<CompoundTag> {

    public static final int FORCED_AGE_TIME = 40;

    private boolean wasBorn;
    private int growingAge;
    private int forcedAge;
    private int forcedAgeTimer;
    private byte foodLevel;

    public boolean wasBorn() {
        return this.wasBorn;
    }

    public void setBorn(boolean wasBorn) {
        this.wasBorn = wasBorn;
    }

    /**
     * The age value may be negative or positive or zero. If it's negative, it get's incremented on each tick, if it's
     * positive, it get's decremented each tick. With a negative value the entity is considered a child.
     */
    public int getGrowingAge() {
        return this.growingAge;
    }

    public int getForcedAge() {
        return this.forcedAge;
    }

    public int getForcedAgeTimer() {
        return this.forcedAgeTimer;
    }

    /**
     * Increases this entity's age, optionally updating the forced age. If the entity is an adult (if the entity's
     * age is greater than or equal to 0) then the entity's age will be set to the forced age.
     */
    public void ageUp(int growthSeconds, boolean updateForcedAge) {
        int growingAge = this.getGrowingAge();
        int originalAge = growingAge;
        growingAge += growthSeconds * 20;
        if (growingAge > 0) {
            growingAge = 0;
        }

        int ageAmount = growingAge - originalAge;
        this.setGrowingAge(growingAge);
        if (updateForcedAge) {
            this.forcedAge += ageAmount;
            if (this.forcedAgeTimer == 0) {
                this.forcedAgeTimer = FORCED_AGE_TIME;
            }
        }

        if (this.getGrowingAge() == 0) {
            this.setGrowingAge(this.forcedAge);
        }
    }

    /**
     * Increases this entity's age. If the entity is an adult (if the entity's age is greater than or equal to 0) then
     * the entity's age will be set to the forced age. This method does not update the forced age.
     */
    public void addGrowth(int growth) {
        this.ageUp(growth, false);
    }

    public void setGrowingAge(int age) {
        this.growingAge = age;
    }

    public void setForcedAge(int forcedAge) {
        this.forcedAge = forcedAge;
    }

    public void setForcedAgeTimer(int forcedAgeTimer) {
        this.forcedAgeTimer = forcedAgeTimer;
    }

    public int getFoodLevel() {
        return this.foodLevel;
    }

    public void setFoodLevel(int foodLevel) {
        this.foodLevel = (byte) Math.max(0, Math.min(127, foodLevel));
    }

    public void depleteFoodValue() {
        this.decreaseFoodLevel(PiglinAccordConfig.COMMON.MIN_FOOD_VALUE_FOR_BREEDING.get());
    }

    public boolean canBreed() {
        return this.getFoodLevel() >= PiglinAccordConfig.COMMON.MIN_FOOD_VALUE_FOR_BREEDING.get()
                && this.getGrowingAge() == 0;
    }

    public boolean canSelfAge() {
        return this.getFoodLevel() >= PiglinAccordConfig.COMMON.MIN_FOOD_VALUE_FOR_BREEDING.get()
                && this.getGrowingAge() < 0;
    }

    public void decreaseFoodLevel(int qty) {
        this.setFoodLevel(this.getFoodLevel() - qty);
    }

    public void increaseFoodLevel(int qty) {
        this.setFoodLevel(this.getFoodLevel() + qty);
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Age", this.getGrowingAge());
        tag.putInt("ForcedAge", this.getForcedAge());
        tag.putBoolean("WasBorn", this.wasBorn());
        tag.putByte("FoodLevel", this.foodLevel);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        this.growingAge = nbt.getInt("Age");
        this.setForcedAge(nbt.getInt("ForcedAge"));
        this.setBorn(nbt.getBoolean("WasBorn"));
        this.setFoodLevel(nbt.getByte("FoodLevel"));
    }
}
