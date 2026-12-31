package yna.pettypigeon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;
import yna.pettypigeon.PettyPigeon;
import yna.pettypigeon.Pigeon;

public class PigeonRenderer extends GeoEntityRenderer<Pigeon> {
    private static final ResourceLocation CALM = PettyPigeon.id("textures/entity/pigeon.png");
    private static final ResourceLocation GRUMPY = PettyPigeon.id("textures/entity/pigeon_grumpy.png");

    public PigeonRenderer(EntityRendererProvider.Context context) {
        super(context, new Model());
        shadowRadius = 0.25F;
        addRenderLayer(new LootInBeak(this));
    }

    private static class Model extends DefaultedEntityGeoModel<Pigeon> {
        Model() {
            super(PettyPigeon.id("pigeon"), true);
        }

        @Override
        public ResourceLocation getTextureResource(Pigeon pigeon) {
            return pigeon.isGrumpy() ? GRUMPY : CALM;
        }
    }

    /** Shows what the thief is carrying. The "loot" bone is an empty point in front of the beak. */
    private static class LootInBeak extends BlockAndItemGeoLayer<Pigeon> {
        LootInBeak(PigeonRenderer renderer) {
            super(renderer);
        }

        @Override
        protected ItemStack getStackForBone(GeoBone bone, Pigeon pigeon) {
            return bone.getName().equals("loot") && pigeon.isCarryingLoot() ? pigeon.getMainHandItem() : null;
        }

        @Override
        protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, Pigeon pigeon) {
            return ItemDisplayContext.GROUND;
        }

        @Override
        protected void renderStackForBone(PoseStack pose, GeoBone bone, ItemStack stack, Pigeon pigeon, MultiBufferSource buffers,
                                          float partialTick, int light, int overlay) {
            pose.scale(0.9F, 0.9F, 0.9F);
            super.renderStackForBone(pose, bone, stack, pigeon, buffers, partialTick, light, overlay);
        }
    }
}
