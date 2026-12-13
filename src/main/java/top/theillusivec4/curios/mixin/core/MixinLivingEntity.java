/*
 * Copyright (c) 2018-2024 C4
 * Modified for the Fabric port by uParis, 2026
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

import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.common.CuriosCommonEvents;
import top.theillusivec4.curios.common.capability.CurioInventory;
import top.theillusivec4.curios.mixin.CuriosCommonMixinHooks;

@Mixin(LivingEntity.class)
public class MixinLivingEntity implements CurioInventory.Holder {

  // Fabric port: the Curios inventory of the entity, a NeoForge attachment in the original. It is
  // created on first access and saved under "curios:inventory" only once it exists.
  @Unique
  private static final String CURIOS_INVENTORY_KEY = "curios:inventory";

  @Unique
  @Nullable
  private CurioInventory curios$inventory;

  @Shadow
  protected int lastHurtByPlayerMemoryTime;

  @Override
  public CurioInventory curios$getOrCreateInventory() {

    if (this.curios$inventory == null) {
      this.curios$inventory = new CurioInventory((LivingEntity) (Object) this);
    }
    return this.curios$inventory;
  }

  @Nullable
  @Override
  public CurioInventory curios$getInventory() {
    return this.curios$inventory;
  }

  // NeoForge EntityEvent.EntityConstructing
  @Inject(method = "<init>", at = @At("TAIL"))
  private void curios$init(EntityType<? extends LivingEntity> entityType, Level level,
                           CallbackInfo ci) {
    CuriosCommonEvents.INSTANCE.entityConstructing((LivingEntity) (Object) this);
  }

  @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
  private void curios$save(ValueOutput output, CallbackInfo ci) {

    if (this.curios$inventory != null) {
      this.curios$inventory.serialize(output.child(CURIOS_INVENTORY_KEY));
    }
  }

  @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
  private void curios$load(ValueInput input, CallbackInfo ci) {
    input.child(CURIOS_INVENTORY_KEY)
        .ifPresent(child -> this.curios$getOrCreateInventory().deserialize(child));
  }

  // NeoForge LivingDropsEvent
  @Inject(method = "dropAllDeathLoot", at = @At("TAIL"))
  private void curios$dropAllDeathLoot(ServerLevel level, DamageSource source, CallbackInfo ci) {
    CuriosCommonEvents.INSTANCE.playerDrops((LivingEntity) (Object) this, source,
                                            this.lastHurtByPlayerMemoryTime > 0);
  }

  @SuppressWarnings("ConstantConditions")
  @Inject(at = @At("TAIL"), method = "canFreeze()Z", cancellable = true)
  public void curio$canFreeze(CallbackInfoReturnable<Boolean> cir) {

    if (CuriosCommonMixinHooks.isFreezeImmune((LivingEntity) (Object) this)) {
      cir.setReturnValue(false);
    }
  }
}
