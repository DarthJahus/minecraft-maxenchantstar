package net.jahus.maxenchantstar.client;

import net.jahus.maxenchantstar.network.EffectiveMaxLevelsPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client-only. Registers the vanilla CustomPacketPayload
 * {@code nomaxenchant:effective_max_levels} (protocol 1) so a Fabric/Neo/Forge
 * server can push effective max levels.
 * <p>
 * On Forge, {@link ChannelBuilder#payloadChannel()} is the only supported way to
 * hook the shared StreamCodec into the connection (without it the packet is a
 * DiscardedPayload). Wire format stays identical to Fabric/Neo.
 * NoMaxEnchant does not open this channel when this mod is present; it sends
 * through {@link #channel}.
 */
@Mod(MaxEnchantStarClient.MOD_ID)
public class MaxEnchantStarClient {
    public static final String MOD_ID = "maxenchantstar";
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
