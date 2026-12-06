package com.niko.cit.reload;

import com.niko.cit.NikosCIT;
import com.niko.cit.loader.CITLoader;
import com.niko.cit.manager.CITManager;
import com.niko.cit.rule.CITRule;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import java.util.List;

/**
 * Reloads all CIT definitions whenever resource packs change.
 */
public final class CITResourceReloadListener implements SimpleSynchronousResourceReloadListener {
	private static final Identifier ID = NikosCIT.id("cit_reload");

	@Override
	public Identifier getFabricId() {
		return ID;
	}

	@Override
	public void onResourceManagerReload(ResourceManager resourceManager) {
		NikosCIT.LOGGER.info("Reloading Niko's CIT definitions...");
		try {
			List<CITRule> rules = CITLoader.load(resourceManager);
			CITManager.getInstance().setRules(rules);
			CITManager.getInstance().clearCache();
			NikosCIT.LOGGER.info("Niko's CIT reload finished successfully ({} rule(s)).", rules.size());
		} catch (Throwable t) {
			// Catch Throwable so Errors (NoSuchMethodError, etc.) are also logged
			// instead of silently freezing the render thread.
			NikosCIT.LOGGER.error("Failed to reload CIT rules", t);
		}
	}
}
