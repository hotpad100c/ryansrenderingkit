package ml.mypals.ryansrenderingkit.era.gl.mixin;

import com.mojang.blaze3d.vertex.*;
import org.spongepowered.asm.mixin.Mixin;
import ml.mypals.ryansrenderingkit.era.gl.MeshDataExt;
@Mixin(MeshData.SortState.class)
public abstract class SortStateMixin implements MeshDataExt.BufferBuilderSortableExt {
}