/*
 * Copyright (c) 2026 uParis (Fabric port of Curios API)
 *
 * This file is part of Curios, a mod made for Minecraft.
 *
 * Curios is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Curios is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Curios.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package top.theillusivec4.curios.mixin.core;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.common.CuriosCommonEvents;

// Fabric port: experience of a block broken by an entity, where NeoForge fires BlockDropsEvent.
// The breaker and tool are kept while the block drops its resources, then the experience the
// block pops is passed through the Curios handler.
@Mixin(Block.class)
public class MixinBlock {

  @Unique
  private static final ThreadLocal<Entity> curios$breaker = new ThreadLocal<>();
  @Unique
  private static final ThreadLocal<ItemStack> curios$tool = new ThreadLocal<>();

  @Inject(
      method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V",
      at = @At("HEAD"))
  private static void curios$startDrops(BlockState state, Level level, BlockPos pos,
                                        BlockEntity blockEntity, Entity breaker, ItemStack tool,
                                        CallbackInfo ci) {
    curios$breaker.set(breaker);
    curios$tool.set(tool);
  }

  @Inject(
      method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V",
      at = @At("RETURN"))
  private static void curios$endDrops(BlockState state, Level level, BlockPos pos,
                                      BlockEntity blockEntity, Entity breaker, ItemStack tool,
                                      CallbackInfo ci) {
    curios$breaker.remove();
    curios$tool.remove();
  }

  @ModifyVariable(method = "popExperience", at = @At("HEAD"), argsOnly = true)
  private int curios$popExperience(int amount, ServerLevel level, BlockPos pos, int original) {
    Entity breaker = curios$breaker.get();

    if (breaker == null) {
      return amount;
    }
    ItemStack tool = curios$tool.get();
    return CuriosCommonEvents.INSTANCE.onBreakBlock(level, breaker,
                                                    tool != null ? tool : ItemStack.EMPTY,
                                                    amount);
  }
}
