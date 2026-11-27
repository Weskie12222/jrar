package com.tractorsub;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;

public class TractorSubMod implements ModInitializer {
	public static final String MOD_ID = "tractorsub";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModSounds.initialize();
		ModEntities.initialize();
		ModItems.initialize();
	}
}
