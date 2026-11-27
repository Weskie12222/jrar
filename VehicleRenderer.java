package com.tractorsub.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import com.tractorsub.TractorSubMod;
import com.tractorsub.entity.VehicleMob;

public class VehicleRenderer extends MobRenderer<VehicleMob, VehicleRenderState, EntityModel<VehicleRenderState>> {
	private final Identifier texture;

	public VehicleRenderer(EntityRendererProvider.Context context, EntityModel<VehicleRenderState> model, String name) {
		super(context, model, 0.9F); // shadow radius
		this.texture = TractorSubMod.id("textures/entity/" + name + ".png");
	}

	@Override
	public VehicleRenderState createRenderState() {
		return new VehicleRenderState();
	}

	@Override
	public void extractRenderState(VehicleMob entity, VehicleRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.rolled = entity.getRolled(partialTick);
		float turn = Mth.wrapDegrees(entity.getYRot() - entity.yRotO);
		state.steering = Mth.clamp(turn * 6.0F, -28.0F, 28.0F) * Mth.DEG_TO_RAD;
		state.swimming = entity.isInWater();
	}

	@Override
	public Identifier getTextureLocation(VehicleRenderState state) {
		return this.texture;
	}
}
