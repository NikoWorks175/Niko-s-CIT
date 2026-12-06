package com.niko.cit.resolver;

import com.niko.cit.manager.CITManager;
import com.niko.cit.rule.CITRule;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * Resolves a custom texture identifier for an ItemStack when a CIT rule matches.
 * Returns null when no replacement should be applied.
 */
public final class CITTextureResolver {
	private CITTextureResolver() {
	}

	/**
	 * Returns the texture identifier from the best matching rule, or null.
	 */
	public static Identifier resolve(ItemStack stack) {
		CITRule rule = CITManager.getInstance().findMatch(stack);
		if (rule == null) {
			return null;
		}
		return rule.getTexture();
	}
}
