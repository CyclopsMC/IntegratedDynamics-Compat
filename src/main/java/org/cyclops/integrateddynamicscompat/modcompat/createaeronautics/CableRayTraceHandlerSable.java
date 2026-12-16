package org.cyclops.integrateddynamicscompat.modcompat.createaeronautics;

import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.cyclops.integrateddynamics.api.block.cable.ICableRayTraceHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Handles ray tracing for Sable sub-levels (e.g. from Create Aeronautics) by transforming rays from the main level
 * into the sub-level's coordinate space, taking into account its position, rotation and scale.
 * @author rubensworks
 */
public class CableRayTraceHandlerSable implements ICableRayTraceHandler {
    @Override
    public boolean canHandle(BlockPos pos, @Nullable Entity entity) {
        return entity != null && SableCompanion.INSTANCE.isInPlotGrid(entity.level(), pos);
    }

    @Nullable
    @Override
    public Vec3 transformToBlockSpace(BlockPos pos, Entity entity, Vec3 position) {
        SubLevelAccess subLevel = SableCompanion.INSTANCE.getContaining(entity.level(), pos);
        return subLevel == null ? null : subLevel.logicalPose().transformPositionInverse(position);
    }
}
