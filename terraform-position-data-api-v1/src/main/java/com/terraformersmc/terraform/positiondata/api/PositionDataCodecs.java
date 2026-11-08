package com.terraformersmc.terraform.positiondata.api;

import com.terraformersmc.terraform.positiondata.impl.PositionDataImpl;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Supplies FAWE's optional protocol-v1 portable-data codecs without depending on FAWE. */
public final class PositionDataCodecs implements Supplier<List<Map<String, Object>>> {
	@Override
	public List<Map<String, Object>> get() {
		return PositionDataImpl.kinds().stream().map(PositionDataCodecs::declaration).toList();
	}

	// Exports only a single position's value; absence is represented by an empty Optional.
	private static <T> Map<String, Object> declaration(PositionData<T> kind) {
		Predicate<BlockState> holds = kind::holds;
		BiFunction<ServerLevel, BlockPos, @Nullable CompoundTag> read = (level, pos) -> {
			LevelChunk chunk = loaded(level, pos);
			T value = kind.getRaw(chunk, pos);
			if (value == null) return null;
			if (!kind.holds(chunk.getBlockState(pos))) {
				throw new IllegalStateException("Stale position data " + kind.id() + " at " + pos);
			}
			CompoundTag payload = new CompoundTag();
			payload.put("value", kind.valueCodec().encodeStart(
					level.registryAccess().createSerializationContext(NbtOps.INSTANCE), value).getOrThrow());
			return payload;
		};
		BiFunction<ServerLevel, Optional<CompoundTag>, Consumer<BlockPos>> prepare = (level, payload) -> {
			owner(level);
			T value = null;
			if (payload.isPresent()) {
				if (!payload.get().keySet().equals(Set.of("value"))) {
					throw new IllegalArgumentException("Invalid position data " + kind.id());
				}
				value = kind.valueCodec().parse(level.registryAccess().createSerializationContext(NbtOps.INSTANCE),
						payload.get().get("value")).getOrThrow();
			}
			T decoded = value;
			return pos -> {
				LevelChunk chunk = loaded(level, pos);
				if (decoded != null && !kind.holds(chunk.getBlockState(pos))) {
					throw new IllegalStateException("Position data cannot live at " + pos);
				}
				kind.put(chunk, pos, decoded);
			};
		};
		return Map.of("id", kind.id().toString(), "version", 1, "holds", holds,
				"read", read, "prepare", prepare);
	}

	// Never generates or acquires an unticketed chunk during a read or restoration.
	private static LevelChunk loaded(ServerLevel level, BlockPos pos) {
		owner(level);
		LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
		if (chunk == null) throw new IllegalStateException("Position-data chunk is not loaded at " + pos);
		return chunk;
	}

	// Preparing a restore and applying it are both owner-thread operations.
	private static void owner(ServerLevel level) {
		if (!level.getServer().isSameThread()) {
			throw new IllegalStateException("Position-data codecs run on the server thread only");
		}
	}
}
