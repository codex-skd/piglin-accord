package com.skd.piglinaccord.reputation;

import com.skd.piglinaccord.PiglinAccordConfig;
import com.skd.piglinaccord.data.PiglinReputationData;
import com.skd.piglinaccord.registry.ModAttachments;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.monster.piglin.Piglin;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

public final class PiglinReputation {

    public static boolean hasReputation(Entity entity) {
        return entity instanceof Piglin;
    }

    public static int get(Entity host, Entity target) {
        if (!(host instanceof Piglin piglin)) {
            return 0;
        }
        PiglinReputationData data = piglin.getExistingDataOrNull(ModAttachments.PIGLIN_REPUTATION);
        if (data == null) {
            return 0;
        }
        return data.getGossipManager().getReputation(target.getUUID(), type -> true);
    }

    public static void add(Piglin piglin, PiglinReputationEvent event, Entity target) {
        if (piglin.level().isClientSide()) {
            return;
        }
        event.apply(piglin.getData(ModAttachments.PIGLIN_REPUTATION).getGossipManager(), target.getUUID());
    }

    public static boolean isAlly(Entity host, Entity target) {
        return host instanceof Piglin && get(host, target) >= PiglinAccordConfig.COMMON.ALLY_GOSSIP_REQUIREMENT.get();
    }

    public static boolean isAllyOrTeammate(LivingEntity host, LivingEntity target) {
        return isAlly(host, target) || host.isAlliedTo(target);
    }

    public static boolean canBarterWith(Piglin piglin, Entity target) {
        return get(piglin, target) > PiglinAccordConfig.COMMON.UNFRIENDLY_GOSSIP_REQUIREMENT.get();
    }

    public static boolean toleratesAttire(LivingEntity host, LivingEntity target, boolean wearingGold) {
        if (host.isAlliedTo(target)) {
            return true;
        }
        if (!(host instanceof Piglin)) {
            return wearingGold;
        }
        int reputation = get(host, target);
        return reputation >= PiglinAccordConfig.COMMON.FRIENDLY_GOSSIP_REQUIREMENT.get()
                || wearingGold && reputation > PiglinAccordConfig.COMMON.ENEMY_GOSSIP_REQUIREMENT.get();
    }

    public static void setPreviousInteractor(Piglin piglin, @Nullable Entity interactor) {
        if (interactor == null) {
            PiglinReputationData data = piglin.getExistingDataOrNull(ModAttachments.PIGLIN_REPUTATION);
            if (data != null) {
                data.setPreviousInteractor(null);
            }
            return;
        }
        piglin.getData(ModAttachments.PIGLIN_REPUTATION).setPreviousInteractor(interactor.getUUID());
    }

    @Nullable
    public static Entity getPreviousInteractor(Piglin piglin) {
        if (piglin.level().isClientSide()) {
            return null;
        }
        PiglinReputationData data = piglin.getExistingDataOrNull(ModAttachments.PIGLIN_REPUTATION);
        if (data == null) {
            return null;
        }
        UUID interactor = data.getPreviousInteractor();
        if (interactor == null) {
            return null;
        }
        return ((ServerLevel) piglin.level()).getEntity(interactor);
    }

    public static void addForPreviousInteractor(Piglin piglin, PiglinReputationEvent event) {
        Entity interactor = getPreviousInteractor(piglin);
        if (interactor != null) {
            add(piglin, event, interactor);
            setPreviousInteractor(piglin, null);
        }
    }

    public static void exchangeGossip(Piglin host, Piglin ally, long gameTime) {
        PiglinReputationData hostData = host.getData(ModAttachments.PIGLIN_REPUTATION);
        PiglinReputationData allyData = ally.getData(ModAttachments.PIGLIN_REPUTATION);
        if (!gossipReady(hostData, gameTime) || !gossipReady(allyData, gameTime)) {
            return;
        }
        inheritGossip(host, ally);
        hostData.setLastGossipTime(gameTime);
        allyData.setLastGossipTime(gameTime);
    }

    public static void inheritGossip(Piglin host, Piglin source) {
        PiglinReputationData hostData = host.getData(ModAttachments.PIGLIN_REPUTATION);
        PiglinReputationData sourceData = source.getData(ModAttachments.PIGLIN_REPUTATION);
        hostData.getGossipManager().transferFrom(sourceData.getGossipManager(), host.getRandom(), 10);
    }

    private static boolean gossipReady(PiglinReputationData data, long gameTime) {
        long last = data.getLastGossipTime();
        return gameTime < last || gameTime >= last + 1200L;
    }

    public static void tickDecay(Piglin piglin) {
        PiglinReputationData data = piglin.getExistingDataOrNull(ModAttachments.PIGLIN_REPUTATION);
        if (data == null) {
            return;
        }
        long gameTime = piglin.level().getGameTime();
        if (data.getLastGossipDecay() == 0L) {
            data.setLastGossipDecay(gameTime);
        } else if (gameTime >= data.getLastGossipDecay() + 24000L) {
            data.getGossipManager().decay();
            data.setLastGossipDecay(gameTime);
        }
    }

    public static void notifyWitnesses(LivingEntity victim, Entity culprit, PiglinReputationEvent event, Predicate<Piglin> filter) {
        if (!(victim.level() instanceof ServerLevel level)) {
            return;
        }
        if (victim.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)) {
            NearestVisibleLivingEntities visible = victim.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                    .orElse(NearestVisibleLivingEntities.empty());
            for (LivingEntity entity : visible.findAll(e -> e instanceof Piglin)) {
                if (entity instanceof Piglin witness) {
                    addIfValid(witness, victim, culprit, event, filter);
                }
            }
        } else {
            List<Piglin> entities = level.getEntitiesOfClass(Piglin.class, victim.getBoundingBox().inflate(16.0D));
            for (Piglin witness : entities) {
                addIfValid(witness, victim, culprit, event, filter);
            }
        }
    }

    private static void addIfValid(Piglin witness, LivingEntity victim, Entity culprit,
                                   PiglinReputationEvent event, Predicate<Piglin> filter) {
        if (witness == victim || !witness.isAlive() || !filter.test(witness)) {
            return;
        }
        add(witness, event, culprit);
    }

    private PiglinReputation() {
    }
}
