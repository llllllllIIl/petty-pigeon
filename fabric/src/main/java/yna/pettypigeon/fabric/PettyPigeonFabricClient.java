package yna.pettypigeon.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import yna.pettypigeon.PettyPigeon;
import yna.pettypigeon.client.PigeonRenderer;
import yna.pettypigeon.client.SplatOverlay;

public class PettyPigeonFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(PettyPigeon.PIGEON, PigeonRenderer::new);
        EntityRendererRegistry.register(PettyPigeon.DROPPING, ThrownItemRenderer::new);
        HudRenderCallback.EVENT.register((graphics, time) -> SplatOverlay.render(graphics));
    }
}
