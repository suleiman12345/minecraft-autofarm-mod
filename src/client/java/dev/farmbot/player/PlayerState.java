package dev.farmbot.player;

import net.minecraft.world.phys.Vec3;

public record PlayerState(
        double x,
        double y,
        double z,
        float yaw,
        float pitch,
        Vec3 lookDirection
) {
}
