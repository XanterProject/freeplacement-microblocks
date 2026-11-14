package ddd.freeplacement;

import net.minecraft.core.Direction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.zeith.multipart.init.PartRegistries;
import org.zeith.multipart.microblocks.api.MicroblockType;
import org.zeith.multipart.microblocks.init.MicroblockTypesHM;

@Mod(FreePlacement.MOD_ID)
public class FreePlacement
{
	public static final String MOD_ID = "freeplacement";
	public static final Logger LOG = LoggerFactory.getLogger("FreePlacement");

	public FreePlacement(IEventBus modBus, ModContainer container)
	{
		boolean client = FMLEnvironment.dist.isClient();
		if(client)
		{
			// The client picks the placement method; the server has no setting of its own.
			container.registerConfig(ModConfig.Type.CLIENT, FreePlacementConfig.SPEC);
			NeoForge.EVENT_BUS.addListener(ClientPlacementSync::onRightClickBlock);
		}
		modBus.addListener(this::registerPlacements);
		modBus.addListener(this::registerPayloads);
		modBus.addListener((FMLCommonSetupEvent e) -> verifyMixins(e, client));
		NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> FreePlacementSync.forget(e.getEntity().getUUID()));
	}

	private void registerPayloads(RegisterPayloadHandlersEvent event)
	{
		event.registrar("1").playToServer(PlacementModePayload.TYPE, PlacementModePayload.STREAM_CODEC,
				FreePlacementSync::handle);
	}

	private void registerPlacements(RegisterEvent event)
	{
		event.register(PartRegistries.Keys.PART_PLACEMENT, helper ->
		{
			int n = 0;
			for(Direction.Axis axis : Direction.Axis.values())
				for(int u = 0; u < FreePillarPlacement.GRID; u++)
					for(int v = 0; v < FreePillarPlacement.GRID; v++)
					{
						helper.register(FreePillarPlacement.id(axis, u, v), FreePillarPlacement.get(axis, u, v));
						n++;
					}
			LOG.info("Registered {} pillar placements", n);
		});
	}

	/** Fail fast (on client and server) if the mixins did not land on the expected HammerMicroblocks build. */
	private void verifyMixins(FMLCommonSetupEvent event, boolean client)
	{
		event.enqueueWork(() ->
		{
			MicroblockType pillar = MicroblockTypesHM.COVER_PILLAR;
			if(!(((Object) pillar) instanceof FreePillarsMarker)
					|| !(((Object) MicroblockTypesHM.COVER) instanceof FreePillarsMarker)
					|| !(pillar.getPlacementGrid() instanceof FreePillarGrid g)
					|| g.widthPx() < 1)
				throw new IllegalStateException("FreePlacement Microblocks: mixins did not apply to HammerMicroblocks; wrong mod version?");
			LOG.info("Mixins verified (cover pillar width = {}/16)", ((FreePillarGrid) pillar.getPlacementGrid()).widthPx());
			LOG.info(client ? "Client config: {}" : "Server: placement method is chosen by each client ({})",
					client ? FreePlacementConfig.describe() : "no server-side setting");
		});
	}
}
