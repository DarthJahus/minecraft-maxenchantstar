package net.jahus.maxenchantstar.client;

import net.jahus.maxenchantstar.network.EffectiveMaxLevelsPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class ClientNetworking {

    private static Map<Identifier, Integer> serverMaxLevels = null;

    /**
     * Called by our payload handler, or by NoMaxEnchant (reflection) if that mod
     * registered the payload first.
     */
    public static void acceptServerLevels(int protocolVersion, Map<Identifier, Integer> maxLevels) {
        if (protocolVersion != EffectiveMaxLevelsPayload.EXPECTED_PROTOCOL_VERSION) {
            MaxEnchantStarClient.LOGGER.warn(
                    "Received nomaxenchant:effective_max_levels with unexpected protocol version {} (expected {}); ignoring",
                    protocolVersion, EffectiveMaxLevelsPayload.EXPECTED_PROTOCOL_VERSION);
            serverMaxLevels = null;
            return;
        }
        serverMaxLevels = Collections.unmodifiableMap(new HashMap<>(maxLevels));
    }

    /**
     * Accepts our own payload record or NoMaxEnchant's (same fields, same wire format,
     * different class), without a compile-time dependency on NoMaxEnchant.
     */
    @SuppressWarnings("unchecked")
    public static void acceptAnyPayload(CustomPacketPayload payload) {
        if (payload instanceof EffectiveMaxLevelsPayload own) {
            acceptServerLevels(own.protocolVersion(), own.maxLevels());
            return;
        }
        try {
            Class<?> type = payload.getClass();
            int version = (Integer) type.getMethod("protocolVersion").invoke(payload);
            Map<Identifier, Integer> levels = (Map<Identifier, Integer>) type.getMethod("maxLevels").invoke(payload);
            acceptServerLevels(version, levels);
        } catch (ReflectiveOperationException | ClassCastException e) {
            MaxEnchantStarClient.LOGGER.warn("Could not read effective max levels from {}", payload.getClass().getName(), e);
        }
    }

    public static Integer getServerMaxLevel(Identifier enchantmentId) {
        return serverMaxLevels != null ? serverMaxLevels.get(enchantmentId) : null;
    }

    public static boolean hasServerData() {
        return serverMaxLevels != null;
    }

    public static void reset() {
        serverMaxLevels = null;
    }
}