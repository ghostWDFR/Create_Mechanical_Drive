package dev.createmechanicaldrive.content.schematic;

import com.simibubi.create.content.contraptions.StructureTransform;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Objects;
import java.util.UUID;

/**
 * Shared rules for blocks linked to a partner block (cardan shafts, rigid links,
 * suspension struts, drive chains) so they survive schematics.
 *
 * <ul>
 *     <li>Partners are saved as an offset from the block itself, never as an
 *     absolute position: a schematic is printed somewhere else.</li>
 *     <li>Create rotates/mirrors that offset through
 *     {@code TransformableBlockEntity}; see {@link #transformOffset}.</li>
 *     <li>A printed link starts "awaiting its partner": it does nothing (no
 *     checks, no breaking, no physics, no rendering) until the other end has
 *     been printed and points back. The Schematicannon prints blocks one at a
 *     time, in any order, and can pause for minutes.</li>
 *     <li>The link item is charged once, by the controller side, and refunded
 *     by the controller side if the link never completes.</li>
 *     <li>Links whose ends sit in different Sable sub-levels are not printed:
 *     the offset between two moving bodies means nothing in a new place.</li>
 * </ul>
 */
public final class PrintedLinks {

    /** How often (ticks) an awaiting link looks for its partner. */
    public static final int PARTNER_CHECK_INTERVAL =
            10;

    private PrintedLinks() {
    }

    public static long toOffset(BlockPos self, BlockPos partner) {
        return partner.subtract(self).asLong();
    }

    public static BlockPos fromOffset(BlockPos self, long offset) {
        return self.offset(BlockPos.of(offset));
    }

    /** Rotates/mirrors a partner position stored relative to {@code self}. */
    public static BlockPos transformPartner(
            StructureTransform transform,
            BlockPos self,
            BlockPos partner
    ) {
        return self.offset(transformOffset(transform, partner.subtract(self)));
    }

    public static BlockPos transformOffset(StructureTransform transform, BlockPos offset) {
        return transform.applyWithoutOffset(offset);
    }

    /**
     * True for a block entity that really stands in a server world. A
     * schematic's virtual copy is not registered in any world, so it keeps
     * the print data saved at export instead of recomputing it from stale
     * absolute positions.
     */
    public static boolean isLiveInWorld(BlockEntity blockEntity) {
        return blockEntity.getLevel() instanceof ServerLevel level
                && level.getBlockEntity(blockEntity.getBlockPos()) == blockEntity;
    }

    /** Both ends in the same frame (world or the same sub-level): printable. */
    public static boolean sameFrame(UUID ownSubLevel, UUID partnerSubLevel) {
        return Objects.equals(ownSubLevel, partnerSubLevel);
    }
}
