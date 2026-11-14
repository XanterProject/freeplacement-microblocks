package ddd.freeplacement;

import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Who decides how a pillar click is placed: the CLIENT.
 * <ul>
 *   <li>Client side (preview): decision from the local client config.</li>
 *   <li>Server side (real placement): the value the player's client sent in {@link PlacementModePayload}
 *       right before the click. If none has arrived (should not happen with the mod on the client),
 *       the stock rule applies: free only while crouching.</li>
 * </ul>
 */
public final class FreePlacementSync
{
	private static final Map<UUID, Boolean> MODES = new ConcurrentHashMap<>();

	private FreePlacementSync() {}

	/** Decision for this click; safe to call on both sides. */
	public static boolean isFree(Player player)
	{
		if(player.level().isClientSide())
			return FreePlacementConfig.useFree(player.isShiftKeyDown());

		Boolean chosen = MODES.get(player.getUUID());
		return chosen != null ? chosen : player.isShiftKeyDown();
	}

	/** Server-side packet handler (runs on the main thread). */
	public static void handle(PlacementModePayload payload, IPayloadContext context)
	{
		MODES.put(context.player().getUUID(), payload.free());
	}

	public static void forget(UUID player)
	{
		MODES.remove(player);
	}
}
