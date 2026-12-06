package com.niko.cit.rule;

import com.niko.cit.condition.CITCondition;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * A single CIT replacement rule loaded from a JSON definition.
 * All conditions must match for the rule to apply.
 */
public final class CITRule {
	private final Identifier source;
	private final Set<Item> items;
	private final List<CITCondition> conditions;
	private final Identifier model;
	private final Identifier texture;
	private final int priority;
	private final int packOrder; // lower = earlier pack, used as tie-breaker

	public CITRule(
			Identifier source,
			Set<Item> items,
			List<CITCondition> conditions,
			Identifier model,
			Identifier texture,
			int priority,
			int packOrder
	) {
		this.source = Objects.requireNonNull(source);
		this.items = items == null ? Set.of() : Set.copyOf(items);
		this.conditions = conditions == null ? List.of() : List.copyOf(conditions);
		this.model = model;
		this.texture = texture;
		this.priority = priority;
		this.packOrder = packOrder;
	}

	public Identifier getSource() {
		return source;
	}

	public Set<Item> getItems() {
		return items;
	}

	public List<CITCondition> getConditions() {
		return conditions;
	}

	public Identifier getModel() {
		return model;
	}

	public Identifier getTexture() {
		return texture;
	}

	public int getPriority() {
		return priority;
	}

	public int getPackOrder() {
		return packOrder;
	}

	/**
	 * Returns true if this rule applies to the given stack.
	 * Checks item type first, then all conditions.
	 */
	public boolean matches(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		if (!items.isEmpty() && !items.contains(stack.getItem())) {
			return false;
		}
		for (CITCondition condition : conditions) {
			if (!condition.test(stack)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Comparator for deterministic priority:
	 * higher priority first, then lower packOrder (earlier packs win on tie).
	 */
	public static int compare(CITRule a, CITRule b) {
		int p = Integer.compare(b.priority, a.priority);
		if (p != 0) {
			return p;
		}
		return Integer.compare(a.packOrder, b.packOrder);
	}

	@Override
	public String toString() {
		return "CITRule{source=" + source + ", priority=" + priority + ", model=" + model + ", texture=" + texture + '}';
	}
}
