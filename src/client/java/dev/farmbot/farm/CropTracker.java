package dev.farmbot.farm;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class CropTracker {
    private static final FarmBounds DEFAULT_FARM_BOUNDS = new FarmBounds(
            new BlockPos(-45, 71, 49),
            new BlockPos(45, 72, 142)
    );

    private final Map<BlockPos, PumpkinData> availablePumpkins = new HashMap<>();
    private FarmBounds farmBounds = DEFAULT_FARM_BOUNDS;

    public void setFarmBounds(BlockPos firstCorner, BlockPos secondCorner) {
        requireClientThread();
        farmBounds = new FarmBounds(firstCorner, secondCorner);
        availablePumpkins.keySet().removeIf(pos -> !farmBounds.contains(pos));
    }

    public void clearFarmBounds() {
        requireClientThread();
        farmBounds = null;
        availablePumpkins.clear();
    }

    public Optional<BlockState> getBlockState(BlockPos pos) {
        requireClientThread();
        ClientLevel level = Minecraft.getInstance().level;
        return level == null ? Optional.empty() : Optional.of(level.getBlockState(pos));
    }

    public Map<BlockPos, PumpkinData> getAvailablePumpkins() {
        requireClientThread();
        return Map.copyOf(availablePumpkins);
    }

    public boolean hasPumpkin(BlockPos stemPos) {
        requireClientThread();
        ClientLevel level = Minecraft.getInstance().level;
        return level != null && findPumpkinFruit(level, stemPos).isPresent();
    }

    public void onBlockStateChanged(BlockPos pos) {
        requireClientThread();
        if (farmBounds == null) {
            return;
        }

        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }

        refreshPumpkinAt(level, pos);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            refreshPumpkinAt(level, pos.relative(direction));
        }
    }

    private void refreshPumpkinAt(ClientLevel level, BlockPos stemPos) {
        if (!farmBounds.contains(stemPos)) {
            return;
        }

        Optional<BlockPos> fruitPos = findPumpkinFruit(level, stemPos);
        if (fruitPos.isPresent()) {
            BlockPos immutableStemPos = stemPos.immutable();
            availablePumpkins.put(
                    immutableStemPos,
                    new PumpkinData(immutableStemPos, fruitPos.get())
            );
        } else {
            availablePumpkins.remove(stemPos);
        }
    }

    private static Optional<BlockPos> findPumpkinFruit(ClientLevel level, BlockPos stemPos) {
        BlockState stemState = level.getBlockState(stemPos);
        if (!stemState.is(Blocks.PUMPKIN_STEM)
                && !stemState.is(Blocks.ATTACHED_PUMPKIN_STEM)) {
            return Optional.empty();
        }

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighbor = stemPos.relative(direction);
            if (level.getBlockState(neighbor).is(Blocks.PUMPKIN)) {
                return Optional.of(neighbor.immutable());
            }
        }

        return Optional.empty();
    }

    private static void requireClientThread() {
        if (!Minecraft.getInstance().isSameThread()) {
            throw new IllegalStateException("CropTracker must only be accessed on the client thread");
        }
    }
}
