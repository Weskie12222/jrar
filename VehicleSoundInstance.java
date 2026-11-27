package com.tractorsub.client;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

import com.tractorsub.entity.VehicleMob;

/** A looping engine sound that follows a vehicle and rises in pitch with speed. */
public class VehicleSoundInstance extends AbstractTickableSoundInstance {
	private final VehicleMob vehicle;
	private final boolean underwater;
	private double lastX;
	private double lastY;
	private double lastZ;

	public VehicleSoundInstance(VehicleMob vehicle, SoundEvent sound, boolean underwater) {
		super(sound, SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
		this.vehicle = vehicle;
		this.underwater = underwater;
		this.looping = true;
		this.delay = 0;
		this.volume = 0.05F;
		this.pitch = 0.8F;
		this.lastX = this.x = vehicle.getX();
		this.lastY = this.y = vehicle.getY();
		this.lastZ = this.z = vehicle.getZ();
	}

	public boolean isUnderwater() {
		return this.underwater;
	}

	@Override
	public boolean canStartSilent() {
		return true;
	}

	@Override
	public void tick() {
		if (this.vehicle.isRemoved()) {
			this.stop();
			return;
		}

		this.x = this.vehicle.getX();
		this.y = this.vehicle.getY();
		this.z = this.vehicle.getZ();

		double dx = this.x - this.lastX;
		double dy = this.y - this.lastY;
		double dz = this.z - this.lastZ;
		float speed = (float) Math.min(1.0, Math.sqrt(dx * dx + dy * dy + dz * dz) / 0.35);
		this.lastX = this.x;
		this.lastY = this.y;
		this.lastZ = this.z;

		// Fade in while someone drives in the matching environment, fade out otherwise.
		boolean active = this.vehicle.getControllingPassenger() != null
				&& VehicleSoundManager.isUnderwaterMode(this.vehicle) == this.underwater;
		float targetVolume = active ? 0.55F + 0.45F * speed : 0.0F;
		this.volume = Mth.lerp(0.2F, this.volume, targetVolume);
		this.pitch = Mth.lerp(0.15F, this.pitch, 0.8F + 0.6F * speed);

		if (!active && this.volume < 0.02F) {
			this.stop();
		}
	}
}
