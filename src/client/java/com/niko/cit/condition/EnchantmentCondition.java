package com.niko.cit.condition;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * Requires a specific enchantment at a minimum level.
 */
public final class EnchantmentCondition implements CITCondition {
	private final Identifier enchantmentId;
	private final int minLevel;

	public EnchantmentCondition(Identifier enchantmentId, int minLevel) {
		if (minLevel < 1) {
			throw new IllegalArgumentException("minLevel must be >= 1");
		}
		this.enchantmentId = enchantmentId;
		this.minLevel = minLevel;
	}

	@Override
	public boolean test(ItemStack stack) {
		ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
		if (enchantments == null || enchantments.isEmpty()) {
			return false;
		}

		ResourceKey<Enchantment> key = ResourceKey.create(Registries.ENCHANTMENT, enchantmentId);
		for (Holder<Enchantment> holder : enchantments.keySet()) {
			if (holder.is(key)) {
				int level = enchantments.getLevel(holder);
				return level >= minLevel;
			}
		}
		return false;
	}

	@Override
	public String toString() {
		return "EnchantmentCondition{id=" + enchantmentId + ", minLevel=" + minLevel + '}';
	}
}
