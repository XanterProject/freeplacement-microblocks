package ddd.freeplacement;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/** Cached shapes of a pillar of a given cross-section width placed on a lattice cell. */
public final class FreePillarShapes
{
	private static final int MAX_W = FreePillarPlacement.GRID;
	private static final int SLOTS = 3 * FreePillarPlacement.GRID * FreePillarPlacement.GRID * (MAX_W + 1);
	private static final AABB[] BOXES = new AABB[SLOTS];
	private static final VoxelShape[] SHAPES = new VoxelShape[SLOTS];
	private static final List<?>[] STRIPS = new List<?>[SLOTS];

	private FreePillarShapes() {}

	private static int slot(FreePillarPlacement p, int widthPx)
	{
		return FreePillarPlacement.index(p.axis, p.u, p.v) * (MAX_W + 1) + widthPx;
	}

	public static AABB box(FreePillarPlacement p, int widthPx)
	{
		int i = slot(p, widthPx);
		AABB b = BOXES[i];
		if(b == null)
		{
			double s = 1.0 / FreePillarPlacement.GRID;
			double[] min = new double[3], max = new double[3];
			int ai = p.axis.ordinal();
			int[] perp = FreePillarPlacement.perpendicular(ai);
			min[ai] = 0;
			max[ai] = 1;
			min[perp[0]] = p.u * s;
			max[perp[0]] = (p.u + widthPx) * s;
			min[perp[1]] = p.v * s;
			max[perp[1]] = (p.v + widthPx) * s;
			BOXES[i] = b = new AABB(min[0], min[1], min[2], max[0], max[1], max[2]);
		}
		return b;
	}

	public static VoxelShape shape(FreePillarPlacement p, int widthPx)
	{
		int i = slot(p, widthPx);
		VoxelShape s = SHAPES[i];
		if(s == null)
			SHAPES[i] = s = Shapes.create(box(p, widthPx));
		return s;
	}

	@SuppressWarnings("unchecked")
	public static List<AABB> strips(FreePillarPlacement p, int widthPx)
	{
		int i = slot(p, widthPx);
		List<AABB> l = (List<AABB>) STRIPS[i];
		if(l == null)
			STRIPS[i] = l = List.of(box(p, widthPx));
		return l;
	}
}
