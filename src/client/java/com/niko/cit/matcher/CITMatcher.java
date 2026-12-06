package com.niko.cit.matcher;

import com.niko.cit.config.CITConfig;
import com.niko.cit.rule.CITRule;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Selects the highest-priority matching rule for an ItemStack.
 * Uses a simple LRU-style cache keyed by a lightweight stack signature
 * to avoid repeated condition evaluation during rendering.
 */
public final class CITMatcher {
	private final List<CITRule> rules;
	private final Map<Long, CITRule> cache;

	public CITMatcher(List<CITRule> rules) {
		this.rules = List.copyOf(rules);
		// LinkedHashMap with access-order for simple LRU behaviour.
		this.cache = new LinkedHashMap<>(CITConfig.matchCacheSize, 0.75f, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Long, CITRule> eldest) {
				return size() > CITConfig.matchCacheSize;
			}
		};
	}

	/**
	 * Finds the best matching rule for the stack, or null if none match.
	 */
	public CITRule findMatch(ItemStack stack) {
		if (stack.isEmpty() || rules.isEmpty()) {
			return null;
		}

		long key = signature(stack);
		synchronized (cache) {
			CITRule cached = cache.get(key);
			if (cached != null) {
				// Re-validate in case the cached rule no longer applies
				// (e.g. after a resource reload that reused keys).
				if (cached.matches(stack)) {
					return cached;
				}
				cache.remove(key);
			}
		}

		CITRule best = null;
		for (CITRule rule : rules) {
			if (rule.matches(stack)) {
				if (best == null || CITRule.compare(rule, best) < 0) {
					best = rule;
				}
			}
		}

		if (best != null) {
			synchronized (cache) {
				cache.put(key, best);
			}
		}
		return best;
	}

	/**
	 * Builds a cheap signature used as cache key.
	 * Includes item id, damage, custom name hash and a hash of enchantments.
	 */
	private static long signature(ItemStack stack) {
		long h = stack.getItem().hashCode();
		h = 31 * h + stack.getDamageValue();
		var name = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_NAME);
		if (name != null) {
			h = 31 * h + name.getString().hashCode();
		}
		var enchants = stack.get(net.minecraft.core.component.DataComponents.ENCHANTMENTS);
		if (enchants != null) {
			h = 31 * h + enchants.hashCode();
		}
		return h;
	}

	public void clearCache() {
		synchronized (cache) {
			cache.clear();
		}
	}

	public int ruleCount() {
		return rules.size();
	}

	public List<CITRule> getRules() {
		return rules;
	}
}
