package com.niko.cit;

import com.niko.cit.manager.CITManager;
import com.niko.cit.reload.CITResourceReloadListener;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.server.packs.PackType;

/**
 * Client entrypoint. Registers resource reload listener, model-loading
 * hooks and initializes the CIT manager.
 */
public class NikosCITClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		NikosCIT.LOGGER.info("Initializing Niko's CIT client systems...");

		// Register reload listener so CIT rules are (re)loaded with resource packs.
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES)
				.registerReloadListener(new CITResourceReloadListener());

		// Register a ModelLoadingPlugin so that future model-wrapping logic
		// can be attached cleanly. The beta uses it mainly as a stable
		// extension point; actual per-stack overrides still require a
		// render-time mixin (see ItemModelMixin).
		ModelLoadingPlugin.register(pluginContext -> {
			// Reserved for static model modifications or extra model keys.
			// Dynamic CIT decisions happen at render time via CITManager.
		});

		// Manager is populated during resource reload.
		CITManager.getInstance().initialize();

		NikosCIT.LOGGER.info("Niko's CIT client ready.");
	}
}

