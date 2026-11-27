package com.tractorsub;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

public final class ModItems {
	// Spawn-egg behaviour: right-click the ground (or water) to place the vehicle.
	public static final Item TRACTOR = register("tractor", ModEntities.TRACTOR);
	public static final Item SUBMARINE = register("submarine", ModEntities.SUBMARINE);

	private static Item register(String name, EntityType<?> type) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, TractorSubMod.id(name));
		Item item = new SpawnEggItem(new Item.Properties().spawnEgg(type).stacksTo(1).setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	public static void initialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(tab -> {
			tab.accept(TRACTOR);
			tab.accept(SUBMARINE);
		});
	}
}
