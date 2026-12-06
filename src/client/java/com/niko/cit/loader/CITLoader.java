package com.niko.cit.loader;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.niko.cit.NikosCIT;
import com.niko.cit.condition.CITCondition;
import com.niko.cit.condition.DurabilityCondition;
import com.niko.cit.condition.EnchantmentCondition;
import com.niko.cit.condition.NameCondition;
import com.niko.cit.rule.CITRule;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Loads CIT rule definitions from resource packs.
 * Looks for JSON files under assets/&lt;namespace&gt;/cit/items/.
 */
public final class CITLoader {
	private static final Gson GSON = new GsonBuilder().setLenient().create();

	private CITLoader() {
	}

	/**
	 * Scans all enabled resource packs and returns parsed rules.
	 * Invalid files produce warnings and are skipped.
	 */
	public static List<CITRule> load(ResourceManager resourceManager) {
		List<CITRule> rules = new ArrayList<>();
		int packOrder = 0;

		NikosCIT.LOGGER.info("Scanning resource packs for CIT rules under cit/items/ ...");

		Map<Identifier, Resource> resources;
		try {
			resources = resourceManager.listResources(
					"cit/items",
					id -> id.getPath().endsWith(".json")
			);
		} catch (Throwable t) {
			NikosCIT.LOGGER.error("listResources failed while scanning CIT rules", t);
			return rules;
		}

		NikosCIT.LOGGER.info("Found {} candidate CIT file(s).", resources.size());

		for (Map.Entry<Identifier, Resource> entry : resources.entrySet()) {
			Identifier location = entry.getKey();
			Resource resource = entry.getValue();
			try {
				CITRule rule = parseRule(location, resource, packOrder++);
				if (rule != null) {
					rules.add(rule);
					NikosCIT.LOGGER.info("Loaded CIT rule: {}", location);
				}
			} catch (Throwable t) {
				NikosCIT.LOGGER.warn("Failed to load CIT rule from {}: {}", location, t.toString());
			}
		}

		NikosCIT.LOGGER.info("Loaded {} CIT rule(s) from resource packs.", rules.size());
		return rules;
	}

	private static CITRule parseRule(Identifier location, Resource resource, int packOrder) {
		try (BufferedReader reader = new BufferedReader(
				new InputStreamReader(resource.open(), StandardCharsets.UTF_8))) {
			JsonObject root = GSON.fromJson(reader, JsonObject.class);
			if (root == null) {
				NikosCIT.LOGGER.warn("Empty or invalid JSON in {}", location);
				return null;
			}

			if (root.has("type")) {
				String type = root.get("type").getAsString();
				if (!"item".equals(type)) {
					NikosCIT.LOGGER.warn("Unsupported CIT type '{}' in {}", type, location);
					return null;
				}
			}

			Set<Item> items = new HashSet<>();
			if (root.has("items")) {
				JsonArray arr = root.getAsJsonArray("items");
				for (JsonElement el : arr) {
					Identifier itemId = parseId(el.getAsString());
					if (itemId == null) {
						NikosCIT.LOGGER.warn("Invalid item id '{}' in {}", el.getAsString(), location);
						continue;
					}
					Item item = resolveItem(itemId);
					if (item == null || item == Items.AIR) {
						NikosCIT.LOGGER.warn("Unknown item '{}' in {}", itemId, location);
						continue;
					}
					items.add(item);
				}
			}

			List<CITCondition> conditions = new ArrayList<>();
			if (root.has("conditions")) {
				JsonObject condObj = root.getAsJsonObject("conditions");
				parseConditions(condObj, conditions, location);
			}

			Identifier model = null;
			if (root.has("model")) {
				model = parseId(root.get("model").getAsString());
			}
			Identifier texture = null;
			if (root.has("texture")) {
				texture = parseId(root.get("texture").getAsString());
			}

			if (model == null && texture == null) {
				NikosCIT.LOGGER.warn("CIT rule {} has neither model nor texture; skipped.", location);
				return null;
			}

			int priority = root.has("priority") ? root.get("priority").getAsInt() : 0;

			return new CITRule(location, items, conditions, model, texture, priority, packOrder);
		} catch (JsonParseException e) {
			NikosCIT.LOGGER.warn("Malformed JSON in {}: {}", location, e.getMessage());
			return null;
		} catch (Throwable t) {
			NikosCIT.LOGGER.warn("Error reading {}: {}", location, t.toString());
			return null;
		}
	}

