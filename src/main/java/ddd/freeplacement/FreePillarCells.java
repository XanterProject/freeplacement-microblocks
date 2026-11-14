package ddd.freeplacement;

import net.minecraft.core.Direction;

/** Pure cursor -> cell logic (no world access), so it is easy to reason about and test. */
public final class FreePillarCells
{
	/** A pillar this close (in sixteenths) to a block edge is pulled flush against it. */
	public static final int EDGE_SNAP = 1;

	private FreePillarCells() {}

	/**
	 * @param widthPx cross-section width of the pillar in sixteenths (2, 4, 6, 8, 12, 14, ...)
	 * @param hit     cursor coordinate along one cross-section axis, in blocks (0..1)
	 * @return min-corner cell, 0 .. 16 - widthPx
	 */
	public static int cell(double hit, int widthPx)
	{
		int max = FreePillarPlacement.GRID - widthPx;
		if(max <= 0)
			return 0;
		int c = (int) Math.round(hit * FreePillarPlacement.GRID - widthPx / 2.0);
		// Narrow range (wide pillars) -> little or no snapping, so the centered cell stays reachable.
		int snap = Math.min(EDGE_SNAP, max / 4);
		if(c <= snap)
			c = 0;
		else if(c >= max - snap)
			c = max;
		return Math.max(0, Math.min(max, c));
	}

	/**
	 * @param face    clicked face; its axis is the pillar axis
	 * @param hitX..Z cursor position relative to the clicked block, in blocks
	 */
	public static FreePillarPlacement pick(Direction face, double hitX, double hitY, double hitZ, int widthPx)
	{
		Direction.Axis axis = face.getAxis();
		double[] h = { hitX, hitY, hitZ };
		int[] perp = FreePillarPlacement.perpendicular(axis.ordinal());
		return FreePillarPlacement.get(axis, cell(h[perp[0]], widthPx), cell(h[perp[1]], widthPx));
	}
}
