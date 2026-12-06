package com.niko.cit;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entrypoint for Niko's CIT.
 * The mod is client-side only; this class exists for loader compatibility
 * and shared constants.
 */
public class NikosCIT implements ModInitializer {
	public static final String MOD_ID = "nikoscit";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Niko's CIT {} loaded, thank you for downloading it.", MOD_ID);
		LOGGER.warn("This is a BETA version.");
	}

	/**
	 * Creates an identifier under the mod's namespace.
	 */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
