package com.tractorsub.client;

import net.minecraft.client.renderer.entity.EntityRenderers;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

import com.tractorsub.ModEntities;

public class TractorSubClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(TractorModel.LAYER, TractorModel::createLayer);
		ModelLayerRegistry.registerModelLayer(SubmarineModel.LAYER, SubmarineModel::createLayer);

		EntityRenderers.register(ModEntities.TRACTOR, context ->
				new VehicleRenderer(context, new TractorModel(context.bakeLayer(TractorModel.LAYER)), "tractor"));
		EntityRenderers.register(ModEntities.SUBMARINE, context ->
				new VehicleRenderer(context, new SubmarineModel(context.bakeLayer(SubmarineModel.LAYER)), "submarine"));

		ClientTickEvents.END_CLIENT_TICK.register(new VehicleSoundManager()::tick);
	}
}
