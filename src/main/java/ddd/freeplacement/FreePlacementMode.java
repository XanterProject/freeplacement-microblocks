package ddd.freeplacement;

/**
 * Decides whether a pillar click uses the free 1/16 lattice or the stock (centred) placement.
 * Pure logic with no Minecraft dependencies, so it can be tested on its own.
 */
public final class FreePlacementMode
{
	/** What the crouch key does. */
	public enum ShiftBehavior
	{
		/** Default: crouch = free 1/16 placement, no crouch = stock placement. */
		FREE_WHEN_SNEAKING,
		/** Inverted: free placement by default, crouch = stock placement. */
		VANILLA_WHEN_SNEAKING
	}

	private FreePlacementMode() {}

	/**
	 * @param sneaking              the player is crouching
	 * @param behavior              what the crouch key does
	 * @param disableVanillaPillars if true the stock centred placement is never used and the crouch key is ignored
	 * @return true -> free lattice placement, false -> stock placement
	 */
	public static boolean useFree(boolean sneaking, ShiftBehavior behavior, boolean disableVanillaPillars)
	{
		if(disableVanillaPillars)
			return true;
		return behavior == ShiftBehavior.FREE_WHEN_SNEAKING ? sneaking : !sneaking;
	}
}
