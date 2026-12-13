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

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.common.CuriosCommonEvents;

// Fabric port: mending of the equipped curios when a player picks up experience, where NeoForge
// fires PlayerXpEvent.PickupXp.
@Mixin(ExperienceOrb.class)
public class MixinExperienceOrb {

  @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
  private void curios$playerTouch(Player player, CallbackInfo ci) {

    if (player instanceof ServerPlayer && player.takeXpDelay == 0
        && CuriosCommonEvents.INSTANCE.playerXPPickUp(player, (ExperienceOrb) (Object) this)) {
      ci.cancel();
    }
  }
}
