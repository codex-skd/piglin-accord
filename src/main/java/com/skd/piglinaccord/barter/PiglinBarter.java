package com.skd.piglinaccord.barter;

import com.skd.piglinaccord.greed.PiglinGreed;
import com.skd.piglinaccord.PiglinAccordConfig;
import com.skd.piglinaccord.registry.ModLootTables;
import com.skd.piglinaccord.registry.ModTags;
import com.skd.piglinaccord.reputation.PiglinReputation;
import com.skd.piglinaccord.reputation.PiglinReputationEvent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;
import java.util.function.Supplier;

public final class PiglinBarter {

    public static boolean isBarterItem(ItemStack stack) {
        return stack.is(ModTags.Items.PIGLINS_BARTER)
                || stack.is(ModTags.Items.PIGLINS_BARTER_CHEAP)
                || stack.is(ModTags.Items.PIGLINS_BARTER_EXPENSIVE);
    }

    public static boolean isCurrency(ItemStack stack) {
        return stack.isPiglinCurrency() || isBarterItem(stack);
    }

    public static boolean isLoved(ItemStack stack) {
        return stack.is(ItemTags.PIGLIN_LOVED) || isBarterItem(stack);
    }

    public static List<ItemStack> getLoot(Piglin piglin, ItemStack payment, Supplier<List<ItemStack>> normalLoot) {
        Entity interactor = PiglinReputation.getPreviousInteractor(piglin);
        boolean allowed = interactor instanceof LivingEntity
                ? PiglinReputation.canBarterWith(piglin, interactor)
                : interactor == null && !PiglinAccordConfig.COMMON.REQUIRE_LIVING_FOR_BARTER.get();
        List<ItemStack> loot;
        if (!allowed) {
            loot = List.of();
        } else if (payment.is(ModTags.Items.PIGLINS_BARTER_CHEAP)) {
            loot = roll(piglin, ModLootTables.PIGLIN_BARTERING_CHEAP);
        } else if (payment.is(ModTags.Items.PIGLINS_BARTER_EXPENSIVE)) {
            loot = roll(piglin, ModLootTables.PIGLIN_BARTERING_EXPENSIVE);
        } else {
            loot = normalLoot.get();
        }
        PiglinReputation.addForPreviousInteractor(piglin, PiglinReputationEvent.BARTER);
        PiglinGreed.storePayment(piglin, payment);
        return loot;
    }

    public static void onStopHolding(Piglin piglin, ItemStack stack, boolean finishedAdmiring) {
        if (!finishedAdmiring) {
            PiglinReputation.setPreviousInteractor(piglin, null);
            return;
        }
        if (piglin.isAdult() && isLoved(stack) && !isCurrency(stack)) {
            PiglinReputation.addForPreviousInteractor(piglin, PiglinReputationEvent.GOLD_GIFT);
        }
    }

    private static List<ItemStack> roll(Piglin piglin, ResourceKey<LootTable> lootTable) {
        LootTable table = piglin.level().getServer().reloadableRegistries().getLootTable(lootTable);
        return table.getRandomItems(
                new LootParams.Builder((ServerLevel) piglin.level())
                        .withParameter(LootContextParams.THIS_ENTITY, piglin)
                        .create(LootContextParamSets.PIGLIN_BARTER)
        );
    }

    private PiglinBarter() {
    }
}
