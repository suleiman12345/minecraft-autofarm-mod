package dev.farmbot.input;

import dev.farmbot.controller.StateMachine;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public final class KeyHandler {
    private static final StateMachine STATE_MACHINE = new StateMachine();
    private static KeyMapping toggleKey;

    private KeyHandler() {
    }

    public static void register() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("farmbot", "controls")
        );
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.farmbot.toggle",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_F4,
                category
        ));
    }

    public static void handleToggle(Minecraft client) {
        while (toggleKey.consumeClick()) {
            STATE_MACHINE.toggle(client);
        }
    }

    public static void releaseManagedKeys(Minecraft client) {
        Options options = client.options;
        List.of(
                options.keyUp,
                options.keyDown,
                options.keyLeft,
                options.keyRight,
                options.keyJump,
                options.keyShift,
                options.keySprint,
                options.keyAttack,
                options.keyUse
        ).forEach(key -> key.setDown(false));
    }

    public static StateMachine getStateMachine() {
        return STATE_MACHINE;
    }
}
