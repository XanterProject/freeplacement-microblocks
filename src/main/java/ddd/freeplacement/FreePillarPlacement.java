package ddd.freeplacement;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.zeith.multipart.api.placement.PartPlacement;

/**
 * One cell of the 1/16 pillar lattice: a pillar running along {@code axis}, whose cross-section's
 * minimum corner sits at (u, v) sixteenths. (u, v) are the two coordinates perpendicular to the axis,
 * in axis order: X -> (y, z), Y -> (x, z), Z -> (x, y).
 * <p>
 * The pillar's real thickness comes from the microblock type, not from the placement, so the shape
 * here is only the 1/16 "example" cell.
 */
public final class FreePillarPlacement extends PartPlacement
{
	public static final int GRID = 16;

	/** Created eagerly (class init is thread-safe), so every thread sees the same instance per cell. */
	private static final FreePillarPlacement[] ALL = new FreePillarPlacement[3 * GRID * GRID];

	static
	{
		for(Direction.Axis axis : Direction.Axis.values())
			for(int u = 0; u < GRID; u++)
				for(int v = 0; v < GRID; v++)
					ALL[index(axis, u, v)] = new FreePillarPlacement(axis, u, v);
	}

	public final Direction.Axis axis;
	public final int u, v;
	private final VoxelShape shape;

	private FreePillarPlacement(Direction.Axis axis, int u, int v)
	{
		this.axis = axis;
		this.u = u;
		this.v = v;
		double s = 1.0 / GRID;
		double[] min = new double[3], max = new double[3];
		int ai = axis.ordinal();
		int[] perp = perpendicular(ai);
		min[ai] = 0;
		max[ai] = 1;
		min[perp[0]] = u * s;
		max[perp[0]] = (u + 1) * s;
		min[perp[1]] = v * s;
		max[perp[1]] = (v + 1) * s;
		this.shape = Shapes.box(min[0], min[1], min[2], max[0], max[1], max[2]);
	}

	/** Indices (0=x,1=y,2=z) of the two coordinates perpendicular to the axis, in (u, v) order. */
	public static int[] perpendicular(int axisIndex)
	{
		return switch(axisIndex)
		{
			case 0 -> new int[] { 1, 2 };
			case 1 -> new int[] { 0, 2 };
			default -> new int[] { 0, 1 };
		};
	}

	public static int index(Direction.Axis axis, int u, int v)
	{
		return (axis.ordinal() * GRID + u) * GRID + v;
	}

	public static FreePillarPlacement get(Direction.Axis axis, int u, int v)
	{
		if(u < 0 || u >= GRID || v < 0 || v >= GRID)
			throw new IllegalArgumentException("Cell out of range: " + u + "," + v);
		return ALL[index(axis, u, v)];
	}

	public static ResourceLocation id(Direction.Axis axis, int u, int v)
	{
		return ResourceLocation.fromNamespaceAndPath(FreePlacement.MOD_ID,
				"pillar_" + axis.getName() + "_" + u + "_" + v);
	}

	@Override
	public VoxelShape getExampleShape()
	{
		return shape;
	}

	@Override
	public String toString()
	{
		return "FreePillar[" + axis.getName() + "," + u + "," + v + "]";
	}
}
