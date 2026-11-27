package com.tractorsub.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import com.tractorsub.ModItems;

/**
 * Drives like a tractor on land. In water the driver steers up and down by
 * looking up or down while holding W.
 */
public class SubmarineEntity extends VehicleMob {
	/** Top speed under water, in blocks per tick (0.4 = 8 blocks per second). */
	private static final double WATER_SPEED = 0.4;
	/** Looking within this many degrees of level keeps the current depth. */
	private static final float LEVEL_ZONE = 12.0F;
	private static final float MAX_DIVE_ANGLE = 60.0F;

	public SubmarineEntity(EntityType<? extends SubmarineEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createSubmarineAttributes() {
		return createVehicleAttributes(0.18); // slower than the tractor on land
	}

	@Override
	protected Item pickupItem() {
		return ModItems.SUBMARINE;
	}

	@Override
	public void travel(Vec3 input) {
		if (!this.isInWater()) {
			super.travel(input);
			return;
		}

		Vec3 target = Vec3.ZERO;

		if (this.getControllingPassenger() instanceof Player driver) {
			float look = driver.getXRot(); // positive = looking down

			if (Math.abs(look) < LEVEL_ZONE) {
				look = 0.0F;
			}

			float pitch = Mth.clamp(look, -MAX_DIVE_ANGLE, MAX_DIVE_ANGLE) * Mth.DEG_TO_RAD;
			float yaw = this.getYRot() * Mth.DEG_TO_RAD;
			double throttle = input.z * WATER_SPEED;

			target = new Vec3(
					-Mth.sin(yaw) * Mth.cos(pitch) * throttle,
					-Mth.sin(pitch) * throttle,
					Mth.cos(yaw) * Mth.cos(pitch) * throttle);

			// Climb over the edge when driving into a shore.
			if (this.horizontalCollision && input.z > 0.0) {
				target = new Vec3(target.x, 0.3, target.z);
			}
		} else if (this.isUnderWater()) {
			target = new Vec3(0.0, 0.05, 0.0); // an empty submarine floats up
		}

		this.setDeltaMovement(this.getDeltaMovement().lerp(target, 0.2));
		this.move(MoverType.SELF, this.getDeltaMovement());
	}

	@Override
	public boolean isPushedByFluid() {
		return false; // currents do not drag the submarine around
	}

	@Override
	public void tick() {
		super.tick();

		// The cabin keeps everyone on board breathing and able to see.
		if (!this.level().isClientSide() && this.isInWater() && this.tickCount % 10 == 0) {
			for (Entity passenger : this.getPassengers()) {
				if (passenger instanceof LivingEntity living) {
					living.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, false, false));
					living.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, false, false));
				}
			}
		}
	}
}
