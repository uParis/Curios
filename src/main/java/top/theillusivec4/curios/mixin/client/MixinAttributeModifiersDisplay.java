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

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.api.SlotAttribute;

// Fabric port: tooltip lines of slot modifiers ("+1 Ring Slot"), which NeoForge builds through
// the IAttributeExtension#toComponent override of SlotAttribute.
@Mixin(ItemAttributeModifiers.Display.Default.class)
public class MixinAttributeModifiersDisplay {

  @Inject(method = "apply", at = @At("HEAD"), cancellable = true)
  private void curios$apply(Consumer<Component> consumer, Player player,
                            Holder<Attribute> attribute, AttributeModifier modifier,
                            CallbackInfo ci) {

    if (attribute.value() instanceof SlotAttribute slotAttribute) {
      TooltipFlag flag = Minecraft.getInstance().options.advancedItemTooltips
                         ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL;
      consumer.accept(slotAttribute.toComponent(modifier, flag));
      ci.cancel();
    }
  }
}
