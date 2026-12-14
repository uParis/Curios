/*
 * Copyright (c) 2018-2020 C4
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
 */

package top.theillusivec4.curiostest;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nonnull;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTabOutput;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.CuriosSlotTypes;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.common.DropRule;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;
import top.theillusivec4.curios.api.extensions.ICurioSlotExtension;
import top.theillusivec4.curios.api.extensions.RegisterCuriosExtensionsEvent;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curiostest.common.CuriosTestRegistry;
import top.theillusivec4.curiostest.ingame.ClickState;

// Fabric port: the common initializer of the test mod (NeoForge @Mod in the original). The client
// part is in CuriosTestClient and the data generation in CuriosTestDataGenerator.
public class CuriosTest implements ModInitializer {

  public static final String MODID = "curiostest";
  public static final Logger LOGGER = LogManager.getLogger();

  @Override
  public void onInitialize() {
    CuriosTestRegistry.init();
    CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
        .register(this::creativeTab);
    this.registerCaps();
    RegisterCuriosExtensionsEvent.EVENT.register(this::registerSlotExtensions);
    CurioAttributeModifierEvent.EVENT.register(this::attributeModifier);
    CuriosSlotTypes.registerPredicate(Identifier.fromNamespaceAndPath(MODID, "test"),
                                     (ctx, stack) -> stack.getItem() == Items.OAK_BOAT);
    // In-game test runs: server state for the mouse click checks (see ClickState).
    ClickState.registerCommand();
  }

  private void registerSlotExtensions(final RegisterCuriosExtensionsEvent evt) {
    evt.registerSlotExtension(new ICurioSlotExtension() {
      @Override
      public ItemStack getDisplayStack(SlotContext slotContext, ItemStack defaultStack) {
        return Items.DIAMOND_AXE.getDefaultInstance();
      }
    }, "test");
  }

  private void registerCaps() {
    CuriosCapability.ITEM.registerForItems((stack, ctx) -> new ICurio() {

      @Override
      public ItemStack getStack() {
        return stack;
      }

      @Override
      public void curioTick(SlotContext slotContext) {
        LivingEntity livingEntity = slotContext.entity();

        if (livingEntity.level() instanceof ServerLevel serverLevel &&
            livingEntity.tickCount % 20 == 0) {
          livingEntity.addEffect(
              new MobEffectInstance(MobEffects.NIGHT_VISION, 300, -1, true, true));
          // Fabric port: vanilla takes a server player (NeoForge takes any living entity).
          stack.hurtAndBreak(1, serverLevel,
                             livingEntity instanceof ServerPlayer serverPlayer ? serverPlayer
                                                                               : null,
                             item -> CuriosApi.broadcastCurioBreakEvent(slotContext));
        }
      }
    }, CuriosTestRegistry.CROWN.get());

    CuriosCapability.ITEM.registerForItems((stack, ctx) -> new ICurio() {

      @Override
      public void curioTick(SlotContext slotContext) {
        LivingEntity livingEntity = slotContext.entity();

        if (!livingEntity.level().isClientSide() && livingEntity.tickCount % 19 == 0) {
          livingEntity.addEffect(new MobEffectInstance(MobEffects.HASTE, 20, 0, true, true));
        }
      }

      @Override
      public ItemStack getStack() {
        return stack;
      }

      @Override
      public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(
          SlotContext slotContext, Identifier id) {
        Multimap<Holder<Attribute>, AttributeModifier> atts = LinkedHashMultimap.create();
        atts.put(Attributes.MOVEMENT_SPEED,
                 new AttributeModifier(
                     Identifier.fromNamespaceAndPath(CuriosTest.MODID, "speed_bonus"), 0.1,
                     AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        atts.put(Attributes.ARMOR,
                 new AttributeModifier(
                     Identifier.fromNamespaceAndPath(CuriosTest.MODID, "armor_bonus"), 2,
                     AttributeModifier.Operation.ADD_VALUE));
        atts.put(Attributes.KNOCKBACK_RESISTANCE,
                 new AttributeModifier(
                     Identifier.fromNamespaceAndPath(CuriosTest.MODID, "knockback_resist"),
                     0.2,
                     AttributeModifier.Operation.ADD_VALUE));
        CuriosApi.addSlotModifier(atts, "ring", id, 1, AttributeModifier.Operation.ADD_VALUE);
        CuriosApi.addSlotModifier(atts, "curio", id, -1, AttributeModifier.Operation.ADD_VALUE);
        return atts;
      }

      @Nonnull
      @Override
      public DropRule getDropRule(SlotContext slotContext, DamageSource source,
                                  boolean recentlyHit) {
        return DropRule.ALWAYS_KEEP;
      }

      @Nonnull
      @Override
      public SoundInfo getEquipSound(SlotContext slotContext) {
        return new SoundInfo(SoundEvents.ARMOR_EQUIP_GOLD.value(), 1.0f, 1.0f);
      }

      @Override
      public boolean canEquipFromUse(SlotContext slot) {
        return true;
      }

      @Override
      public boolean makesPiglinsNeutral(SlotContext slotContext) {
        return true;
      }

      @Override
      public boolean isEnderMask(SlotContext slotContext, EnderMan enderMan) {
        return true;
      }

      @Override
      public int getFortuneLevel(SlotContext slotContext, @Nullable LootContext lootContext) {
        return 3;
      }

      @Override
      public int getLootingLevel(SlotContext slotContext, @Nullable LootContext lootContext) {
        return 3;
      }
    }, CuriosTestRegistry.RING.get());

    CuriosCapability.ITEM.registerForItems((stack, ctx) -> new ICurio() {

      @Override
      public ItemStack getStack() {
        return stack;
      }

      @Override
      public CurioAttributeModifiers getDefaultCurioAttributeModifiers() {
        return CurioAttributeModifiers.builder()
            .addModifier(
                Attributes.ATTACK_DAMAGE,
                new AttributeModifier(
                    Identifier.fromNamespaceAndPath(CuriosTest.MODID, "knuckles"),
                    4,
                    AttributeModifier.Operation.ADD_VALUE)
            )
            .addSlotModifier(
                CuriosSlotTypes.Preset.RING.id(),
                new AttributeModifier(
                    Identifier.fromNamespaceAndPath(CuriosTest.MODID, "knuckles"),
                    2,
                    AttributeModifier.Operation.ADD_VALUE))
            .build();
      }

      @Override
      public int getLootingLevel(SlotContext slotContext, @Nullable LootContext lootContext) {
        return 10;
      }
    }, CuriosTestRegistry.KNUCKLES.get());
  }

  private void attributeModifier(final CurioAttributeModifierEvent evt) {

//    if (evt.getSlotContext().identifier().equals("curio")) {
//      evt.clearModifiers();
//      evt.addModifier(Attributes.MAX_HEALTH,
//          new AttributeModifier(Identifier.withDefaultNamespace("test"), 10.0d,
//              AttributeModifier.Operation.ADD_VALUE));
//      evt.addModifier(SlotAttribute.getOrCreate("ring"),
//          new AttributeModifier(Identifier.withDefaultNamespace("test"), 1.0d,
//              AttributeModifier.Operation.ADD_VALUE));
//    }
  }

  private void creativeTab(final FabricCreativeModeTabOutput output) {
    Collection<ItemLike> items =
        List.of(CuriosTestRegistry.AMULET.get(), CuriosTestRegistry.CROWN.get(),
                CuriosTestRegistry.KNUCKLES.get(), CuriosTestRegistry.RING.get());

    for (ItemLike item : items) {
      output.accept(item);
    }
  }

}
