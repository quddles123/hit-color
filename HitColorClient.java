package dev.custom.hitcolor;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class HitColorClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.customhitcolor.open", InputConstants.KEY_H, KeyMapping.Category.MISC));

        ClientLifecycleEvents.CLIENT_STARTED.register(client -> OverlayColors.apply());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) open(client);
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registries) ->
                dispatcher.register(ClientCommands.literal("hitcolor").executes(context -> {
                    Minecraft client = context.getSource().getClient();
                    client.schedule(() -> open(client));
                    return 1;
                })));
    }

    private static void open(Minecraft client) {
        client.gui.setScreen(new HitColorScreen(client.gui.screen()));
    }
}
