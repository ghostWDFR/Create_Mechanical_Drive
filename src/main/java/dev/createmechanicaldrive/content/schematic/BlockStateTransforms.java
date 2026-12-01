package dev.createmechanicaldrive.content.schematic;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.HashMap;
import java.util.Map;

/**
 * Rotates and mirrors every orientation property of a block state: facings
 * (any {@link DirectionProperty}, e.g. facing, output_facing, mount), axes and
 * per-side booleans named north/east/south/west.
 *
 * <p>Used by blocks whose parent class does not turn all of their properties,
 * so they keep their orientation when a rotated or mirrored schematic is
 * printed, a Create contraption is rotated or a Sable sub-level is assembled.
 * Blocks call this instead of {@code super}, so no property is turned twice.
 */
public final class BlockStateTransforms {

    private BlockStateTransforms() {
    }

    public static BlockState rotate(BlockState state, Rotation rotation) {
        if (rotation == Rotation.NONE) {
            return state;
        }
        return transform(state, rotation::rotate, rotation == Rotation.CLOCKWISE_90
                || rotation == Rotation.COUNTERCLOCKWISE_90);
    }

    public static BlockState mirror(BlockState state, Mirror mirror) {
        if (mirror == Mirror.NONE) {
            return state;
        }
        return transform(state, mirror::mirror, false);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static BlockState transform(
            BlockState state,
            java.util.function.UnaryOperator<Direction> turn,
            boolean swapsHorizontalAxes
    ) {
        BlockState result = state;
        Map<Direction, Boolean> sides = new HashMap<>();
        Map<Direction, BooleanProperty> sideProperties = new HashMap<>();

        for (Property<?> property : state.getProperties()) {
            if (property instanceof DirectionProperty facing) {
                Direction turned = turn.apply(state.getValue(facing));
                if (facing.getPossibleValues().contains(turned)) {
                    result = result.setValue(facing, turned);
                }
            } else if (property instanceof EnumProperty enumProperty
                    && enumProperty.getValueClass() == Direction.Axis.class) {
                Direction.Axis axis = (Direction.Axis) state.getValue(enumProperty);
                if (swapsHorizontalAxes && axis != Direction.Axis.Y) {
                    Direction.Axis swapped = axis == Direction.Axis.X
                            ? Direction.Axis.Z
                            : Direction.Axis.X;
                    if (enumProperty.getPossibleValues().contains(swapped)) {
                        result = result.setValue(enumProperty, swapped);
                    }
                }
            } else if (property instanceof BooleanProperty bool) {
                Direction side = horizontalSide(bool.getName());
                if (side != null) {
                    sides.put(side, state.getValue(bool));
                    sideProperties.put(side, bool);
                }
            }
        }

        // Per-side flags move with the side they belong to.
        if (sideProperties.size() == 4) {
            for (Map.Entry<Direction, Boolean> entry : sides.entrySet()) {
                result = result.setValue(
                        sideProperties.get(turn.apply(entry.getKey())),
                        entry.getValue()
                );
            }
        }
        return result;
    }

    private static Direction horizontalSide(String name) {
        return switch (name) {
            case "north" -> Direction.NORTH;
            case "east" -> Direction.EAST;
            case "south" -> Direction.SOUTH;
            case "west" -> Direction.WEST;
            default -> null;
        };
    }
}
