package ru.yourname.mish_kong01visuals.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.yourname.mish_kong01visuals.client.Misha_kong01visualsClient;

@Mixin(ClientPlayNetworkHandler.class)
public class PlayerShieldMixin {

    @Inject(method = "onPlaySound", at = @At("HEAD"))
    private void onPlaySound(PlaySoundS2CPacket packet, CallbackInfo ci) {
        if (packet.getSound().getIdAsString().contains("shield.break")) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world != null && client.player != null) {
                for (PlayerEntity player : client.world.getPlayers()) {
                    if (player != client.player && player.squaredDistanceTo(packet.getX(), packet.getY(), packet.getZ()) < 9.0) {
                        Misha_kong01visualsClient.onEnemyShieldBroken(player);
                    }
                }
            }
        }
    }
}
