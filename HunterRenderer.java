package dev.oleg.mod.client;

import dev.oleg.mod.OlegMod;
import dev.oleg.mod.entity.HunterEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class HunterRenderer extends MobRenderer<HunterEntity, HunterModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(OlegMod.MOD_ID, "textures/entity/hunter.png");

    public HunterRenderer(EntityRendererProvider.Context context) {
        super(context, new HunterModel(context.bakeLayer(HunterModel.LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(HunterEntity entity) {
        return TEXTURE;
    }
}
