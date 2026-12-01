package dev.createmechanicaldrive.content.stirling_engine;

import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class StirlingEngineFlywheelBlockEntity
        extends KineticBlockEntity {

    public static final float MINIMUM_RPM =
            FlywheelInertia.MINIMUM_RPM;

    private final FlywheelInertia inertia =
            new FlywheelInertia();

    private float clientAngle;

    private float previousClientAngle;

    private float previousEfficiency =
            -1.0F;

    public StirlingEngineFlywheelBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(
                type,
                pos,
                state
        );
    }

    @Override
    public void tick() {
        super.tick();

        inertia.tick(
                getSpeed()
        );

        if (
                level != null
                        && level.isClientSide
        ) {
            previousClientAngle =
                    clientAngle;

            clientAngle +=
                    KineticBlockEntity
                            .convertToAngular(
                                    inertia.getSpeed()
                            );

            clientAngle =
                    Mth.wrapDegrees(
                            clientAngle
                    );
        }

        if (
                level == null
                        || level.isClientSide
        ) {
            return;
        }

        float efficiency =
                getEfficiency();

        if (
                Math.abs(
                        efficiency
                                - previousEfficiency
                ) >= 0.01F
        ) {
            previousEfficiency =
                    efficiency;

            refreshFlywheelNetwork();

            setChanged();
            sendData();
        }
    }

    public float getFlywheelAngle(
            float partialTicks
    ) {
        float difference =
                Mth.wrapDegrees(
                        clientAngle
                                - previousClientAngle
                );

        float angleDegrees =
                previousClientAngle
                        + difference
                        * partialTicks;

        return angleDegrees
                * Mth.DEG_TO_RAD;
    }

    public float getEfficiency() {
        return inertia.getEfficiency(
                getSpeed()
        );
    }

    public Direction.Axis getAxis() {
        return getBlockState()
                .getValue(
                        StirlingEngineFlywheelBlock.AXIS
                );
    }

    @Override
    public void remove() {
        KineticNetwork network =
                level != null
                        && !level.isClientSide
                        && hasNetwork()
                        ? getOrCreateNetwork()
                        : null;

        super.remove();

        if (
                network != null
                        && !network.members.isEmpty()
        ) {
            network.updateNetwork();
        }
    }

    @Override
    public float calculateStressApplied() {
        lastStressApplied =
                0.0F;

        return 0.0F;
    }

    private void refreshFlywheelNetwork() {
        if (!hasNetwork()) {
            return;
        }

        KineticNetwork network =
                getOrCreateNetwork();

        if (network == null) {
            return;
        }

        network.updateNetwork();
    }

    @Override
    protected void write(
            CompoundTag tag,
            HolderLookup.Provider registries,
            boolean clientPacket
    ) {
        super.write(
                tag,
                registries,
                clientPacket
        );

        inertia.write(
                tag
        );
    }

    @Override
    protected void read(
            CompoundTag tag,
            HolderLookup.Provider registries,
            boolean clientPacket
    ) {
        super.read(
                tag,
                registries,
                clientPacket
        );

        inertia.read(
                tag
        );
    }
}