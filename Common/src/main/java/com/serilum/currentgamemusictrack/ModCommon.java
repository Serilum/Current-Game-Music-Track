package com.serilum.currentgamemusictrack;

import com.serilum.currentgamemusictrack.config.ConfigHandler;
import com.serilum.currentgamemusictrack.data.VanillaTrackNames;

public class ModCommon {

	public static void init() {
		ConfigHandler.initConfig();
		load();
	}

	private static void load() {
		VanillaTrackNames.init();
	}
}