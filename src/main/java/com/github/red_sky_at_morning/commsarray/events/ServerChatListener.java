package com.github.red_sky_at_morning.commsarray.events;

import com.github.red_sky_at_morning.commsarray.compat.FabricFactionsCompat;
import com.github.red_sky_at_morning.commsarray.component.CommTracker;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.network.message.MessageType;
import net.minecraft.registry.DynamicRegistryManager.Immutable;
import net.minecraft.server.MinecraftServer;

public class ServerChatListener {
    public static void init() {
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> {
            // just in case
            if (sender == null) {
                return true;
            }
            MinecraftServer server = sender.getServer();
            if (server == null) {
                return false;
            }

            final Immutable registryManager = server.getRegistryManager();
            if ((params.type() != registryManager.getEntryOrThrow(MessageType.CHAT)) && (params.type() != registryManager.getEntryOrThrow(MessageType.SAY_COMMAND))) {
                return true;
            }

            if (FabricFactionsCompat.forceMessage(sender)) {
                return true;
            }

            // if (params.name() == Text.literal("SHOUT")) {
            //     return true;
            // }

            CommTracker.COMM_TRACKER.get(sender).broadcast(message);
            return false;
        });
    }
}