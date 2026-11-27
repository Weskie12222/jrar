package com.tractorsub;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
	public static final SoundEvent TRACTOR_ENGINE = register("tractor_engine");
	public static final SoundEvent SUBMARINE_DIVE = register("submarine_dive");

	private static SoundEvent register(String name) {
		Identifier id = TractorSubMod.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	/** Calling this loads the class, which registers the sounds. */
	public static void initialize() {
	}
}
