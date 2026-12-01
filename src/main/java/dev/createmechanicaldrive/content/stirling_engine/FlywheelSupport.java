package dev.createmechanicaldrive.content.stirling_engine;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Which blocks count as flywheels for the stress bonus.
 *
 * <p>Every block in the {@code mechanical_drive:flywheels} tag: the Stirling
 * Engine Flywheel and Create's own flywheel by default; modpacks can add other
 * mods' flywheels with a datapack.
 *
 * <p>The Stirling Engine Flywheel works on any shaft. Flywheels of other mods
 * only give the bonus on a shaft driven by a Stirling Engine crankshaft, so
 * installing this mod does not change how they behave anywhere else.
 */
public final class FlywheelSupport {

    public static final TagKey<Block> FLYWHEELS =
            TagKey.create(
                    Registries.BLOCK,
                    ResourceLocation.fromNamespaceAndPath(
                            "mechanical_drive",
                            "flywheels"
                    )
            );

    private FlywheelSupport() {
    }

    public static boolean isFlywheel(BlockState state) {
        return state.is(FLYWHEELS);
    }

    public static boolean isFlywheel(KineticBlockEntity blockEntity) {
        return isFlywheel(blockEntity.getBlockState());
    }

    /** Whether this flywheel's bonus counts on a shaft with/without a Stirling crankshaft. */
    public static boolean countsOnShaft(
            KineticBlockEntity flywheel,
            boolean hasStirlingCrankshaft
    ) {
        return hasStirlingCrankshaft
                || flywheel instanceof StirlingEngineFlywheelBlockEntity;
    }

    /** 0..1 share of the flywheel bonus this flywheel currently provides. */
    public static float getEfficiency(KineticBlockEntity blockEntity) {
        if (blockEntity instanceof StirlingEngineFlywheelBlockEntity flywheel) {
            return flywheel.getEfficiency();
        }

        if (blockEntity instanceof FlywheelInertiaHolder holder) {
            return holder.mechanicalDrive$getFlywheelInertia()
                    .getEfficiency(blockEntity.getSpeed());
        }

        return 0.0F;
    }
}
