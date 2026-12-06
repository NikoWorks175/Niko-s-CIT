package com.niko.cit.manager;

import com.niko.cit.NikosCIT;
import com.niko.cit.matcher.CITMatcher;
import com.niko.cit.rule.CITRule;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.List;

/**
 * Singleton that holds the current set of CIT rules and the matcher.
 * Updated by the resource reload listener.
 */
public final class CITManager {
	private static final CITManager INSTANCE = new CITManager();

	private volatile CITMatcher matcher = new CITMatcher(Collections.emptyList());

	private CITManager() {
	}

	public static CITManager getInstance() {
		return INSTANCE;
	}

	public void initialize() {
		// Nothing to do yet; rules arrive via reload.
	}

	/**
	 * Replaces the active rule set. Called from the resource reload listener.
	 */
	public void setRules(List<CITRule> rules) {
		List<CITRule> sorted = new java.util.ArrayList<>(rules);
		sorted.sort(CITRule::compare);
		this.matcher = new CITMatcher(sorted);
		NikosCIT.LOGGER.info("CIT rules updated: {} active rule(s).", sorted.size());
	}

	/**
	 * Returns the best matching rule for the stack, or null.
	 */
	public CITRule findMatch(ItemStack stack) {
		return matcher.findMatch(stack);
	}

	public Identifier resolveModel(ItemStack stack) {
		CITRule rule = findMatch(stack);
		return rule != null ? rule.getModel() : null;
	}

	public Identifier resolveTexture(ItemStack stack) {
		CITRule rule = findMatch(stack);
		return rule != null ? rule.getTexture() : null;
	}

	public void clearCache() {
		matcher.clearCache();
	}

	public int getRuleCount() {
		return matcher.ruleCount();
	}
}
