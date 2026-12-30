package com.reggarf.mods.reggadium.culling;

import com.reggarf.mods.reggadium.mixin.render.FrustumInvoker;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;

public class ReggadiumCuller {

    public static final byte KIND_UNKNOWN = 0;
    public static final byte KIND_CUSTOM = 1;
    public static final byte KIND_STANDARD = 2;
    public static final byte KIND_CHEST = 3;
    public static final byte KIND_ALWAYS_VISIBLE = 4;

    private static final ClassValue<Boolean> CUSTOM_RENDER_BOX = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            try {
                Class<?> declaring = type.getMethod("getRenderBoundingBox", BlockEntity.class).getDeclaringClass();
                return declaring != BlockEntityRenderer.class
                        && !declaring.getName().equals("net.neoforged.neoforge.client.extensions.IBlockEntityRendererExtension");
            } catch (ReflectiveOperationException e) {
                return Boolean.TRUE;
            }
        }
    };

    private static double camX;
    private static double camY;
    private static double camZ;
    private static boolean hasCamPos = false;
    private static Frustum cachedFrustum = null;

    private static boolean vsChecked = false;
    private static Method vsGetShipManagingBlock = null;
    private static Method vsGetShipManagingPos = null;
    private static Method vsIsBlockInShipyard = null;

    public static void beginFrame(@Nullable Camera camera, @Nullable Frustum frustum) {
        if (camera != null) {
            Vec3 pos = camera.getPosition();
            camX = pos.x;
            camY = pos.y;
            camZ = pos.z;
            hasCamPos = true;
        } else {
            hasCamPos = false;
        }
        cachedFrustum = frustum;
    }

    private static void ensureCamPos() {
        if (!hasCamPos) {
            Vec3 pos = cameraPos();
            if (pos != null) {
                camX = pos.x;
                camY = pos.y;
                camZ = pos.z;
                hasCamPos = true;
            }
        }
    }

    private static Frustum getFrustum() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.levelRenderer != null) {
            Frustum frustum = ((com.reggarf.mods.reggadium.mixin.client.LevelRendererAccessor) mc.levelRenderer).reggadium$getCullingFrustum();
            if (frustum != null) {
                return frustum;
            }
        }
        return cachedFrustum;
    }

    private static Vec3 cameraPos() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gameRenderer == null) {
            return null;
        }
        Camera camera = mc.gameRenderer.getMainCamera();
        return camera == null ? null : camera.getPosition();
    }

    public static boolean isCubeVisible(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        Frustum frustum = getFrustum();
        if (frustum == null) {
            return true;
        }
        return ((FrustumInvoker) frustum).reggadium$cubeInFrustum(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static boolean isBlockEntityVisible(BlockEntity be) {
        return isBlockEntityVisible(be, null);
    }

    @SuppressWarnings("unchecked")
    public static boolean shouldRenderOffScreen(@Nullable BlockEntityRenderer<?> renderer, BlockEntity be) {
        if (renderer == null || be == null) {
            return false;
        }
        return ((BlockEntityRenderer<BlockEntity>) renderer).shouldRenderOffScreen(be);
    }

    public static boolean isBlockEntityVisible(BlockEntity be, @Nullable BlockEntityRenderer<?> renderer) {
        if (be == null) {
            return true;
        }

        if (renderer != null && shouldRenderOffScreen(renderer, be)) {
            AABB aabb = getRenderBoundingBox(renderer, be);
            if (aabb == null || !isFiniteBox(aabb) || isUnitBlockBox(aabb, be.getBlockPos())) {
                return true;
            }
            return isAABBVisible(aabb);
        }

        if (be instanceof IReggadiumCullableBlockEntity cullable) {
            byte kind = cullable.reggadium$getBoxKind();
            if (kind == KIND_UNKNOWN) {
                BlockState state = be.getBlockState();
                Block block = state.getBlock();
                if (block == Blocks.BEACON || block == Blocks.END_GATEWAY
                        || block == Blocks.END_PORTAL || block == Blocks.STRUCTURE_BLOCK) {
                    kind = KIND_ALWAYS_VISIBLE;
                    cullable.reggadium$setBoxKind(kind);
                } else if (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST) {
                    kind = KIND_CHEST;
                    cullable.reggadium$setBoxKind(kind);
                } else if (renderer != null) {
                    kind = CUSTOM_RENDER_BOX.get(renderer.getClass()) ? KIND_CUSTOM : KIND_STANDARD;
                    cullable.reggadium$setBoxKind(kind);
                } else {
                    return isPosVisible(be.getBlockPos());
                }
            }

            if (kind == KIND_ALWAYS_VISIBLE) {
                return true;
            }

            BlockPos pos = be.getBlockPos();
            int x = pos.getX();
            int y = pos.getY();
            int z = pos.getZ();

            if (kind == KIND_CHEST) {
                return isCubeVisible(x - 1.0, y, z - 1.0, x + 2.0, y + 2.0, z + 2.0);
            }

            if (kind == KIND_STANDARD) {
                return isCubeVisible(x, y, z, x + 1.0, y + 1.0, z + 1.0);
            }

            if (kind == KIND_CUSTOM) {
                if (renderer == null) {
                    return isPosVisible(pos);
                }
                AABB aabb = getRenderBoundingBox(renderer, be);
                if (aabb == null || !isFiniteBox(aabb)) {
                    return true;
                }
                return isAABBVisible(aabb);
            }
        }

        return isPosVisible(be.getBlockPos());
    }

    @SuppressWarnings("unchecked")
    private static AABB getRenderBoundingBox(BlockEntityRenderer<?> renderer, BlockEntity be) {
        return ((BlockEntityRenderer<BlockEntity>) renderer).getRenderBoundingBox(be);
    }

    private static boolean isFiniteBox(AABB box) {
        return Double.isFinite(box.minX) && Double.isFinite(box.minY) && Double.isFinite(box.minZ)
                && Double.isFinite(box.maxX) && Double.isFinite(box.maxY) && Double.isFinite(box.maxZ);
    }

    private static boolean isUnitBlockBox(AABB box, BlockPos pos) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        return box.minX >= x && box.minY >= y && box.minZ >= z
                && box.maxX <= x + 1.0 && box.maxY <= y + 1.0 && box.maxZ <= z + 1.0;
    }

    public static boolean isPosVisible(BlockPos pos) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        return isCubeVisible(x, y, z, x + 1.0, y + 1.0, z + 1.0);
    }

    public static boolean isAABBVisible(AABB box) {
        if (box == null) {
            return true;
        }
        return isCubeVisible(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
    }

    public static boolean isPointVisible(double x, double y, double z, double radius) {
        return isCubeVisible(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius);
    }

    public static boolean isParticleVisible(Particle p, float partialTicks) {
        if (p == null) {
            return true;
        }
        AABB box = p.getBoundingBox();
        if (box == null) {
            return true;
        }
        return isAABBVisible(box);
    }

    public static boolean isBeyondDistance(double x, double y, double z, double maxDistanceSq) {
        ensureCamPos();
        if (!hasCamPos) {
            return false;
        }
        double dx = x - camX;
        double dy = y - camY;
        double dz = z - camZ;
        return (dx * dx + dy * dy + dz * dz) > maxDistanceSq;
    }

    public static boolean isBeyondDistance(BlockPos pos, double maxDistanceSq) {
        return isBeyondDistance(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, maxDistanceSq);
    }

    public static boolean isBeyondDistance(Vec3 pos, double maxDistanceSq) {
        return isBeyondDistance(pos.x, pos.y, pos.z, maxDistanceSq);
    }

    public static double distanceSq(BlockPos pos) {
        return distanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    public static double distanceSq(double x, double y, double z) {
        ensureCamPos();
        if (!hasCamPos) {
            return 0.0;
        }
        double dx = x - camX;
        double dy = y - camY;
        double dz = z - camZ;
        return dx * dx + dy * dy + dz * dz;
    }

    private static void initValkyrienSkies() {
        if (vsChecked) return;
        vsChecked = true;
        try {
            Class<?> vsClass = Class.forName("org.valkyrienskies.mod.api.ValkyrienSkies");
            for (Method m : vsClass.getMethods()) {
                if (m.getName().equals("getShipManagingBlock") && m.getParameterCount() == 2) {
                    vsGetShipManagingBlock = m;
                    break;
                }
            }
        } catch (Throwable ignored) {}

        if (vsGetShipManagingBlock == null) {
            try {
                Class<?> vsGameUtils = Class.forName("org.valkyrienskies.mod.common.VSGameUtilsKt");
                for (Method m : vsGameUtils.getMethods()) {
                    if (m.getName().equals("getShipManagingPos") && m.getParameterCount() == 2) {
                        vsGetShipManagingPos = m;
                    } else if (m.getName().equals("isBlockInShipyard") && m.getParameterCount() == 2) {
                        vsIsBlockInShipyard = m;
                    }
                }
            } catch (Throwable ignored) {}
        }
    }

    public static boolean isOnVSShip(Level level, BlockPos pos) {
        if (level == null || pos == null) return false;
        initValkyrienSkies();
        try {
            if (vsGetShipManagingBlock != null) {
                return vsGetShipManagingBlock.invoke(null, level, pos) != null;
            }
            if (vsGetShipManagingPos != null) {
                return vsGetShipManagingPos.invoke(null, level, pos) != null;
            }
            if (vsIsBlockInShipyard != null) {
                return Boolean.TRUE.equals(vsIsBlockInShipyard.invoke(null, level, pos));
            }
        } catch (Throwable ignored) {}

        // Valkyrien Skies shipyard coordinate heuristic
        int x = pos.getX();
        int z = pos.getZ();
        return Math.abs(x) >= 65536 || Math.abs(z) >= 65536;
    }

    public static boolean isVirtualOrOnShip(BlockEntity be) {
        if (be == null) {
            return true;
        }
        Level level = be.getLevel();
        if (level == null) {
            return true;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && level != mc.level) {
            return true;
        }
        String className = level.getClass().getName();
        if (className.contains("Virtual") || className.contains("Contraption")
                || className.contains("Ship") || className.contains("Ponder")) {
            return true;
        }
        try {
            Method m = be.getClass().getMethod("isVirtual");
            if (Boolean.TRUE.equals(m.invoke(be))) {
                return true;
            }
        } catch (Throwable ignored) {}

        return isOnVSShip(level, be.getBlockPos());
    }
}
