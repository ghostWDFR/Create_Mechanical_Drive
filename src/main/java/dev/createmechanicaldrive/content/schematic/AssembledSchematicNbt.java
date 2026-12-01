package dev.createmechanicaldrive.content.schematic;

import com.simibubi.create.api.schematic.nbt.SafeNbtWriterRegistry;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import dev.createmechanicaldrive.CreateMechanicalDrive;
import dev.createmechanicaldrive.content.stirling_engine.StirlingEngineHeaterBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Set;

/**
 * Lets the Schematicannon print vehicles fully assembled: tires on wheel mounts,
 * wheels on track mounts, whole tracks, Stirling heater covers.
 *
 * <p>Create only copies block-entity data the block marks as safe. Blocks whose
 * contents cost items write everything except Create's kinetic state (speed,
 * network), and charge exactly those contents through their item requirements,
 * so printing an assembled vehicle costs the same as building it by hand.
 */
public final class AssembledSchematicNbt {

    /** Written by KineticBlockEntity; rebuilt by Create when the block is placed. */
    private static final Set<String> KINETIC_STATE =
            Set.of(
                    "Speed",
                    "Sequence",
                    "NeedsSpeedUpdate",
                    "Source",
                    "Network"
            );

    private AssembledSchematicNbt() {
    }

    /** Copies {@code full} (a normal save) into {@code safe}, without kinetic state. */
    public static void copyAssembled(CompoundTag full, CompoundTag safe) {
        for (String key : full.getAllKeys()) {
            if (!KINETIC_STATE.contains(key)) {
                safe.put(key, full.get(key).copy());
            }
        }
    }

    /** Adds an installed item (wheel, tire, ...) to a requirement list; exact match incl. components. */
    public static void require(List<ItemRequirement.StackRequirement> requirements, ItemStack installed) {
        if (!installed.isEmpty()) {
            requirements.add(new ItemRequirement.StrictNbtStackRequirement(
                    installed.copy(),
                    ItemRequirement.ItemUseType.CONSUME
            ));
        }
    }

    /** Block entities that are not Create SmartBlockEntities need a writer. */
    public static void register() {
        SafeNbtWriterRegistry.REGISTRY.register(
                CreateMechanicalDrive.STIRLING_ENGINE_HEATER_BLOCK_ENTITY.get(),
                (blockEntity, tag, registries) -> {
                    if (blockEntity instanceof StirlingEngineHeaterBlockEntity heater) {
                        heater.writeSchematicSafe(tag);
                    }
                }
        );
    }
}
