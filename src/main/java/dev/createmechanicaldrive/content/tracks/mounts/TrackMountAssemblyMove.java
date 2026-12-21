package dev.createmechanicaldrive.content.tracks.mounts;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public interface TrackMountAssemblyMove {
    void mechanicalDrive$prepareAssemblyMove();

    boolean mechanicalDrive$isAssemblyMoving();

    static void prepare(ServerLevel originLevel, BlockPos oldPos) {
        if (originLevel.getBlockEntity(oldPos) instanceof TrackMountAssemblyMove moving) {
            moving.mechanicalDrive$prepareAssemblyMove();
        }
    }

    static boolean isMoving(Object blockEntity) {
        return blockEntity instanceof TrackMountAssemblyMove moving
                && moving.mechanicalDrive$isAssemblyMoving();
    }
}
