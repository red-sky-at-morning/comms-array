package com.github.red_sky_at_morning.commsarray.command;


import java.util.Optional;

import com.mojang.brigadier.context.CommandContext;

import eu.pb4.placeholders.api.PlaceholderContext;
import eu.pb4.placeholders.api.Placeholders;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.command.argument.MessageArgumentType;
import net.minecraft.network.message.MessageType;
import net.minecraft.network.message.MessageType.Parameters;
import net.minecraft.network.message.SentMessage;
import net.minecraft.network.message.SignedMessage;
import net.minecraft.registry.DynamicRegistryManager.Immutable;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public class ShoutingWhisperCommand {
    public static int LoudWhisperGlobal(CommandContext<ServerCommandSource> ctx, Text message) {
        // MutableText prefix = MutableText.of(Text.of(ctx.getSource().getPlayer().getUuid()+"$SHOUT").getContent());
        MutableText name = MutableText.of(Text.of("<"+ctx.getSource().getPlayer().getName().getString()+"> ").getContent());
        Text formattedMessage = Placeholders.parseText(message, PlaceholderContext.of(ctx.getSource().getPlayer()));
        SignedMessage signedMessage = SignedMessage.ofUnsigned(name.append(formattedMessage).getString());
        final Immutable registryManager = ctx.getSource().getServer().getRegistryManager();
        ctx.getSource().sendChatMessage(SentMessage.of(signedMessage), false, new Parameters(registryManager.getEntryOrThrow(MessageType.CHAT), Text.literal("SHOUT"), Optional.empty()));;
        return 1;
    }

    public static int LoudWhisperTargeted(CommandContext<ServerCommandSource> ctx, ServerPlayerEntity target, Text message) {
        MutableText prefix = MutableText.of(Text.of(ctx.getSource().getPlayer().getUuid()+"$SHOUT").getContent());
        MutableText name = MutableText.of(Text.of("<"+ctx.getSource().getPlayer().getName().getString()+"> [TARGETED SHOUT] ").getContent());
        Text formattedMessage = Placeholders.parseText(message, PlaceholderContext.of(ctx.getSource().getPlayer()));
        ctx.getSource().getPlayer().sendMessageToClient(prefix.append(name.append(formattedMessage)), false);
        target.sendMessageToClient(prefix.append(name.append(formattedMessage)), false);
        return 1;
    }

    public static void init() {
        CommandRegistrationCallback.EVENT
                .register((dispatcher, registryAccess,
                        environment) -> dispatcher.register(CommandManager.literal("shout")
                .requires(source -> source.hasPermissionLevel(2))
                    .then(CommandManager.argument("message", MessageArgumentType.message())
                        .executes(ctx -> LoudWhisperGlobal(ctx, MessageArgumentType.getMessage(ctx, "message"))))
                    .then(CommandManager.argument("target", EntityArgumentType.player())
                        .then(CommandManager.argument("message", MessageArgumentType.message()))
                            .executes(ctx -> LoudWhisperTargeted(ctx, EntityArgumentType.getPlayer(ctx, "target"), MessageArgumentType.getMessage(ctx, "message"))))
                            ));
    }
}