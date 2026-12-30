package com.example.botpanel.state;

import com.example.botpanel.config.BotConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Deque;

public class BotManager {
    public enum State { IDLE, MINING, RETURNING_SPAWN, REPAIRING, BUYING_FIREWORKS }

    private final BotConfig config;
    private final Deque<String> logs = new ArrayDeque<>();
    private State state = State.IDLE;
    private boolean running = false;

    public BotManager(BotConfig config) {
        this.config = config;
        log("Zainicjalizowano menedzer bota.");
    }

    public void toggle() {
        running = !running;
        state = running ? State.MINING : State.IDLE;
        log(running ? "Bot uruchomiony." : "Bot zatrzymany.");
    }

    public void tick(MinecraftClient client) {
        if (!running || client.player == null) return;

        int rockets = countItem(client, Items.FIREWORK_ROCKET);
        if (rockets < 30 && state != State.BUYING_FIREWORKS) {
            state = State.RETURNING_SPAWN;
            log("Malo fajerwerek (" + rockets + ") -> powrot na spawn.");
        }
    }

    private int countItem(MinecraftClient client, net.minecraft.item.Item target) {
        int total = 0;
        var inv = client.player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isOf(target)) total += stack.getCount();
        }
        return total;
    }

    public void log(String message) {
        String ts = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        logs.addLast("[" + ts + "] " + message);
        while (logs.size() > 120) logs.removeFirst();
    }

    public Deque<String> getLogs() { return logs; }
    public State getState() { return state; }
    public boolean isRunning() { return running; }
    public BotConfig getConfig() { return config; }
}
