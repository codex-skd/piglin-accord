package com.skd.piglinaccord.event;

import com.skd.piglinaccord.PiglinAccord;
import com.skd.piglinaccord.mixin.PiglinAiInvoker;
import com.skd.piglinaccord.registry.ModTags;
import com.skd.piglinaccord.reputation.PiglinReputation;
import com.skd.piglinaccord.reputation.PiglinReputationEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.List;
import java.util.function.Predicate;

@EventBusSubscriber(modid = PiglinAccord.MOD_ID)
public final class ReputationEvents {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        Entity culprit = event.getSource().getEntity();
        LivingEntity victim = event.getEntity();
        if (culprit == null || culprit == victim || victim.level().isClientSide()) {
            return;
        }
        PiglinReputationEvent reputationEvent;
        Predicate<Piglin> filter = witness -> true;
        if (victim instanceof AbstractPiglin abstractPiglin) {
            if (abstractPiglin.isBaby()) {
                reputationEvent = PiglinReputationEvent.BABY_PIGLIN_KILLED;
            } else if (abstractPiglin instanceof PiglinBrute) {
                reputationEvent = PiglinReputationEvent.BRUTE_KILLED;
            } else {
                reputationEvent = PiglinReputationEvent.ADULT_PIGLIN_KILLED;
            }
        } else if (victim.getType().is(ModTags.EntityTypes.PIGLINS_HATE)) {
            reputationEvent = victim.getType().is(Tags.EntityTypes.BOSSES)
                    ? PiglinReputationEvent.WITHER_KILLED
                    : PiglinReputationEvent.WITHER_SKELETON_KILLED;
        } else {
            reputationEvent = PiglinReputationEvent.ALLY_KILLED;
            filter = witness -> PiglinReputation.isAllyOrTeammate(witness, victim);
        }
        PiglinReputation.notifyWitnesses(victim, culprit, reputationEvent, filter);
    }

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent.Post event) {
        Entity source = event.getSource().getEntity();
        if (!(source instanceof LivingEntity culprit)) {
            return;
        }
        LivingEntity victim = event.getEntity();
        if (culprit == victim || victim.level().isClientSide()) {
            return;
        }
        if (victim instanceof Piglin piglin) {
            PiglinReputation.add(piglin, piglin.isBaby() ? PiglinReputationEvent.BABY_PIGLIN_HURT : PiglinReputationEvent.ADULT_PIGLIN_HURT, culprit);
            return;
        }
        if (victim instanceof AbstractPiglin || culprit instanceof AbstractPiglin) {
            return;
        }
        List<AbstractPiglin> piglins = victim.level().getEntitiesOfClass(
                AbstractPiglin.class, victim.getBoundingBox().inflate(16.0D));
        for (AbstractPiglin witness : piglins) {
            if (!witness.isAlive() || !PiglinReputation.isAllyOrTeammate(witness, victim) || witness.isAlliedTo(culprit)) {
                continue;
            }
            PiglinAiInvoker.piglinAccord$setAngerTargetIfCloserThanCurrent(witness, culprit);
            if (witness instanceof Piglin piglin) {
                PiglinReputation.add(piglin, PiglinReputationEvent.ALLY_HURT, culprit);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        Entity target = event.getTarget();
        if (event.getLevel().isClientSide()
                || event.getHand() != InteractionHand.MAIN_HAND
                || !event.getItemStack().isEmpty()
                || !player.isSecondaryUseActive()) {
            return;
        }
        int reputation;
        if (target instanceof Villager villager) {
            reputation = villager.getPlayerReputation(player);
        } else if (PiglinReputation.hasReputation(target)) {
            reputation = PiglinReputation.get(target, player);
        } else {
            return;
        }
        player.sendSystemMessage(Component.translatable("piglin_accord.reputation_display", target.getName(), reputation));
    }

    private ReputationEvents() {
    }
}
