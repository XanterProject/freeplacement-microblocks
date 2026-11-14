package ddd.freeplacement;

import net.minecraft.core.Direction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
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

	public FreePlacement(IEventBus modBus)
	{
		modBus.addListener(this::registerPlacements);
		modBus.addListener(this::verifyMixins);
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
	private void verifyMixins(FMLCommonSetupEvent event)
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
		});
	}
}
