package com.github.red_sky_at_morning.commsarray.compat;

import static com.github.red_sky_at_morning.commsarray.CommsArray.LOGGER;

import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import io.icker.factions.api.persistents.Faction;
import io.icker.factions.api.persistents.User;
import io.icker.factions.api.persistents.User.ChatMode;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.network.ServerPlayerEntity;

public class FabricFactionsCompat {
    public static void init() {
        if (!FabricLoader.getInstance().isModLoaded("factions")) {
            // if (CommsArray.CONFIG.SHARE_LEVEL == "FACTION") {
            //     CommsArray.LOGGER.warn("Factions mod not loaded but found share level FACTION. Disabling share...");
            //     CommsArray.CONFIG.SHARE_LEVEL = "DISABLED";
            // }
            return;
        }
        LOGGER.info("Fabric factions loaded!");
    }

    public static boolean forceMessage(ServerPlayerEntity player) {
        User serverUser = getUser(player.getUuid());
        if (serverUser.chat == ChatMode.GLOBAL) return false;
        return true;
    }
    
    @Nullable
    public static List<User> getByFaction(UUID FactionId) {
        if (!FabricLoader.getInstance().isModLoaded("factions")) return null;
        return User.getByFaction(FactionId);
    }

    @Nullable
    public static List<User> getFactionMates(UUID playerId) {
        if (!FabricLoader.getInstance().isModLoaded("factions")) return null;
        return getByFaction(getFaction(playerId).getID());
    }

    @Nullable
    public static User getUser(UUID playerId) {
        if (!FabricLoader.getInstance().isModLoaded("factions")) return null;
        return User.get(playerId);
    }

    @Nullable
    public static Faction getFaction(UUID playerId) {
        if (!FabricLoader.getInstance().isModLoaded("factions")) return null;
        return getUser(playerId).getFaction();
    }
}
