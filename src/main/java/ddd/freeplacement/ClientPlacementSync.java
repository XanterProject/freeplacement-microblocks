package ddd.freeplacement;

import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.zeith.multipart.microblocks.contents.items.ItemMicroblock;

/**
 * Client only (registered only on the client dist). The client's {@code RightClickBlock} event fires
 * before the use-item packet is sent, so the mode packet always reaches the server first.
 */
public final class ClientPlacementSync
{
	private ClientPlacementSync() {}

	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event)
	{
		if(!event.getLevel().isClientSide())
			return;
		if(!(event.getItemStack().getItem() instanceof ItemMicroblock))
			return;
		boolean free = FreePlacementConfig.useFree(event.getEntity().isShiftKeyDown());
		PacketDistributor.sendToServer(new PlacementModePayload(free));
	}
}
