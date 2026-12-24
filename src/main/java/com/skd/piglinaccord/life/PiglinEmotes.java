package com.skd.piglinaccord.life;

import com.skd.piglinaccord.barter.PiglinBarter;
import com.skd.piglinaccord.data.PiglinEmoteData;
import com.skd.piglinaccord.registry.ModAttachments;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.item.ItemStack;

public final class PiglinEmotes {

    public static final byte DECLINE = 6;
    public static final byte ACCEPT = 8;
    public static final byte LOVE = 12;
    public static final byte GROW = 14;
    public static final byte ANGER = 16;

    public static void show(Piglin piglin, byte event) {
        piglin.level().broadcastEntityEvent(piglin, event);
    }

    public static void accept(Piglin piglin) {
        show(piglin, ACCEPT);
        piglin.makeSound(SoundEvents.PIGLIN_CELEBRATE);
    }

    public static void decline(Piglin piglin) {
        PiglinEmoteData data = piglin.getData(ModAttachments.PIGLIN_EMOTE);
        if (data.isShaking(piglin.tickCount)) {
            return;
        }
        data.startShaking(piglin.tickCount);
        show(piglin, DECLINE);
        piglin.makeSound(SoundEvents.PIGLIN_ANGRY);
    }

    public static boolean isShakingHead(Piglin piglin) {
        PiglinEmoteData data = piglin.getExistingDataOrNull(ModAttachments.PIGLIN_EMOTE);
        return data != null && data.isShaking(piglin.tickCount);
    }

    public static void onInteract(Piglin piglin, ItemStack offered, boolean accepted) {
        if (piglin.level().isClientSide()) {
            return;
        }
        if (accepted) {
            accept(piglin);
        } else if ((PiglinBarter.isCurrency(offered) || PiglinFood.isFood(piglin, offered))
                && !piglin.isAggressive() && piglin.getOffhandItem().isEmpty()) {
            decline(piglin);
        }
    }

    public static boolean handleEvent(Piglin piglin, byte event) {
        ParticleOptions particle = switch (event) {
            case DECLINE -> ParticleTypes.SMOKE;
            case ACCEPT -> ParticleTypes.HAPPY_VILLAGER;
            case LOVE -> ParticleTypes.HEART;
            case GROW -> ParticleTypes.COMPOSTER;
            case ANGER -> ParticleTypes.ANGRY_VILLAGER;
            default -> null;
        };
        if (particle == null) {
            return false;
        }
        if (event == DECLINE) {
            piglin.getData(ModAttachments.PIGLIN_EMOTE).startShaking(piglin.tickCount);
        }
        for (int i = 0; i < 5; i++) {
            double gx = piglin.getRandom().nextGaussian() * 0.02;
            double gy = piglin.getRandom().nextGaussian() * 0.02;
            double gz = piglin.getRandom().nextGaussian() * 0.02;
            piglin.level().addParticle(particle, piglin.getRandomX(1.0), piglin.getRandomY() + 1.0,
                    piglin.getRandomZ(1.0), gx, gy, gz);
        }
        return true;
    }

    private PiglinEmotes() {
    }
}
