package com.tractorsub.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Shared behaviour for both vehicles. It is a Mob with no AI, so vanilla handles
 * riding, collisions, gravity and multiplayer sync.
 */
public abstract class VehicleMob extends Mob {
	/** Degrees turned per tick while A or D is held. */
	private static final float TURN_SPEED = 4.0F;

	// Used only for animation: total distance rolled, in blocks.
	private float rolled;
	private float rolledBefore;

	protected VehicleMob(EntityType<? extends VehicleMob> type, Level level) {
		super(type, level);
	}

	protected static AttributeSupplier.Builder createVehicleAttributes(double speed) {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 30.0)
				.add(Attributes.MOVEMENT_SPEED, speed)
				.add(Attributes.STEP_HEIGHT, 1.1) // drives up full blocks
				.add(Attributes.SAFE_FALL_DISTANCE, 8.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
	}

	/** The item you get back when you pick the vehicle up. */
	protected abstract Item pickupItem();

	// ---- getting in and picking up ----

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (player.isSecondaryUseActive()) {
			// Sneak + right-click on an empty vehicle packs it back into an item.
			if (this.isVehicle()) {
				return InteractionResult.PASS;
			}

			if (this.level() instanceof ServerLevel serverLevel) {
				this.spawnAtLocation(serverLevel, new ItemStack(this.pickupItem()));
				this.discard();
			}

			return InteractionResult.SUCCESS;
		}

		if (this.isVehicle()) {
			return InteractionResult.PASS;
		}

		if (!this.level().isClientSide()) {
			player.startRiding(this);
		}

		return InteractionResult.SUCCESS;
	}

	// ---- driving ----

	@Override
	public LivingEntity getControllingPassenger() {
		return this.getFirstPassenger() instanceof Player player ? player : null;
	}

	@Override
	protected void tickRidden(Player driver, Vec3 input) {
		super.tickRidden(driver, input);

		// A / D steer. Steering flips in reverse, like a real vehicle.
		float direction = driver.zza < 0.0F ? -1.0F : 1.0F;
		float yaw = this.getYRot() - driver.xxa * TURN_SPEED * direction;
		this.setYRot(yaw);
		this.yBodyRot = yaw;
		this.yHeadRot = yaw;
	}

	@Override
	protected Vec3 getRiddenInput(Player driver, Vec3 selfInput) {
		// W = full throttle, S = slower reverse. No sideways movement.
		float forward = driver.zza;
		return new Vec3(0.0, 0.0, forward < 0.0F ? forward * 0.4F : forward);
	}

	@Override
	protected float getRiddenSpeed(Player driver) {
		return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED);
	}

	// ---- ticking and animation ----

	@Override
	public void tick() {
		super.tick();

		// The body always faces the driving direction.
		this.yBodyRot = this.getYRot();
		this.yHeadRot = this.getYRot();

		if (this.level().isClientSide()) {
			double dx = this.getX() - this.xo;
			double dz = this.getZ() - this.zo;
			float yaw = this.getYRot() * Mth.DEG_TO_RAD;
			this.rolledBefore = this.rolled;
			this.rolled += (float) (dz * Mth.cos(yaw) - dx * Mth.sin(yaw));
		}
	}

	public float getRolled(float partialTick) {
		return Mth.lerp(partialTick, this.rolledBefore, this.rolled);
	}

	// ---- it is a machine, not an animal ----

	@Override
	public boolean removeWhenFarAway(double distanceSquared) {
		return false;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.IRON_GOLEM_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.IRON_GOLEM_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		// No footsteps: the engine loop is the only driving sound.
	}
}
