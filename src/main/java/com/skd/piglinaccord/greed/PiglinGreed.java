package com.skd.piglinaccord.greed;

import com.skd.piglinaccord.PiglinAccordConfig;
import com.skd.piglinaccord.data.PiglinGreedData;
import com.skd.piglinaccord.registry.ModAttachments;
import com.skd.piglinaccord.reputation.PiglinReputation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.common.Tags;

import java.util.List;
import java.util.Optional;

public final class PiglinGreed {

    private static final List<EquipmentSlot> SLOTS = List.of(
            EquipmentSlot.MAINHAND, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD);

    private PiglinGreed() {
    }

    public static void storePayment(Piglin piglin, ItemStack payment) {
        int count = payment.getCount();
        if (payment.is(Tags.Items.INGOTS_GOLD)) {
            inventory(piglin).addItem(new ItemStack(Items.GOLD_INGOT, count));
        } else if (payment.is(Tags.Items.STORAGE_BLOCKS_GOLD)) {
            inventory(piglin).addItem(new ItemStack(Items.GOLD_INGOT, count * 9));
        } else if (payment.is(Tags.Items.NUGGETS_GOLD)) {
            inventory(piglin).addItem(new ItemStack(Items.GOLD_NUGGET, count));
            compactNuggets(piglin);
        }
    }

    private static void compactNuggets(Piglin piglin) {
        SimpleContainer inventory = inventory(piglin);
        while (inventory.countItem(Items.GOLD_NUGGET) >= 9) {
            inventory.removeItemType(Items.GOLD_NUGGET, 9);
            inventory.addItem(new ItemStack(Items.GOLD_INGOT));
        }
    }

    private static SimpleContainer inventory(Piglin piglin) {
        return piglin.getData(ModAttachments.PIGLIN_GREED).getGreedInventory();
    }

    private static int ingots(Piglin piglin) {
        PiglinGreedData data = piglin.getExistingDataOrNull(ModAttachments.PIGLIN_GREED);
        return data == null ? 0 : data.getGreedInventory().countItem(Items.GOLD_INGOT);
    }

    private static boolean needs(Piglin piglin, EquipmentSlot slot) {
        ItemStack worn = piglin.getItemBySlot(slot);
        if (worn.isEmpty()) {
            return true;
        }
        if (worn.getItem() instanceof CrossbowItem) {
            return false;
        }
        if (EnchantmentHelper.has(worn, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
            return false;
        }
        if (PiglinAccordConfig.COMMON.PIGLINS_PREFER_CRAFTED_EQUIPMENT.get()) {
            return !isGoldGear(worn);
        }
        return !isGear(worn);
    }

    private static boolean isGear(ItemStack stack) {
        return stack.getItem() instanceof ArmorItem || stack.getItem() instanceof TieredItem;
    }

    private static boolean isGoldGear(ItemStack stack) {
        // Vanilla never swaps loved gear for weaker gold gear, so crafting a replacement would waste the gold.
        if (stack.is(ItemTags.PIGLIN_LOVED) && isGear(stack)) {
            return true;
        }
        if (stack.getItem() instanceof ArmorItem armorItem) {
            return armorItem.getMaterial().value() == ArmorMaterials.GOLD.value();
        }
        return stack.getItem() instanceof TieredItem tieredItem && tieredItem.getTier() == Tiers.GOLD;
    }

    private static Optional<EquipmentSlot> craftableSlot(Piglin crafter, Piglin wearer) {
        for (EquipmentSlot slot : SLOTS) {
            if (needs(wearer, slot) && cost(slot) <= ingots(crafter)) {
                return Optional.of(slot);
            }
        }
        return Optional.empty();
    }

    private static int cost(EquipmentSlot slot) {
        return switch (slot) {
            case MAINHAND -> 2;
            case FEET -> 4;
            case LEGS -> 7;
            case CHEST -> 8;
            case HEAD -> 5;
            default -> Integer.MAX_VALUE;
        };
    }

    private static Item craftedItem(EquipmentSlot slot) {
        return switch (slot) {
            case MAINHAND -> Items.GOLDEN_SWORD;
            case FEET -> Items.GOLDEN_BOOTS;
            case LEGS -> Items.GOLDEN_LEGGINGS;
            case CHEST -> Items.GOLDEN_CHESTPLATE;
            case HEAD -> Items.GOLDEN_HELMET;
            default -> throw new IllegalArgumentException("Slot not craftable: " + slot);
        };
    }

    public static boolean isFullyEquipped(Piglin piglin) {
        for (EquipmentSlot slot : SLOTS) {
            if (needs(piglin, slot)) {
                return false;
            }
        }
        return true;
    }

    private static boolean canReceive(Piglin piglin) {
        return piglin.isAlive()
                && piglin.getOffhandItem().isEmpty()
                && !piglin.getBrain().hasMemoryValue(MemoryModuleType.ADMIRING_ITEM)
                && !piglin.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET);
    }

    public static boolean canCraftFor(Piglin crafter, Piglin wearer) {
        return crafter.isAdult() && canReceive(wearer) && craftableSlot(crafter, wearer).isPresent();
    }

    public static boolean craftFor(Piglin crafter, Piglin wearer) {
        if (!canCraftFor(crafter, wearer)) {
            return false;
        }
        EquipmentSlot slot = craftableSlot(crafter, wearer).orElseThrow();
        inventory(crafter).removeItemType(Items.GOLD_INGOT, cost(slot));
        PiglinReputation.setPreviousInteractor(wearer, null);
        wearer.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(craftedItem(slot)));
        wearer.setGuaranteedDrop(EquipmentSlot.OFFHAND);
        wearer.getBrain().setMemoryWithExpiry(MemoryModuleType.ADMIRING_ITEM, true, 119L);
        wearer.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        wearer.getNavigation().stop();
        return true;
    }
}
