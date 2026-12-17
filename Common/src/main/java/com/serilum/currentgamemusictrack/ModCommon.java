package com.serilum.currentgamemusictrack;

import com.natamus.collective.globalcallbacks.CollectiveGuiCallback;
import com.natamus.collective.services.Services;
import com.serilum.currentgamemusictrack.config.ConfigHandler;
import com.serilum.currentgamemusictrack.data.VanillaTrackNames;
import com.serilum.currentgamemusictrack.events.GUIEvent;

public class ModCommon {

	public static void init() {
		ConfigHandler.initConfig();
		load();
	}

	private static void load() {
		VanillaTrackNames.init();

		if (Services.MODLOADER.isClientSide()) {
			CollectiveGuiCallback.ON_GUI_RENDER.register(((guiGraphics, deltaTracker) -> {
				GUIEvent.renderOverlay(guiGraphics, deltaTracker);
			}));
		}
	}
}