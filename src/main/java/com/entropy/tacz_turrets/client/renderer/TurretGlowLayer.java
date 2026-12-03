package com.entropy.tacz_turrets.client.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
//? if forge {
import software.bernie.geckolib.core.animatable.GeoAnimatable;
//?} else {
/*import software.bernie.geckolib.animatable.GeoAnimatable;
*///?}
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class TurretGlowLayer<T extends GeoAnimatable> extends GeoRenderLayer<T> {
    private static final Map<ResourceLocation, Optional<ResourceLocation>> TEXTURES = new HashMap<>();

    public TurretGlowLayer(GeoRenderer<T> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, T animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        if (animatable instanceof Entity entity && entity.isInvisible()) return;
        Optional<ResourceLocation> texture = TEXTURES.computeIfAbsent(getTextureResource(animatable), TurretGlowLayer::bake);
        if (texture.isEmpty()) return;
        RenderType glowType = RenderType.entityTranslucentEmissive(texture.get());
        //? if forge {
        getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, glowType, bufferSource.getBuffer(glowType), partialTick, LightTexture.FULL_SKY, packedOverlay, 1, 1, 1, 1);
        //?} else {
        /*getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, glowType, bufferSource.getBuffer(glowType), partialTick, LightTexture.FULL_SKY, packedOverlay, 0xFFFFFFFF);
        *///?}
    }

    private static Optional<ResourceLocation> bake(ResourceLocation base) {
        try (NativeImage image = TurretPaintLayer.read(base); NativeImage mask = TurretPaintLayer.read(base.withPath(path -> path.replace(".png", "_glowmask.png")))) {
            NativeImage glow = new NativeImage(image.getWidth(), image.getHeight(), true);
            for (int y = 0; y < glow.getHeight(); y++) {
                for (int x = 0; x < glow.getWidth(); x++) {
                    if (TurretPaintLayer.painted(mask, x, y)) glow.setPixelRGBA(x, y, image.getPixelRGBA(x, y));
                }
            }
            ResourceLocation id = base.withPrefix("glow/");
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(glow));
            return Optional.of(id);
        } catch (IOException e) {
            return Optional.empty();
        }
    }
}
