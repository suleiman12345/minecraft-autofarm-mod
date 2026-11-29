package dev.farmbot;

import dev.farmbot.controller.BotState;
import dev.farmbot.controller.FarmController;
import dev.farmbot.input.KeyHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FarmBotClient implements ClientModInitializer {
    public static final String MOD_ID = "farmbot";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private final FarmController route = new FarmController();
    private boolean wasRunning;

    @Override
    public void onInitializeClient() {
        KeyHandler.register();
        ClientTickEvents.END_CLIENT_TICK.register(this::onEndClientTick);
        LOGGER.info("FarmBot initialized");
    }

    private void onEndClientTick(Minecraft client) {
        KeyHandler.handleToggle(client);
        boolean running = KeyHandler.getStateMachine().getState() == BotState.RUNNING;

        // Старт/стоп контроллера только при смене состояния (в т.ч. после остановки из-за ошибки).
        if (running != wasRunning) {
            wasRunning = running;
            if (running) route.start(client);
            else route.stop(client);
        }

        if (running && !route.tick(client)) {
            KeyHandler.getStateMachine().stop(client);
        }
    }
}