	/**
	 * Parses an identifier string in a version-tolerant way.
	 */
	private static Identifier parseId(String raw) {
		if (raw == null || raw.isEmpty()) {
			return null;
		}
		try {
			// Preferred modern API
			return Identifier.parse(raw);
		} catch (Throwable ignored) {
			try {
				return Identifier.tryParse(raw);
			} catch (Throwable ignored2) {
				try {
					int colon = raw.indexOf(':');
					if (colon > 0) {
						return Identifier.fromNamespaceAndPath(raw.substring(0, colon), raw.substring(colon + 1));
					}
					return Identifier.fromNamespaceAndPath("minecraft", raw);
				} catch (Throwable t) {
					return null;
				}
			}
		}
	}

	/**
	 * Resolves an item from the registry (Minecraft 26.3 Holder/Reference API).
	 */
	private static Item resolveItem(Identifier itemId) {
		try {
			// 26.x: Registry#get returns Optional<Reference<T>>
			return BuiltInRegistries.ITEM.get(itemId)
					.map(ref -> ref.value())
					.orElse(null);
		} catch (Throwable t) {
			NikosCIT.LOGGER.warn("Could not resolve item {} from registry: {}", itemId, t.toString());
			return null;
		}
	}

	private static void parseConditions(JsonObject condObj, List<CITCondition> out, Identifier location) {
		if (condObj.has("name")) {
			JsonObject nameObj = condObj.getAsJsonObject("name");
			boolean ignoreCase = !nameObj.has("ignore_case") || nameObj.get("ignore_case").getAsBoolean();

			if (nameObj.has("equals")) {
				out.add(NameCondition.equals(nameObj.get("equals").getAsString(), ignoreCase));
			} else if (nameObj.has("pattern")) {
				out.add(NameCondition.pattern(nameObj.get("pattern").getAsString(), ignoreCase));
			} else {
				NikosCIT.LOGGER.warn("Name condition in {} missing 'equals' or 'pattern'.", location);
			}
		}

		if (condObj.has("durability")) {
			JsonObject durObj = condObj.getAsJsonObject("durability");
			float min = durObj.has("min") ? durObj.get("min").getAsFloat() : 0f;
			float max = durObj.has("max") ? durObj.get("max").getAsFloat() : 100f;
			try {
				out.add(new DurabilityCondition(min, max));
			} catch (IllegalArgumentException e) {
				NikosCIT.LOGGER.warn("Invalid durability condition in {}: {}", location, e.getMessage());
			}
		}

		if (condObj.has("enchantments")) {
			JsonArray arr = condObj.getAsJsonArray("enchantments");
			for (JsonElement el : arr) {
				JsonObject ench = el.getAsJsonObject();
				if (!ench.has("id")) {
					NikosCIT.LOGGER.warn("Enchantment condition missing 'id' in {}", location);
					continue;
				}
				Identifier id = parseId(ench.get("id").getAsString());
				if (id == null) {
					NikosCIT.LOGGER.warn("Invalid enchantment id in {}", location);
					continue;
				}
				int minLevel = ench.has("min_level") ? ench.get("min_level").getAsInt() : 1;
				try {
					out.add(new EnchantmentCondition(id, minLevel));
				} catch (IllegalArgumentException e) {
					NikosCIT.LOGGER.warn("Invalid enchantment condition in {}: {}", location, e.getMessage());
				}
			}
		} else if (condObj.has("enchantment")) {
			JsonObject ench = condObj.getAsJsonObject("enchantment");
			if (ench.has("id")) {
				Identifier id = parseId(ench.get("id").getAsString());
				if (id != null) {
					int minLevel = ench.has("min_level") ? ench.get("min_level").getAsInt() : 1;
					try {
						out.add(new EnchantmentCondition(id, minLevel));
					} catch (IllegalArgumentException e) {
						NikosCIT.LOGGER.warn("Invalid enchantment condition in {}: {}", location, e.getMessage());
					}
				}
			}
		}

		for (String key : condObj.keySet()) {
			if (!key.equals("name") && !key.equals("durability")
					&& !key.equals("enchantment") && !key.equals("enchantments")) {
				NikosCIT.LOGGER.warn("Unsupported condition key '{}' in {}", key, location);
			}
		}
	}
}
