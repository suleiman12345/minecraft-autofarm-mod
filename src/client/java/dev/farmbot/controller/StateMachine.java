package dev.farmbot.controller;

import dev.farmbot.FarmBotClient;
import dev.farmbot.input.KeyHandler;
import net.minecraft.client.Minecraft;

public final class StateMachine {
    private BotState state = BotState.STOPPED;

    public BotState getState() {
        return state;
    }

    public void toggle(Minecraft client) {
        if (state == BotState.RUNNING) {
            stop(client);
        } else {
            state = BotState.RUNNING;
            FarmBotClient.LOGGER.info("FarmBot started");
        }
    }

    public void stop(Minecraft client) {
        KeyHandler.releaseManagedKeys(client);
        state = BotState.STOPPED;
        FarmBotClient.LOGGER.info("FarmBot stopped; managed keys released");
    }
}
