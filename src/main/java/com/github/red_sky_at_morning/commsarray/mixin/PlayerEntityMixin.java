package com.github.red_sky_at_morning.commsarray.mixin;

import static com.github.red_sky_at_morning.commsarray.CommsArray.LOGGER;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.red_sky_at_morning.commsarray.CommsArray;
import com.github.red_sky_at_morning.commsarray.component.CommTracker;
import com.github.red_sky_at_morning.commsarray.component.NodeTrackerComponent;
import com.mojang.authlib.GameProfile;

import me.drex.message.api.LocalizedMessage;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

@Mixin(ServerPlayerEntity.class)
public abstract class PlayerEntityMixin extends PlayerEntity {
    public PlayerEntityMixin(World world, GameProfile profile) {
        super(world, profile);
    }

    @Shadow
    public abstract void sendMessage(Text message);

    @Inject(method = "tick", at = @At("TAIL"))
    private void tick(CallbackInfo info) {
        this.updateContacts();
    }

    private void updateContacts() {
        int blockRange = CommsArray.CONFIG.RANGE;
        Box boundingBox = new Box(this.getBlockPos()).expand(blockRange);
        List<ServerPlayerEntity> discoverPlayers = this.getWorld().getEntitiesByClass(ServerPlayerEntity.class,
                boundingBox, e -> (!e.equals(this) && e.isAlive()));

        if (discoverPlayers.isEmpty()) {
            return;
        }
        NodeTrackerComponent commTracker = CommTracker.COMM_TRACKER.get(this);
        discoverPlayers.removeIf(e -> commTracker.getKnown().contains(e.getUuid()));
        if (discoverPlayers.isEmpty()) {
            return;
        }

        for (ServerPlayerEntity player : discoverPlayers) {
            if (commTracker.getKnown().contains(player.getUuid()) || player.getUuid().equals(this.getUuid())) {
                continue;
            }
            LOGGER.info("Players {} and {} discovered each other!", this.getDisplayName().getString(), player.getDisplayName().getString());
            NodeTrackerComponent otherTracker = CommTracker.COMM_TRACKER.get(player);
            commTracker.learn(player.getUuid());
            otherTracker.learn(this.getUuid());
            this.sendMessage(LocalizedMessage.builder("info.commsarray.discoverplayer")
                    .addPlaceholder("playername", player.getDisplayName()).build());
            player.sendMessage(LocalizedMessage.builder("info.commsarray.discoverplayer")
                    .addPlaceholder("playername", this.getDisplayName()).build());
        }
    }
}
