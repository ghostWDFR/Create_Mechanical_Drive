package dev.createmechanicaldrive.content.tracks.chain;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public record TrackAssembly(
        TrackType type,
        List<BlockPos> nodes,
        int linkCount
) {
    private static final String TYPE_TAG = "Type";
    /** Node offsets from the sprocket in its own frame, see {@link TrackLocalPos}. */
    private static final String LOCAL_NODES_TAG = "LocalNodes";
    /** Absolute node positions written by older versions; still read for old worlds. */
    private static final String LEGACY_NODES_TAG = "Nodes";
    private static final String LINK_COUNT_TAG = "LinkCount";

    public TrackAssembly {
        nodes = List.copyOf(nodes);
    }

    public boolean contains(BlockPos pos) {
        return nodes.contains(pos);
    }

    public CompoundTag write(BlockPos sprocketPos, BlockState sprocketState) {
        CompoundTag tag = new CompoundTag();
        tag.putString(TYPE_TAG, type.serializedName());
        tag.putLongArray(
                LOCAL_NODES_TAG,
                nodes.stream()
                        .mapToLong(node -> TrackLocalPos.toLocal(sprocketPos, sprocketState, node))
                        .toArray()
        );
        tag.putInt(LINK_COUNT_TAG, linkCount);
        return tag;
    }

    @Nullable
    public static TrackAssembly read(
            CompoundTag tag,
            BlockPos sprocketPos,
            BlockState sprocketState
    ) {
        boolean local = tag.contains(LOCAL_NODES_TAG, Tag.TAG_LONG_ARRAY);
        if (!tag.contains(TYPE_TAG, Tag.TAG_STRING)
                || !(local || tag.contains(LEGACY_NODES_TAG, Tag.TAG_LONG_ARRAY))
                || !tag.contains(LINK_COUNT_TAG, Tag.TAG_ANY_NUMERIC)) {
            return null;
        }

        TrackType type = TrackType.fromSerializedName(tag.getString(TYPE_TAG));
        long[] packedNodes = tag.getLongArray(local ? LOCAL_NODES_TAG : LEGACY_NODES_TAG);
        int linkCount = tag.getInt(LINK_COUNT_TAG);
        if (type == null || packedNodes.length < 2 || linkCount < 1) {
            return null;
        }

        List<BlockPos> nodes = new ArrayList<>(packedNodes.length);
        for (long packedNode : packedNodes) {
            nodes.add(local
                    ? TrackLocalPos.toWorld(sprocketPos, sprocketState, packedNode)
                    : BlockPos.of(packedNode));
        }
        return new TrackAssembly(type, nodes, linkCount);
    }
}
