package dev.farmbot.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.Optional;

public final class PlayerStateProvider {
    public Optional<PlayerState> getState(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null) {
            return Optional.empty();
        }

        return Optional.of(new PlayerState(
                player.getX(),
                player.getY(),
                player.getZ(),
                player.getYRot(),
                player.getXRot(),
                player.getLookAngle()
        ));
    }
}
