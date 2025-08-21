package com.github.red_sky_at_morning.commsarray.command;

import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import com.github.red_sky_at_morning.commsarray.component.CommTracker;
import com.mojang.brigadier.context.CommandContext;

import me.drex.message.api.LocalizedMessage;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

import static com.github.red_sky_at_morning.commsarray.CommsArray.LOGGER;

public class ContactsCommand {
    private static int get(CommandContext<ServerCommandSource> ctx, ServerPlayerEntity player, boolean isSelf) {
        ArrayList<UUID> contacts = CommTracker.COMM_TRACKER.get(player).getKnown();
        LOGGER.info("Contacts for {}: {}", player.getName().getString(), contacts.toString());
        if (contacts.size() == 0) {
            MutableText noneText = isSelf ? LocalizedMessage.localized("command.commsarray.contacts.none.self") : LocalizedMessage.builder("command.commsarray.contacts.none").addPlaceholder("playername", player.getName()).build();
            ctx.getSource().sendFeedback(() -> noneText, false);
            return 0;
        }
        MutableText contactsHeader = isSelf ? LocalizedMessage.localized("command.commsarray.contacts.list.self") : LocalizedMessage.builder("command.commsarray.contacts.list").addPlaceholder("playername", player.getName()).build();
        ctx.getSource().sendFeedback(() -> (contactsHeader), false);
        AtomicInteger unknown = new AtomicInteger();
        for (UUID contact : contacts) {
            ServerPlayerEntity serverPlayer = ctx.getSource().getServer().getPlayerManager().getPlayer(contact);
            // ctx.getSource().sendFeedback(() -> Text.literal("\n"), false);
            if (!(serverPlayer == null)) {
                ctx.getSource().sendFeedback(() -> serverPlayer.getName(), false);
            } else {
                unknown.addAndGet(1);
            }
        }
        if (unknown.get() != 0) {
            ctx.getSource().sendFeedback(() -> LocalizedMessage.builder("command.commsarray.contacts.list.unknown").addPlaceholder("num", unknown).build(), false);
        }
        return contacts.size();
    }

    // private static int share(CommandContext<ServerCommandSource> ctx, ServerPlayerEntity player,
    //         ServerPlayerEntity shareTo) {
    //     int share_level = 0;
    //     for (int i = 0; i < CommsArrayConfig.SHARE_LEVELS.length; i++) {
    //             if (CommsArray.CONFIG.SHARE_LEVEL == CommsArrayConfig.SHARE_LEVELS[i]) {
    //                 share_level = i;
    //             }
    //         }
    //     switch(share_level) {
    //         case 2: {
    //             add(ctx, player, shareTo);
    //         }
    //         // Faction
    //         // case 1: {
    //         //     List<User> factionMates = FabricFactionsCompat.getFactionMates(ctx.getSource().getPlayer().getUuid());
    //         //     if (!factionMates.contains(FabricFactionsCompat.getUser(shareTo.getUuid()))) {
    //         //         ctx.getSource().sendFeedback(() -> LocalizedMessage.builder("command.commsarray.share.faction.fail").addPlaceholder("playername", shareTo.getName()).build(), false);
    //         //         return 0;
    //         //     }
    //         //     add(ctx, player, shareTo);
    //         // }
    //         // Disabled
    //         default: {
    //             ctx.getSource().sendFeedback(() -> LocalizedMessage.localized("command.commsarray.share.disabled"), false);
    //             return 0;
    //         }
    //     }
    // }

    private static int add(CommandContext<ServerCommandSource> ctx, ServerPlayerEntity player,
            ServerPlayerEntity other) {
        CommTracker.COMM_TRACKER.get(player).learn(other.getUuid());
        CommTracker.COMM_TRACKER.get(other).learn(player.getUuid());
        ctx.getSource().sendFeedback(() -> LocalizedMessage.builder("command.commsarray.contacts.added")
                .addPlaceholder("player1", other.getDisplayName())
                .addPlaceholder("player2", player.getDisplayName())
                .build(),
                true);
        return 1;
    }

    private static int forget(CommandContext<ServerCommandSource> ctx, ServerPlayerEntity player,
            ServerPlayerEntity other) {
        CommTracker.COMM_TRACKER.get(player).forget(other.getUuid());
        CommTracker.COMM_TRACKER.get(other).forget(player.getUuid());
        ctx.getSource().sendFeedback(() -> LocalizedMessage.builder("command.commsarray.contacts.removed")
                .addPlaceholder("player1", other.getDisplayName())
                .addPlaceholder("player2", player.getDisplayName())
                .build(),
                true);
        return 1;
    }

    @SuppressWarnings("unused")
    private static int forgetAll(CommandContext<ServerCommandSource> ctx) {
        // Implement this later. I don't have an idea of how to do this atm.
        return 0;
    }

    @SuppressWarnings("unused")
    private static int test(CommandContext<ServerCommandSource> ctx) {
        ServerPlayerEntity player = ctx.getSource().getPlayer();
        ctx.getSource().sendFeedback(() -> Text.literal(player.getNameForScoreboard()), false);
        return 1;
    }

    private static int funnyKillDanteSecret(CommandContext<ServerCommandSource> ctx) {
        ctx.getSource().sendFeedback(() -> LocalizedMessage.localized("command.commsarray.secret.killdante"), false);
        return 0;
    }

    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("contacts")
                    .executes(ctx -> get(ctx, ctx.getSource().getPlayer(), true))
                    // .then(CommandManager.argument("contact", EntityArgumentType.player())
                    //         .then(CommandManager.argument("shareTo", EntityArgumentType.player()))
                    //         .executes(ctx -> share(ctx, EntityArgumentType.getPlayer(ctx, "contact"),
                    //                 EntityArgumentType.getPlayer(ctx, "shareTo"))))
                    .then(CommandManager.argument("player", EntityArgumentType.player())
                            .requires(source -> source.hasPermissionLevel(2))
                            .executes(ctx -> get(ctx, EntityArgumentType.getPlayer(ctx, "player"), true)))
                    .then(CommandManager.literal("add")
                            .requires(source -> source.hasPermissionLevel(2))
                            .then(CommandManager.argument("player", EntityArgumentType.player())
                                    .executes(ctx -> add(ctx, ctx.getSource().getPlayer(),
                                            EntityArgumentType.getPlayer(ctx, "player")))
                                    .then(CommandManager.argument("other", EntityArgumentType.player())
                                            .executes(ctx -> add(ctx, EntityArgumentType.getPlayer(ctx, "player"),
                                                    EntityArgumentType.getPlayer(ctx, "other"))))))
                    .then(CommandManager.literal("remove")
                            .requires(source -> source.hasPermissionLevel(4))
                            .then(CommandManager.argument("player", EntityArgumentType.player())
                                    .then(CommandManager.argument("other", EntityArgumentType.player())
                                            .executes(ctx -> forget(ctx, EntityArgumentType.getPlayer(ctx, "player"),
                                                    EntityArgumentType.getPlayer(ctx, "other")))))
            // .then(CommandManager.literal("all")
            // .executes(ctx -> forgetAll(ctx)))
            ));
        });

        // CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess,
        // environment) -> {
        // dispatcher.register(CommandManager.literal("comms:test")
        // // .then(CommandManager.argument("argument1", IntegerArgumentType.integer())
        // .executes(ctx -> test(ctx)));
        // });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("killdante")
                    .executes(ctx -> funnyKillDanteSecret(ctx)));
        });
    }
}
