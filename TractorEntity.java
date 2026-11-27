package com.tractorsub.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import com.tractorsub.ModItems;

/** A land vehicle. In deep water it sinks and the driver is thrown off. */
public class TractorEntity extends VehicleMob {
	public TractorEntity(EntityType<? extends TractorEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createTractorAttributes() {
		return createVehicleAttributes(0.24); // top speed on land
	}

	@Override
	protected Item pickupItem() {
		return ModItems.TRACTOR;
	}
}
