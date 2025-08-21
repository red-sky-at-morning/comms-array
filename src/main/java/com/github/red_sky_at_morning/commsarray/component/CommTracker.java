package com.github.red_sky_at_morning.commsarray.component;

import static com.github.red_sky_at_morning.commsarray.CommsArray.LOGGER;

import java.util.ArrayList;
import java.util.UUID;

import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;

import com.github.red_sky_at_morning.commsarray.CommsArray;

import eu.pb4.placeholders.api.PlaceholderContext;
import eu.pb4.placeholders.api.Placeholders;
import net.minecraft.network.message.SignedMessage;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.storage.WriteView.ListAppender;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.dynamic.Codecs;

public class CommTracker implements NodeTrackerComponent {
    public static ComponentKey<NodeTrackerComponent> COMM_TRACKER = ComponentRegistry
            .getOrCreate(Identifier.of(CommsArray.MOD_ID, "comm_tracker"), NodeTrackerComponent.class);

    private ServerPlayerEntity self;
    private ArrayList<UUID> knownPlayers;

    public static void init() {
    }

    public CommTracker(ServerPlayerEntity _self) {
        this.self = _self;
        this.knownPlayers = new ArrayList<UUID>();
        LOGGER.info("Created component for {}: {}", self.getUuid(), this.knownPlayers);
    }

    @Override
    public ArrayList<UUID> getKnown() {
        // LOGGER.info("Acknowledging component for {}: {}", self.getUuid(),
        // this.knownPlayers);
        return this.knownPlayers;
    }

    @Override
    public void learn(UUID playerId) {
        if (!knownPlayers.contains(playerId) && playerId != self.getUuid()) {
            this.knownPlayers.add(playerId);
        }
        LOGGER.info("Updated component for {}: {}", self.getUuid(), this.knownPlayers);
    }

    @Override
    public void forget(UUID playerId) {
        while (knownPlayers.contains(playerId)) {
            this.knownPlayers.remove(playerId);
        }
        LOGGER.info("Updated component for {}: {}", self.getUuid(), this.knownPlayers);
    }

    @Override
    public void broadcast(SignedMessage message) {
        MutableText name = MutableText.of(Text.of("<" + this.self.getDisplayName().getString() + "> ").getContent());
        Text formattedMessage = Placeholders.parseText(message.getContent(), PlaceholderContext.of(this.self));
        Text finalMessage = name.append(formattedMessage);
        MinecraftServer server = self.getServer();
        PlayerManager playerManager = server.getPlayerManager();
        for (UUID player : knownPlayers) {
            ServerPlayerEntity playerEntity = playerManager.getPlayer(player);
            if (playerEntity == null) {
                continue;
            }
            playerEntity.sendMessageToClient(finalMessage, false);
        }
        self.sendMessageToClient(finalMessage, false);
    }

    @Override
    public void writeData(WriteView writeView) {
        LOGGER.info("Writing component to tags!");
        ListAppender<String> knownPlayerListView = writeView.getListAppender("known_players", Codecs.NON_EMPTY_STRING);
        for (UUID player : this.knownPlayers) {
            knownPlayerListView.add(player.toString());
        }
    }

    @Override
    public void readData(ReadView readView) {
        LOGGER.info("Reading component from tags!");
        ArrayList<UUID> out = new ArrayList<>();
        ReadView.TypedListReadView<String> knownPlayerListView = readView.getTypedListView("known_players",
                Codecs.NON_EMPTY_STRING);
        for (String player : knownPlayerListView) {
            if (!out.contains(UUID.fromString(player))) {
                out.add(UUID.fromString(player));
            }
        }
        if (out.size() == 0) { // i dont know why it writes to the tag before reading??
            return;
        }
        this.knownPlayers = out;
    }
}