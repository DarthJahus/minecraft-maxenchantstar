package net.jahus.maxenchantstar.client;

import net.jahus.maxenchantstar.network.EffectiveMaxLevelsPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client-only. Same vanilla payload as Fabric: {@code nomaxenchant:effective_max_levels}.
 * When NoMaxEnchant is installed it registers the codec (so it can send) and leaves the
 * client handler to us.
 */
@Mod(MaxEnchantStarClient.MOD_ID)
public class MaxEnchantStarClient {
    public static final String MOD_ID = "maxenchantstar";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public MaxEnchantStarClient(IEventBus modBus) {
        modBus.addListener(MaxEnchantStarClient::registerPayload);
        modBus.addListener(MaxEnchantStarClient::registerClientHandler);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> ClientNetworking.reset());
    }

    private static void registerPayload(RegisterPayloadHandlersEvent event) {
        if (ModList.get().getModContainerById("nomaxenchant").isPresent()) {
            return;
        }
        event.registrar("1").optional().playToClient(
                EffectiveMaxLevelsPayload.ID,
                EffectiveMaxLevelsPayload.CODEC
        );
    }

    /**
     * Raw types on purpose: when NoMaxEnchant is installed it owns the codec, so the payload
     * we receive is NoMaxEnchant's record, not ours. A handler typed on our own class would
     * throw a ClassCastException, so we take any payload and read it in ClientNetworking.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerClientHandler(RegisterClientPayloadHandlersEvent event) {
        try {
            event.register((CustomPacketPayload.Type) EffectiveMaxLevelsPayload.ID, (payload, context) ->
                    ClientNetworking.acceptAnyPayload((CustomPacketPayload) payload));
        } catch (RuntimeException alreadyRegistered) {
            LOGGER.info("effective_max_levels client handler already registered; NoMaxEnchant will forward the packet");
        }
    }
}