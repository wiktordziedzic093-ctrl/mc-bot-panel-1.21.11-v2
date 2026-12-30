package com.example.botpanel;

import com.example.botpanel.config.BotConfig;
import com.example.botpanel.gui.BotPanelScreen;
import com.example.botpanel.state.BotManager;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class BotPanelMod implements ClientModInitializer {
    private BotManager manager;

    @Override
    public void onInitializeClient() {
        BotConfig config = BotConfig.load();
        this.manager = new BotManager(config);

        ClientTickEvents.END_CLIENT_TICK.register(client -> manager.tick(client));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("newbot")
                        .executes(ctx -> {
                            var client = ctx.getSource().getClient();
                            client.send(() -> client.setScreen(new BotPanelScreen(manager)));
                            return 1;
                        })
                        .then(ClientCommandManager.argument("action", StringArgumentType.word())
                                .executes(ctx -> {
                                    String action = StringArgumentType.getString(ctx, "action");
                                    if ("toggle".equalsIgnoreCase(action)) manager.toggle();
                                    return 1;
                                }))));
    }
}
