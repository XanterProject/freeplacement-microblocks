package ddd.freeplacement;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client -> server: how the client wants its next pillar click placed (true = free 1/16 grid,
 * false = stock centred placement). Sent right before the click's use-item packet.
 */
public record PlacementModePayload(boolean free) implements CustomPacketPayload
{
	public static final Type<PlacementModePayload> TYPE = new Type<>(
			ResourceLocation.fromNamespaceAndPath(FreePlacement.MOD_ID, "placement_mode"));

	public static final StreamCodec<RegistryFriendlyByteBuf, PlacementModePayload> STREAM_CODEC =
			StreamCodec.composite(ByteBufCodecs.BOOL, PlacementModePayload::free, PlacementModePayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
