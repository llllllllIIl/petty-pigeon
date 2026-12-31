package yna.pettypigeon.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import yna.pettypigeon.PettyPigeon;

/** The view from under the pigeon. It slides down the screen and fades during the last two seconds. */
public final class SplatOverlay {
    private static final ResourceLocation TEXTURE = PettyPigeon.id("textures/misc/splat.png");

    private SplatOverlay() {}

    public static void render(GuiGraphics graphics) {
        Minecraft game = Minecraft.getInstance();
        if (game.player == null || !game.options.getCameraType().isFirstPerson()) return;
        MobEffectInstance dirt = game.player.getEffect(PettyPigeon.splattered());
        if (dirt == null) return;

        int size = graphics.guiHeight();
        int left = (graphics.guiWidth() - size) / 2;
        int slide = (int) (size * 0.25F * (1 - Math.min(1, dirt.getDuration() / 200F)));
        RenderSystem.enableBlend();
        graphics.setColor(1, 1, 1, Math.min(1, dirt.getDuration() / 40F) * 0.95F);
        graphics.blit(TEXTURE, left, slide, 0, 0, size, size, size, size);
        graphics.setColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
    }
}
