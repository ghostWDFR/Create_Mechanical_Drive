package dev.createmechanicaldrive.content.tracks.chain;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Stores track positions relative to the block that saves them, in that
 * block's own frame (its horizontal facing turned to north).
 *
 * <p>Absolute positions break as soon as the blocks are moved by anything that
 * copies block-entity NBT: Sable schematics, Create schematics, sub-level
 * assembly. Relative offsets survive a translation, and because the stored
 * frame follows the block's facing, they also survive the structure being
 * rotated (the facing is rotated together with the blocks).
 */
public final class TrackLocalPos {
    private TrackLocalPos() {
    }

    public static long toLocal(BlockPos origin, BlockState originState, BlockPos target) {
        return target.subtract(origin).rotate(toNorth(originState)).asLong();
    }

    public static BlockPos toWorld(BlockPos origin, BlockState originState, long local) {
        return origin.offset(BlockPos.of(local).rotate(fromNorth(originState)));
    }

    /** Rotation that turns north into the block's facing. */
    private static Rotation fromNorth(BlockState state) {
        Direction facing = state.getOptionalValue(BlockStateProperties.HORIZONTAL_FACING)
                .orElse(Direction.NORTH);
        return switch (facing) {
            case EAST -> Rotation.CLOCKWISE_90;
            case SOUTH -> Rotation.CLOCKWISE_180;
            case WEST -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    private static Rotation toNorth(BlockState state) {
        return switch (fromNorth(state)) {
            case CLOCKWISE_90 -> Rotation.COUNTERCLOCKWISE_90;
            case COUNTERCLOCKWISE_90 -> Rotation.CLOCKWISE_90;
            default -> fromNorth(state);
        };
    }
}
