package com.skd.piglinaccord.reputation;

import com.skd.piglinaccord.PiglinAccordConfig;
import net.minecraft.world.entity.ai.gossip.GossipContainer;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.UUID;
import java.util.function.Function;

public enum PiglinReputationEvent {
    WITHER_KILLED(GossipType.MAJOR_POSITIVE, common -> common.WITHER_KILLED_GOSSIP_VALUE,
            GossipType.MINOR_POSITIVE, common -> common.WITHER_KILLED_BONUS_GOSSIP_VALUE),
    WITHER_SKELETON_KILLED(GossipType.MAJOR_POSITIVE, common -> common.WITHER_SKELETON_KILLED_GOSSIP_VALUE,
            GossipType.MINOR_POSITIVE, common -> common.WITHER_SKELETON_KILLED_BONUS_GOSSIP_VALUE),
    GOLD_GIFT(GossipType.MINOR_POSITIVE, common -> common.GOLD_GIFT_GOSSIP_VALUE),
    FOOD_GIFT(GossipType.MINOR_POSITIVE, common -> common.FOOD_GIFT_GOSSIP_VALUE),
    BARTER(GossipType.TRADING, common -> common.BARTER_GOSSIP_VALUE),
    GOLD_STOLEN(GossipType.MINOR_NEGATIVE, common -> common.GOLD_STOLEN_GOSSIP_VALUE),
    ADULT_PIGLIN_HURT(GossipType.MINOR_NEGATIVE, common -> common.ADULT_PIGLIN_HURT_GOSSIP_VALUE),
    BABY_PIGLIN_HURT(GossipType.MINOR_NEGATIVE, common -> common.BABY_PIGLIN_HURT_GOSSIP_VALUE),
    ALLY_HURT(GossipType.MINOR_NEGATIVE, common -> common.ALLY_HURT_GOSSIP_VALUE),
    ADULT_PIGLIN_KILLED(GossipType.MAJOR_NEGATIVE, common -> common.ADULT_PIGLIN_KILLED_GOSSIP_VALUE,
            GossipType.MINOR_NEGATIVE, common -> common.ADULT_PIGLIN_KILLED_BONUS_GOSSIP_VALUE),
    BABY_PIGLIN_KILLED(GossipType.MAJOR_NEGATIVE, common -> common.BABY_PIGLIN_KILLED_GOSSIP_VALUE,
            GossipType.MINOR_NEGATIVE, common -> common.BABY_PIGLIN_KILLED_BONUS_GOSSIP_VALUE),
    BRUTE_KILLED(GossipType.MAJOR_NEGATIVE, common -> common.BRUTE_KILLED_GOSSIP_VALUE,
            GossipType.MINOR_NEGATIVE, common -> common.BRUTE_KILLED_BONUS_GOSSIP_VALUE),
    ALLY_KILLED(GossipType.MAJOR_NEGATIVE, common -> common.ALLY_KILLED_GOSSIP_VALUE,
            GossipType.MINOR_NEGATIVE, common -> common.ALLY_KILLED_BONUS_GOSSIP_VALUE);

    private final GossipType type;
    private final Function<PiglinAccordConfig.Common, ModConfigSpec.IntValue> value;
    @org.jetbrains.annotations.Nullable
    private final GossipType bonusType;
    @org.jetbrains.annotations.Nullable
    private final Function<PiglinAccordConfig.Common, ModConfigSpec.IntValue> bonusValue;

    PiglinReputationEvent(GossipType type, Function<PiglinAccordConfig.Common, ModConfigSpec.IntValue> value) {
        this(type, value, null, null);
    }

    PiglinReputationEvent(GossipType type, Function<PiglinAccordConfig.Common, ModConfigSpec.IntValue> value,
                          GossipType bonusType, Function<PiglinAccordConfig.Common, ModConfigSpec.IntValue> bonusValue) {
        this.type = type;
        this.value = value;
        this.bonusType = bonusType;
        this.bonusValue = bonusValue;
    }

    public void apply(GossipContainer gossips, UUID target) {
        int value = this.value.apply(PiglinAccordConfig.COMMON).get();
        if (value != 0) {
            gossips.add(target, this.type, value);
        }
        if (this.bonusType != null) {
            int bonusValue = this.bonusValue.apply(PiglinAccordConfig.COMMON).get();
            if (bonusValue != 0) {
                gossips.add(target, this.bonusType, bonusValue);
            }
        }
    }
}
