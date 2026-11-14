package ddd.freeplacement.mixin;

import ddd.freeplacement.FreePillarGrid;
import ddd.freeplacement.FreePillarsMarker;
import ddd.freeplacement.FreePillarPlacement;
import ddd.freeplacement.FreePillarShapes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.zeith.multipart.api.placement.PartPlacement;
import org.zeith.multipart.microblocks.api.MicroblockData;
import org.zeith.multipart.microblocks.api.grids.MicroblockPlacementGrid;
import org.zeith.multipart.microblocks.contents.microblocks.PillarMicroblockType;

import java.util.List;

@Mixin(value = PillarMicroblockType.class, remap = false)
public abstract class PillarMicroblockTypeMixin implements FreePillarsMarker
{
	/** Half of the cross-section width, in blocks (ctor: width16 / 32). */
	@Shadow
	public double thickness;

	@Unique
	private FreePillarGrid freepillars$grid;

	@Unique
	private int freepillars$widthPx()
	{
		return (int) Math.round(thickness * 32.0);
	}

	@Inject(method = "getPlacementGrid", at = @At("HEAD"), cancellable = true)
	private void freepillars$grid(CallbackInfoReturnable<MicroblockPlacementGrid> cir)
	{
		FreePillarGrid g = freepillars$grid;
		if(g == null)
			freepillars$grid = g = new FreePillarGrid(freepillars$widthPx());
		cir.setReturnValue(g);
	}

	@Inject(method = "getShape", at = @At("HEAD"), cancellable = true)
	private void freepillars$shape(PartPlacement placement, MicroblockData data, CallbackInfoReturnable<VoxelShape> cir)
	{
		if(placement instanceof FreePillarPlacement p)
			cir.setReturnValue(FreePillarShapes.shape(p, freepillars$widthPx()));
	}

	@Inject(method = "getModelStrips", at = @At("HEAD"), cancellable = true)
	private void freepillars$strips(PartPlacement placement, MicroblockData data, CallbackInfoReturnable<List<AABB>> cir)
	{
		if(placement instanceof FreePillarPlacement p)
			cir.setReturnValue(FreePillarShapes.strips(p, freepillars$widthPx()));
	}
}
