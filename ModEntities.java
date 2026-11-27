package com.tractorsub;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

import com.tractorsub.entity.SubmarineEntity;
import com.tractorsub.entity.TractorEntity;

public final class ModEntities {
	private static final ResourceKey<EntityType<?>> TRACTOR_KEY = key("tractor");
	private static final ResourceKey<EntityType<?>> SUBMARINE_KEY = key("submarine");

	public static final EntityType<TractorEntity> TRACTOR = Registry.register(
			BuiltInRegistries.ENTITY_TYPE, TRACTOR_KEY,
			EntityType.Builder.<TractorEntity>of(TractorEntity::new, MobCategory.MISC)
					.sized(1.6F, 1.4F) // hitbox width and height in blocks
					.passengerAttachments(new Vec3(0.0, 0.95, -0.35)) // driver seat
					.clientTrackingRange(10)
					.build(TRACTOR_KEY));

	public static final EntityType<SubmarineEntity> SUBMARINE = Registry.register(
			BuiltInRegistries.ENTITY_TYPE, SUBMARINE_KEY,
			EntityType.Builder.<SubmarineEntity>of(SubmarineEntity::new, MobCategory.MISC)
					.sized(1.6F, 1.2F)
					.passengerAttachments(new Vec3(0.0, 1.15, 0.0))
					.clientTrackingRange(10)
					.build(SUBMARINE_KEY));

	private static ResourceKey<EntityType<?>> key(String name) {
		return ResourceKey.create(Registries.ENTITY_TYPE, TractorSubMod.id(name));
	}

	public static void initialize() {
		FabricDefaultAttributeRegistry.register(TRACTOR, TractorEntity.createTractorAttributes());
		FabricDefaultAttributeRegistry.register(SUBMARINE, SubmarineEntity.createSubmarineAttributes());
	}
}
