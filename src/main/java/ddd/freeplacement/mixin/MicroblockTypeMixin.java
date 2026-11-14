package ddd.freeplacement.mixin;

import ddd.freeplacement.FreePillarPlacement;
import ddd.freeplacement.FreePillarsMarker;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.zeith.multipart.api.placement.PartPlacement;
import org.zeith.multipart.microblocks.api.MicroblockData;
import org.zeith.multipart.microblocks.api.MicroblockType;
import org.zeith.multipart.microblocks.contents.microblocks.PillarMicroblockType;
import org.zeith.multipart.microblocks.contents.multipart.entity.MicroblockEntity;

@Mixin(value = MicroblockType.class, remap = false)
public abstract class MicroblockTypeMixin implements FreePillarsMarker
{
	/**
	 * Pillars of different axes may cross each other (corners of a stick frame), so an existing pillar
	 * occupies nothing against a new pillar of another axis. Same axis stays blocked by the real shapes.
	 */
	@Inject(method = "getOccupationShapeFor", at = @At("HEAD"), cancellable = true)
	private void freepillars$crossing(PartPlacement placement, MicroblockType otherType, PartPlacement otherPlacement,
									  MicroblockEntity other, MicroblockData data, CallbackInfoReturnable<VoxelShape> cir)
	{
		if((Object) this instanceof PillarMicroblockType
				&& otherType instanceof PillarMicroblockType
				&& placement instanceof FreePillarPlacement a
				&& otherPlacement instanceof FreePillarPlacement b
				&& a.axis != b.axis)
			cir.setReturnValue(Shapes.empty());
	}
}
