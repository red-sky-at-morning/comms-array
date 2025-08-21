package com.github.red_sky_at_morning.commsarray.component;

import org.ladysnake.cca.api.v3.component.Component;

import net.minecraft.network.message.SignedMessage;

import java.util.ArrayList;
import java.util.UUID;

public interface NodeTrackerComponent extends Component {
    ArrayList<UUID> getKnown();

    void learn(UUID playerId);
    void forget(UUID playerId);

    void broadcast(SignedMessage message);
}