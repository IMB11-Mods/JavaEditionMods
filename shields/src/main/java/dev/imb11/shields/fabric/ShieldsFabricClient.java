//? fabric {
package dev.imb11.shields.fabric;

import dev.imb11.shields.Shields;
import dev.imb11.shields.client.ExtraShieldSpecialRenderer;
import net.fabricmc.api.ClientModInitializer;
//? if >=26.4 {
/*import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
*///?} else {
import net.minecraft.client.renderer.special.SpecialModelRenderers;
//?}

public class ShieldsFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		//? if >=26.4 {
		/*Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Shields.of("shields"), ExtraShieldSpecialRenderer.Unbaked.MAP_CODEC);
		*///?} else {
		SpecialModelRenderers.ID_MAPPER.put(Shields.of("shields"), ExtraShieldSpecialRenderer.Unbaked.MAP_CODEC);
		//?}
	}
}
//?}
