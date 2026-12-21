package dev.createmechanicaldrive.content.tracks.mounts;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
public final class TrackMountCollision {
    public static final BooleanProperty COLLISION =
            BooleanProperty.create("collision");

    private TrackMountCollision() {
    }

    public static boolean hasCollision(BlockState state) {
        return !state.hasProperty(COLLISION) || state.getValue(COLLISION);
    }

    public static VoxelShape apply(BlockState state, VoxelShape shape) {
        return hasCollision(state) ? shape : Shapes.empty();
    }

    public static Boolean toggle(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.hasProperty(COLLISION)) {
            return null;
        }
        BlockState toggled = state.cycle(COLLISION);
        level.setBlock(pos, toggled, Block.UPDATE_ALL);
        return toggled.getValue(COLLISION);
    }
}
