package com.github.red_sky_at_morning.commsarray.component;

import org.ladysnake.cca.api.v3.entity.EntityComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentInitializer;
import net.minecraft.server.network.ServerPlayerEntity;

public class ComponentImpl implements EntityComponentInitializer{

    @Override
    public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
        registry.registerFor(ServerPlayerEntity.class, CommTracker.COMM_TRACKER, (player -> new CommTracker(player)));
    }
}
