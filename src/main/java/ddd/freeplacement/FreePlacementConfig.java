package ddd.freeplacement;

import ddd.freeplacement.FreePlacementMode.ShiftBehavior;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Per-player (client) configuration, file {@code config/freeplacement-client.toml}.
 * <p>
 * The CLIENT decides how a click is placed: before every pillar click the client computes the
 * free-vs-stock decision from this file and tells the server (see {@link FreePlacementSync}).
 * The server never reads this file and has no setting of its own for it.
 * The registry content (the 768 placements) never depends on the config.
 */
public final class FreePlacementConfig
{
	public static final ModConfigSpec SPEC;

	private static final ModConfigSpec.EnumValue<ShiftBehavior> SHIFT_BEHAVIOR;
	private static final ModConfigSpec.BooleanValue DISABLE_VANILLA;

	static
	{
		ModConfigSpec.Builder b = new ModConfigSpec.Builder();

		SHIFT_BEHAVIOR = b
				.comment(
						"What the crouch (shift) key does when placing a Pillar microblock.",
						"FREE_WHEN_SNEAKING    - crouch places on the free 1/16 grid, no crouch = original centred placement (default).",
						"VANILLA_WHEN_SNEAKING - free 1/16 placement by default, crouch = original centred placement.",
						"Ignored when disableVanillaPlacement is true.",
						"This is your own setting: the server follows your choice for your clicks.")
				.defineEnum("shiftBehavior", ShiftBehavior.FREE_WHEN_SNEAKING);

		DISABLE_VANILLA = b
				.comment(
						"If true the original centred pillar placement is turned off completely for you:",
						"pillars always go onto the free 1/16 grid and the crouch key makes no difference.",
						"Pillars that are already placed are not affected.")
				.define("disableVanillaPlacement", false);

		SPEC = b.build();
	}

	private FreePlacementConfig() {}

	/** Human-readable state for the log. */
	public static String describe()
	{
		try
		{
			return "shiftBehavior=" + SHIFT_BEHAVIOR.get() + ", disableVanillaPlacement=" + DISABLE_VANILLA.get();
		} catch(IllegalStateException notLoaded)
		{
			return "config not loaded yet (defaults in use)";
		}
	}

	/**
	 * CLIENT ONLY. Decision for a click of the local player.
	 *
	 * @return true -> use the free lattice; falls back to the defaults if the config is not loaded yet
	 */
	public static boolean useFree(boolean sneaking)
	{
		ShiftBehavior behavior;
		boolean disableVanilla;
		try
		{
			behavior = SHIFT_BEHAVIOR.get();
			disableVanilla = DISABLE_VANILLA.get();
		} catch(IllegalStateException notLoaded)
		{
			behavior = ShiftBehavior.FREE_WHEN_SNEAKING;
			disableVanilla = false;
		}
		return FreePlacementMode.useFree(sneaking, behavior, disableVanilla);
	}
}
