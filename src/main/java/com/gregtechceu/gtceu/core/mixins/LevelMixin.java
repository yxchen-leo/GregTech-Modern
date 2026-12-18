package com.gregtechceu.gtceu.core.mixins;

import com.gregtechceu.gtceu.api.pattern.MultiblockWorldData;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

import com.suried.gtoutils.level.LoadedChunks;
import com.suried.gtoutils.schedule.AsyncLane;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class LevelMixin implements LevelAccessor {

    @Unique
    private static final BlockState gtceu$AIR = Blocks.AIR.defaultBlockState();

    @Shadow
    @Final
    public boolean isClientSide;

    @Shadow
    @Final
    private Thread thread;

    // Vanilla and Lithium keep their main-thread reads. GTO workers may only read an already-loaded chunk.
    @Inject(method = "getBlockEntity", at = @At("HEAD"), cancellable = true)
    private void gtceu$readAsyncBlockEntity(BlockPos pos, CallbackInfoReturnable<BlockEntity> result) {
        if (isClientSide || Thread.currentThread() == thread) return;
        var chunk = LoadedChunks.chunk((Level) (Object) this, pos.getX() >> 4, pos.getZ() >> 4);
        result.setReturnValue(chunk == null ? null : chunk.getBlockEntities().get(pos));
    }

    @Inject(method = "getBlockState", at = @At("HEAD"), cancellable = true)
    private void gtceu$readAsyncBlockState(BlockPos pos, CallbackInfoReturnable<BlockState> result) {
        if (isOutsideBuildHeight(pos)) {
            result.setReturnValue(LoadedChunks.UNLOADED);
            return;
        }
        if (isClientSide || Thread.currentThread() == thread) return;
        var chunk = LoadedChunks.chunk((Level) (Object) this, pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk == null) {
            if (AsyncLane.isWorkerThread()) result.setReturnValue(LoadedChunks.UNLOADED);
            return;
        }
        var section = chunk.getSections()[getSectionIndex(pos.getY())];
        result.setReturnValue(section == null || section.hasOnlyAir() ? gtceu$AIR :
                section.getBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15));
    }

    @Inject(method = "markAndNotifyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlocksDirty(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private void gtceu$updateChunkMultiblocks(BlockPos pos, LevelChunk chunk, BlockState oldState, BlockState newState, int flags, int recursionLeft, CallbackInfo ci) {
        if (((Object) this) instanceof ServerLevel serverLevel) {
            var data = MultiblockWorldData.get(serverLevel);
            if (data != null) {
                var states = data.getControllersInChunk(ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4));
                if (states != null) {
                    var pl = pos.asLong();
                    for (var structure : states) {
                        if (structure.inStructure(pl)) {
                            serverLevel.getServer().executeBlocking(() -> structure.onBlockStateChanged(pos, oldState, newState));
                        }
                    }
                }
            }
        }
    }
}
