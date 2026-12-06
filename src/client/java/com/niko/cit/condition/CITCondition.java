package com.niko.cit.condition;

import net.minecraft.world.item.ItemStack;

/**
 * A single condition that must be satisfied for a CIT rule to apply.
 * All conditions on a rule are evaluated with AND semantics.
 */
@FunctionalInterface
public interface CITCondition {
	/**
	 * Tests whether the given stack satisfies this condition.
	 *
	 * @param stack the item stack being rendered
	 * @return true if the condition matches
	 */
	boolean test(ItemStack stack);
}
