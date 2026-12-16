package org.cyclops.integrateddynamicscompat.modcompat.createaeronautics.gametest;

import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.BoundingBox3i;
import dev.ryanhcode.sable.companion.math.BoundingBox3ic;
import dev.ryanhcode.sable.companion.math.Pose3d;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.storage.SubLevelRemovalReason;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.cyclops.integrateddynamics.RegistryEntries;
import org.cyclops.integrateddynamics.api.part.PartPos;
import org.cyclops.integrateddynamics.core.helper.PartHelpers;
import org.cyclops.integrateddynamics.core.part.PartTypes;
import org.cyclops.integrateddynamicscompat.Reference;
import org.joml.Vector3d;

import java.util.List;

/**
 * Game tests for cables on Sable sub-levels.
 * @author rubensworks
 */
// Not a @GameTestHolder, as those are always loaded, which crashes without Sable. Registered by CreateAeronauticsInitializer.
@PrefixGameTestTemplate(false)
public class GameTestsSable {

    public static final String TEMPLATE_EMPTY = "empty10";
    public static final BlockPos POS = BlockPos.ZERO.offset(4, 2, 4);

    /**
     * Place a cable with a display panel (north) and an entity reader (east) on a stone block,
     * and assemble them into a sub-level.
     */
    private static ServerSubLevel assembleCableWithParts(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(POS);
        helper.setBlock(POS.below(), Blocks.STONE);
        helper.setBlock(POS, RegistryEntries.BLOCK_CABLE.value());
        PartHelpers.addPart(level, pos, Direction.NORTH, PartTypes.DISPLAY_PANEL, new ItemStack(PartTypes.DISPLAY_PANEL.getItem()));
        PartHelpers.addPart(level, pos, Direction.EAST, PartTypes.ENTITY_READER, new ItemStack(PartTypes.ENTITY_READER.getItem()));
        List<BlockPos> blocks = List.of(pos.below(), pos);
        return SubLevelAssemblyHelper.assembleBlocks(level, pos, blocks, BoundingBox3i.from(blocks));
    }

    private static BlockPos findCable(ServerLevel level, ServerSubLevel subLevel) {
        BoundingBox3ic bb = subLevel.getPlot().getBoundingBox();
        for (BlockPos pos : BlockPos.betweenClosed(bb.minX(), bb.minY(), bb.minZ(), bb.maxX(), bb.maxY(), bb.maxZ())) {
            if (level.getBlockState(pos).is(RegistryEntries.BLOCK_CABLE.value())) {
                return pos.immutable();
            }
        }
        throw new IllegalStateException("No cable found in sub-level plot " + bb);
    }

    /**
     * Rotate the sub-level around the cable's center, break the part at the given side of the cable
     * as a player looking at that side in world space, and check that only that part was removed.
     */
    private static void testBreakPart(GameTestHelper helper, double yawRadians, Direction side) {
        ServerLevel level = helper.getLevel();
        ServerSubLevel subLevel = assembleCableWithParts(helper);
        BlockPos plotPos = findCable(level, subLevel);

        Pose3d pose = subLevel.logicalPose();
        Vec3 center = pose.transformPosition(plotPos.getCenter());
        pose.orientation().rotateY(yawRadians);
        Vec3 offset = center.subtract(pose.transformPosition(plotPos.getCenter()));
        pose.position().add(offset.x, offset.y, offset.z);

        Vector3d normal = pose.transformNormal(new Vector3d(side.getStepX(), side.getStepY(), side.getStepZ()));
        Vec3 eyePos = center.add(new Vec3(normal.x, normal.y, normal.z).scale(1.5));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
        player.setPos(eyePos.x, eyePos.y - player.getEyeHeight(), eyePos.z);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, center);
        level.getBlockState(plotPos).onDestroyedByPlayer(level, plotPos, player, true, level.getFluidState(plotPos));

        Direction otherSide = side == Direction.NORTH ? Direction.EAST : Direction.NORTH;
        boolean targetPresent = PartHelpers.getPart(PartPos.of(level, plotPos, side)) != null;
        boolean otherPresent = PartHelpers.getPart(PartPos.of(level, plotPos, otherSide)) != null;
        boolean cablePresent = level.getBlockState(plotPos).is(RegistryEntries.BLOCK_CABLE.value());
        SubLevelContainer.getContainer(level).removeSubLevel(subLevel, SubLevelRemovalReason.REMOVED);

        helper.assertFalse(targetPresent, "Targeted part at " + side + " was not removed");
        helper.assertTrue(otherPresent, "Other part at " + otherSide + " was removed");
        helper.assertTrue(cablePresent, "Cable was removed");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testSableSubLevelBreakPart(GameTestHelper helper) {
        testBreakPart(helper, 0, Direction.NORTH);
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testSableSubLevelRotatedBreakPart(GameTestHelper helper) {
        testBreakPart(helper, Math.PI / 2, Direction.NORTH);
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testSableSubLevelRotatedBreakOtherPart(GameTestHelper helper) {
        testBreakPart(helper, Math.PI / 2, Direction.EAST);
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testSableSubLevelRotatedDiagonalBreakPart(GameTestHelper helper) {
        testBreakPart(helper, Math.PI / 4, Direction.EAST);
    }

}
