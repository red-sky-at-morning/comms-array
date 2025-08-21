package com.github.red_sky_at_morning.commsarray;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.github.red_sky_at_morning.commsarray.command.ContactsCommand;
import com.github.red_sky_at_morning.commsarray.command.ShoutingWhisperCommand;
import com.github.red_sky_at_morning.commsarray.component.CommTracker;
import com.github.red_sky_at_morning.commsarray.config.CommsArrayConfig;
import com.github.red_sky_at_morning.commsarray.events.ServerChatListener;

import net.fabricmc.api.ModInitializer;

public class CommsArray implements ModInitializer{
	public static final String MOD_ID = "comms-array";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static CommsArrayConfig CONFIG = CommsArrayConfig.load();

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

        // Components
		CommTracker.init();
        
        // Commands
        ContactsCommand.init();
        // ShoutingWhisperCommand.init();

        // Events
        ServerChatListener.init();
	}
}