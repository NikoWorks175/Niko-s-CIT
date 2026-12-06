package com.niko.cit.condition;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Matches against the custom name (or display name) of an item.
 * Supports exact equality and simple pattern matching.
 */
public final class NameCondition implements CITCondition {
	private final String expected;
	private final boolean ignoreCase;
	private final Pattern pattern; // null when using exact match

	private NameCondition(String expected, boolean ignoreCase, Pattern pattern) {
		this.expected = expected;
		this.ignoreCase = ignoreCase;
		this.pattern = pattern;
	}

	/**
	 * Creates an exact-match name condition.
	 */
	public static NameCondition equals(String name, boolean ignoreCase) {
		Objects.requireNonNull(name, "name");
		return new NameCondition(name, ignoreCase, null);
	}

	/**
	 * Creates a regex pattern name condition.
	 * The pattern is compiled with CASE_INSENSITIVE when ignoreCase is true.
	 */
	public static NameCondition pattern(String regex, boolean ignoreCase) {
		Objects.requireNonNull(regex, "regex");
		int flags = ignoreCase ? Pattern.CASE_INSENSITIVE : 0;
		return new NameCondition(regex, ignoreCase, Pattern.compile(regex, flags));
	}

	@Override
	public boolean test(ItemStack stack) {
		Component customName = stack.get(DataComponents.CUSTOM_NAME);
		String actual;
		if (customName != null) {
			actual = customName.getString();
		} else {
			// Fall back to the plain item name when no custom name is set.
			actual = stack.getHoverName().getString();
		}

		if (pattern != null) {
			return pattern.matcher(actual).matches();
		}

		if (ignoreCase) {
			return actual.equalsIgnoreCase(expected);
		}
		return actual.equals(expected);
	}

	@Override
	public String toString() {
		if (pattern != null) {
			return "NameCondition{pattern='" + expected + "', ignoreCase=" + ignoreCase + '}';
		}
		return "NameCondition{equals='" + expected + "', ignoreCase=" + ignoreCase + '}';
	}
}
