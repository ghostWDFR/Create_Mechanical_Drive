package dev.createmechanicaldrive.content.stirling_engine;

import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import dev.createmechanicaldrive.CreateMechanicalDrive;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public final class StirlingEngineFlywheelKinetics {

    public static final float BONUS_SU_PER_FLYWHEEL =
            512.0F;

    public static final float EXCESS_COST_SU_PER_FLYWHEEL =
            256.0F;

    public static final int MAX_EFFECTIVE_FLYWHEELS =
            4;

    private static final int MAX_SCAN_DISTANCE =
            128;

    private StirlingEngineFlywheelKinetics() {
    }

    /**
     * Flywheels on one straight shaft, and whether a Stirling Engine
     * crankshaft is part of that shaft.
     */
    public record ShaftFlywheels(
            List<KineticBlockEntity> flywheels,
            boolean hasStirlingCrankshaft
    ) {
    }

    /**
     * All flywheels on the same straight shaft as {@code origin}, including
     * origin. Any block accepted by {@link FlywheelSupport} counts.
     */
    public static ShaftFlywheels
    getFlywheelsOnShaft(
            KineticBlockEntity origin
    ) {
        List<KineticBlockEntity> result =
                new ArrayList<>();

        boolean[] crankshaft =
                new boolean[1];

        Level level =
                origin.getLevel();

        result.add(origin);

        if (level == null) {
            return new ShaftFlywheels(result, false);
        }

        if (!(origin.getBlockState().getBlock() instanceof IRotate originRotate)) {
            return new ShaftFlywheels(result, false);
        }

        Direction.Axis axis =
                originRotate.getRotationAxis(
                        origin.getBlockState()
                );

        collect(
                level,
                origin.getBlockPos(),
                Direction.get(
                        Direction.AxisDirection.POSITIVE,
                        axis
                ),
                result,
                crankshaft
        );

        collect(
                level,
                origin.getBlockPos(),
                Direction.get(
                        Direction.AxisDirection.NEGATIVE,
                        axis
                ),
                result,
                crankshaft
        );

        return new ShaftFlywheels(
                result,
                crankshaft[0]
        );
    }

    private static void collect(
            Level level,
            BlockPos origin,
            Direction direction,
            List<KineticBlockEntity> result,
            boolean[] crankshaft
    ) {
        BlockPos pos =
                origin.relative(
                        direction
                );

        for (
                int distance = 0;
                distance < MAX_SCAN_DISTANCE;
                distance++
        ) {
            BlockState state =
                    level.getBlockState(
                            pos
                    );

            if (!(
                    state.getBlock()
                            instanceof IRotate rotate
            )) {
                break;
            }

            if (!rotate.hasShaftTowards(
                    level,
                    pos,
                    state,
                    direction.getOpposite()
            )) {
                break;
            }

            if (
                    state.is(
                            CreateMechanicalDrive
                                    .STIRLING_ENGINE_POWERED_SHAFT
                                    .get()
                    )
            ) {
                crankshaft[0] =
                        true;
            }

            if (
                    FlywheelSupport.isFlywheel(
                            state
                    )
            ) {
                BlockEntity blockEntity =
                        level.getBlockEntity(
                                pos
                        );

                if (
                        blockEntity
                                instanceof KineticBlockEntity flywheel
                ) {
                    result.add(
                            flywheel
                    );
                }
            }

            if (!rotate.hasShaftTowards(
                    level,
                    pos,
                    state,
                    direction
            )) {
                break;
            }

            pos =
                    pos.relative(
                            direction
                    );
        }
    }
}