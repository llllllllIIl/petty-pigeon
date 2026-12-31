package yna.pettypigeon.neoforge;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import yna.pettypigeon.PettyPigeon;
import yna.pettypigeon.client.PigeonRenderer;
import yna.pettypigeon.client.SplatOverlay;

@Mod(value = PettyPigeon.MOD_ID, dist = Dist.CLIENT)
public class PettyPigeonNeoForgeClient {
    public PettyPigeonNeoForgeClient(IEventBus bus) {
        bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            event.registerEntityRenderer(PettyPigeon.PIGEON, PigeonRenderer::new);
            event.registerEntityRenderer(PettyPigeon.DROPPING, ThrownItemRenderer::new);
        });
        bus.addListener((RegisterGuiLayersEvent event) ->
                event.registerBelowAll(PettyPigeon.id("splat"), (graphics, time) -> SplatOverlay.render(graphics)));
    }
}
