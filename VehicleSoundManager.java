package com.tractorsub.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import com.tractorsub.ModSounds;
import com.tractorsub.entity.SubmarineEntity;
import com.tractorsub.entity.VehicleMob;

/** Starts the engine sound for every vehicle that has a driver. */
public class VehicleSoundManager {
	private final Map<VehicleMob, VehicleSoundInstance> playing = new HashMap<>();

	static boolean isUnderwaterMode(VehicleMob vehicle) {
		return vehicle instanceof SubmarineEntity && vehicle.isInWater();
	}

	public void tick(Minecraft client) {
		if (client.level == null) {
			this.playing.clear();
			return;
		}

		this.playing.entrySet().removeIf(entry -> entry.getKey().isRemoved() || entry.getValue().isStopped());

		for (Entity entity : client.level.entitiesForRendering()) {
			if (!(entity instanceof VehicleMob vehicle) || vehicle.getControllingPassenger() == null) {
				continue;
			}

			boolean underwater = isUnderwaterMode(vehicle);
			VehicleSoundInstance current = this.playing.get(vehicle);

			// Start a sound, or swap it when the submarine enters or leaves water.
			if (current == null || current.isUnderwater() != underwater
					|| !client.getSoundManager().isActive(current)) {
				VehicleSoundInstance next = new VehicleSoundInstance(vehicle,
						underwater ? ModSounds.SUBMARINE_DIVE : ModSounds.TRACTOR_ENGINE, underwater);
				this.playing.put(vehicle, next);
				client.getSoundManager().play(next);
			}
		}
	}
}
