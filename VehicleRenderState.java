package com.tractorsub.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class VehicleRenderState extends LivingEntityRenderState {
	/** Distance rolled in blocks; turns the wheels and propeller. */
	public float rolled;
	/** Front wheel steering angle in radians. */
	public float steering;
	public boolean swimming;
}
