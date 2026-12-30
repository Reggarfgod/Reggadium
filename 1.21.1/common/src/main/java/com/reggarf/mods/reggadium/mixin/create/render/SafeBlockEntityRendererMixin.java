package com.reggarf.mods.reggadium.mixin.create.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reggarf.mods.reggadium.Config;
import com.reggarf.mods.reggadium.culling.ReggadiumCuller;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SafeBlockEntityRenderer.class, remap = false)
public abstract class SafeBlockEntityRendererMixin {

    @SuppressWarnings("unchecked")
    @Inject(method = "render(Lnet/minecraft/world/level/block/entity/BlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At("HEAD"), cancellable = true, require = 0)
    public void onRender(BlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay, CallbackInfo ci) {
        if (!Config.optimizationsEnabled) {
            return;
        }

        // Never cull block entities that are part of a contraption, aeronautics ship, or virtual world
        if (ReggadiumCuller.isVirtualOrOnShip(be)) {
            return;
        }

        BlockEntityRenderer<BlockEntity> renderer = (BlockEntityRenderer<BlockEntity>) (Object) this;
        boolean offScreen = ReggadiumCuller.shouldRenderOffScreen(renderer, be);

        BlockPos pos = be.getBlockPos();
        double distSq = ReggadiumCuller.distanceSq(pos);

        if (Config.kineticCullingEnabled && be instanceof KineticBlockEntity) {
            if (!offScreen && distSq > 2304.0) {
                ci.cancel();
                return;
            }

            if (!ReggadiumCuller.isBlockEntityVisible(be, renderer)) {
                ci.cancel();
                return;
            }
        }

        if (!offScreen && Config.skipStationaryKineticsEnabled && be instanceof KineticBlockEntity kbe) {
            if (kbe.getSpeed() == 0 && distSq > 256.0) {
                ci.cancel();
            }
        }
    }
}
