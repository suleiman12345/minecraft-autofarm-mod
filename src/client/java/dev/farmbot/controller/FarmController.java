package dev.farmbot.controller;

import dev.farmbot.input.KeyHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;

public final class FarmController {
    public enum CropType {
        MELON, PUMPKIN
    }

    private float yaw;
    private int z;
    private CropType currentCrop = CropType.PUMPKIN;

    private static final float PUMPKIN_YAW = 180.0f;
    private static final float MELON_YAW = 0.0f;
    private final float PITCH = -58.5f;

    private static final int PUMPKIN_Z = -44;            // блочная Z-координата, на которой запускается выход
    private static final int MELON_Z = 47;            // блочная Z-координата, на которой запускается выход
    private static final int STUCK_TICKS = 5;        // сколько тиков без движения считать "упёрся" (20 = 1 сек)
    private static final double MOVE_EPSILON = 0.01;  // минимальный сдвиг за тик, который считается движением

    public float getYaw() {
        switch (currentCrop) {
            case MELON -> yaw = MELON_YAW;
            case PUMPKIN -> yaw = PUMPKIN_YAW;
        }
        return yaw;
    }
    
    public float getZ() {
        switch (currentCrop) {
            case MELON -> z = MELON_Z;
            case PUMPKIN -> z = PUMPKIN_Z;
        }
        return z;
    }

    public void setCrop(CropType crop) {
        this.currentCrop = crop;
    }

    private enum Phase {
        FARM,        // W + ЛКМ + страф влево/вправо
        EXIT_SIDE,  // без W и ЛКМ, идём вплаво или влево до упора
        EXIT_BACK    // идём назад (S) до упора
    }

    private Phase phase;
    private boolean right;          // текущее направление страфа в фазе FARM: true = D, false = A
    private boolean jumpPressed;    // прыжок нажат на прошлом тике, его нужно отпустить

    private double lastX, lastZ;
    private int stillTicks;

    public void start(Minecraft client) {
        releaseKeys(client);
        phase = Phase.FARM;
        right = true;
        jumpPressed = false;

        LocalPlayer player = client.player;
        if (player != null) {
            player.setYRot(getYaw());
            player.setXRot(PITCH);
            resetStuck(player);
        }
    }

    public void stop(Minecraft client) {
        releaseKeys(client);
    }

    /** Возвращает false, если контроллер остановился и тикать его больше нельзя. */
    public boolean tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || phase == null) {
            releaseKeys(client);
            return false;
        }

        Options keys = client.options;

        // Прыжок — ровно на один тик.
        if (jumpPressed) {
            keys.keyJump.setDown(false);
            jumpPressed = false;
        }

        // Взгляд держим фиксированным.
        player.setYRot(getYaw());
        player.setXRot(PITCH);

        updateStuck(player);

        if (stillTicks >= STUCK_TICKS) {
            onStuck(player, keys);
        }

        applyKeys(keys);
        return true;
    }

    /** Реакция на остановку зависит от текущей фазы. */
    private void onStuck(LocalPlayer player, Options keys) {
        switch (phase) {
            case FARM -> {
                if (player.getBlockZ() >= getZ()-2 && player.getBlockZ() <= getZ()+2) {
                    // Дошли до края по Z: заканчиваем ряд.
                    phase = Phase.EXIT_SIDE;
                } else {
                    // Упёрлись в стену: меняем направление A <-> D.
                    right = !right;
                }
            }
            case EXIT_SIDE -> phase = Phase.EXIT_BACK;
            case EXIT_BACK -> {
                // Идём влево, один раз прыгаем, снова W + ЛКМ.
                phase = Phase.FARM;
                if (currentCrop == CropType.PUMPKIN) {
                    right = false;
                } else {
                    right = true;
                };
                keys.keyJump.setDown(true);
                jumpPressed = true;
            }
        }
        resetStuck(player);
    }

    private void applyKeys(Options keys) {
        boolean farm = phase == Phase.FARM;

        if (currentCrop == CropType.PUMPKIN) {
            keys.keyLeft.setDown(farm && !right);
            keys.keyRight.setDown(phase == Phase.EXIT_SIDE || (farm && right));
        } else {
            keys.keyRight.setDown(farm && right);
            keys.keyLeft.setDown(phase == Phase.EXIT_SIDE || (farm && !right));
        }
        keys.keyUp.setDown(farm);
        keys.keyAttack.setDown(farm);
        keys.keyDown.setDown(phase == Phase.EXIT_BACK);
    }

    private void updateStuck(LocalPlayer player) {
        double moved = Math.hypot(player.getX() - lastX, player.getZ() - lastZ);
        stillTicks = moved < MOVE_EPSILON ? stillTicks + 1 : 0;
        lastX = player.getX();
        lastZ = player.getZ();
    }

    private void resetStuck(LocalPlayer player) {
        stillTicks = 0;
        lastX = player.getX();
        lastZ = player.getZ();
    }

    private void releaseKeys(Minecraft client) {
        KeyHandler.releaseManagedKeys(client);
        if (client != null && client.options != null) {
            client.options.keyJump.setDown(false);
            client.options.keyDown.setDown(false);
        }
    }
}