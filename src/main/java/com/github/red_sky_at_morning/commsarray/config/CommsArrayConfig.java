package com.github.red_sky_at_morning.commsarray.config;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import com.github.red_sky_at_morning.commsarray.CommsArray;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;

import net.fabricmc.loader.api.FabricLoader;

public class CommsArrayConfig {
    public static final int REQUIRED_VERSION = 1;

    private static File file = FabricLoader.getInstance().getGameDir().resolve("config").resolve("comms_array_uplink.json").toFile();
    public static CommsArrayConfig load() {
        Gson gson = new GsonBuilder()
                        .setPrettyPrinting()
                        .disableHtmlEscaping()
                        .serializeNulls()
                        .create();
        try {
            if (!file.exists()) {
                file.getParentFile().mkdir();

                CommsArrayConfig defaults = new CommsArrayConfig();

                FileWriter writer = new FileWriter(file);
                gson.toJson(defaults, writer);
                writer.close();

                return defaults;
            }

            CommsArrayConfig config = gson.fromJson(new FileReader(file), CommsArrayConfig.class);
            if (config.VERSION != REQUIRED_VERSION) {
                CommsArray.LOGGER.error("Error reading the config for Comms Array Uplink: Found incompatible config version {} (expected version {})", config.VERSION, REQUIRED_VERSION);
            }
            
            // boolean inList = false;
            // for (String level : SHARE_LEVELS) {
            //     if (config.SHARE_LEVEL == level) {
            //         inList = true;
            //     }
            // }
            // if (!inList) {
            //     CommsArray.LOGGER.error("Error reading the config for Comms Array Uplink: Share level {} not in list (expected \"DISABLED\", \"FACTION\", or \"FULL\")", config.SHARE_LEVEL);
            //     config.SHARE_LEVEL = "DISABLED";
            // }

            return config;
        } catch (Exception e) {
            CommsArray.LOGGER.error("Error reading the config for Comms Array Uplink: ", e);
            return new CommsArrayConfig();
        }
        // return new CommsArrayConfig();
    }

    @SerializedName("version")
    public int VERSION = REQUIRED_VERSION;

    @SerializedName("discovery_range")
    public int RANGE = 16;

    // 0 = disabled
    // 1 = faction (if factions installed)
    // 2 = full
    // @SerializedName("share_level")
    // public String SHARE_LEVEL = "DISABLED";
    // public static final String[] SHARE_LEVELS = {"DISABLED", "FACTION", "FULL"};
}
