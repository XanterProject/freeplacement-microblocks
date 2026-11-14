package ddd.freeplacement;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;
import org.zeith.multipart.api.placement.PartPlacement;
import org.zeith.multipart.microblocks.api.grids.PlanarPillarPlacementGrid;

import java.util.List;

/**
 * Per-type replacement of the stock pillar grid. Without sneaking it is exactly the stock grid;
 * while sneaking it picks a 1/16 lattice cell under the cursor and outlines it.
 */
public class FreePillarGrid extends PlanarPillarPlacementGrid
{
	private final int widthPx;

	public FreePillarGrid(int widthPx)
	{
		this.widthPx = widthPx;
	}

	public int widthPx()
	{
		return widthPx;
	}

	private FreePillarPlacement pick(BlockHitResult hit)
	{
		Vec3 l = hit.getLocation().subtract(Vec3.atLowerCornerOf(hit.getBlockPos()));
		return FreePillarCells.pick(hit.getDirection(), l.x, l.y, l.z, widthPx);
	}

	@Override
	public PartPlacement pickPlacement(Player player, BlockHitResult hit, boolean sameBlock)
	{
		if(FreePlacementSync.isFree(player))
			return pick(hit);
		return super.pickPlacement(player, hit, sameBlock);
	}

	/** Outline: the pillar cross-section square on the clicked face (pairs of points = line segments). */
	@Override
	public List<Vector3f> getLinesForRendering(Player player, VoxelShape shape, BlockHitResult hit)
	{
		if(!FreePlacementSync.isFree(player) || shape.isEmpty())
			return super.getLinesForRendering(player, shape, hit);

		FreePillarPlacement p = pick(hit);
		Direction face = hit.getDirection();
		int ai = face.getAxis().ordinal();
		var bb = shape.bounds();
		double plane = switch(face)
		{
			case EAST -> bb.maxX;
			case WEST -> bb.minX;
			case UP -> bb.maxY;
			case DOWN -> bb.minY;
			case SOUTH -> bb.maxZ;
			case NORTH -> bb.minZ;
		};
		int[] perp = FreePillarPlacement.perpendicular(ai);
		float s = 1f / FreePillarPlacement.GRID;
		float u0 = p.u * s, u1 = (p.u + widthPx) * s, v0 = p.v * s, v1 = (p.v + widthPx) * s;
		float[][] corners = { { u0, v0 }, { u1, v0 }, { u1, v1 }, { u0, v1 } };
		Vector3f[] pts = new Vector3f[8];
		for(int i = 0; i < 4; i++)
		{
			pts[i * 2] = vec(ai, perp, (float) plane, corners[i]);
			pts[i * 2 + 1] = vec(ai, perp, (float) plane, corners[(i + 1) % 4]);
		}
		return List.of(pts);
	}

	private static Vector3f vec(int ai, int[] perp, float plane, float[] uv)
	{
		float[] c = new float[3];
		c[ai] = plane;
		c[perp[0]] = uv[0];
		c[perp[1]] = uv[1];
		return new Vector3f(c[0], c[1], c[2]);
	}
}
