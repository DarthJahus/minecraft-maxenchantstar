package net.jahus.maxenchant.client;

import net.jahus.maxenchant.network.EffectiveMaxLevelsPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client-only. Same payload channel as NoMaxEnchant Forge:
 * {@code nomaxenchant:effective_max_levels}, protocol 1.
 * NoMaxEnchant does not open this channel when this mod is present;
 * it sends through {@link #channel}.
 */
@Mod(MaxEnchantStarClient.MOD_ID)
public class MaxEnchantStarClient {
    public static final String MOD_ID = "maxenchant";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Channel<CustomPacketPayload> channel;

    public MaxEnchantStarClient() {
        try {
            channel = ChannelBuilder
                    .named(Identifier.fromNamespaceAndPath("nomaxenchant", "effective_max_levels"))
                    .networkProtocolVersion(1)
                    .optional()
                    .payloadChannel()
                    .play()
                    .clientbound()
                    .addMain(EffectiveMaxLevelsPayload.ID, EffectiveMaxLevelsPayload.CODEC,
                            (payload, context) -> ClientNetworking.acceptServerLevels(payload.protocolVersion(), payload.maxLevels()))
                    .build();
        } catch (RuntimeException already) {
            LOGGER.info("effective_max_levels channel already open ({})", already.toString());
            try {
                Object value = Class.forName("net.jahus.nomaxenchant.network.ServerNetworking")
                        .getField("channel")
                        .get(null);
                if (value instanceof Channel<?> found) {
                    @SuppressWarnings("unchecked")
                    Channel<CustomPacketPayload> typed = (Channel<CustomPacketPayload>) found;
                    channel = typed;
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(event -> ClientNetworking.reset());
    }
}
