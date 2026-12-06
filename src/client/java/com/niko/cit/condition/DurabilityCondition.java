package com.niko.cit.condition;

import net.minecraft.world.item.ItemStack;

/**
 * Matches an item based on remaining durability percentage (0–100).
 * Only applies to damageable items; non-damageable stacks never match.
 */
public final class DurabilityCondition implements CITCondition {
	private final float minPercent; // inclusive, 0–100
	private final float maxPercent; // inclusive, 0–100

	public DurabilityCondition(float minPercent, float maxPercent) {
		if (minPercent < 0 || maxPercent > 100 || minPercent > maxPercent) {
			throw new IllegalArgumentException(
					"Invalid durability range: min=" + minPercent + ", max=" + maxPercent);
		}
		this.minPercent = minPercent;
		this.maxPercent = maxPercent;
	}

	/**
	 * Convenience factory for a minimum remaining durability percentage.
	 */
	public static DurabilityCondition min(float minPercent) {
		return new DurabilityCondition(minPercent, 100f);
	}

	/**
	 * Convenience factory for a maximum remaining durability percentage.
	 */
	public static DurabilityCondition max(float maxPercent) {
		return new DurabilityCondition(0f, maxPercent);
	}

	@Override
	public boolean test(ItemStack stack) {
		if (!stack.isDamageableItem()) {
			return false;
		}
		int maxDamage = stack.getMaxDamage();
		if (maxDamage <= 0) {
			return false;
		}
		int remaining = maxDamage - stack.getDamageValue();
		float percent = (remaining * 100f) / maxDamage;
		return percent >= minPercent && percent <= maxPercent;
	}

	@Override
	public String toString() {
		return "DurabilityCondition{min=" + minPercent + "%, max=" + maxPercent + "%}";
	}
}
