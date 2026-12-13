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

package top.theillusivec4.curios.mixin.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.common.CuriosCommonEvents;

// Fabric port: after each entity tick, where NeoForge fires EntityTickEvent.Post.
@Mixin(ClientLevel.class)
public class MixinClientLevel {

  @Inject(
      method = "tickNonPassenger",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V",
          shift = At.Shift.AFTER))
  private void curios$tickNonPassenger(Entity entity, CallbackInfo ci) {
    CuriosCommonEvents.INSTANCE.tick(entity);
  }

  @Inject(
      method = "tickPassenger",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;rideTick()V",
          shift = At.Shift.AFTER))
  private void curios$tickPassenger(Entity vehicle, Entity passenger, CallbackInfo ci) {
    CuriosCommonEvents.INSTANCE.tick(passenger);
  }
}
