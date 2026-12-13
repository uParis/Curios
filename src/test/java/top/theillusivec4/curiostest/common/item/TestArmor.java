/*
 * Modified for the Fabric port by uParis, 2026 (see PORTING.md)
 */

package top.theillusivec4.curiostest.common.item;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import top.theillusivec4.curios.CuriosConstants;
import top.theillusivec4.curios.api.CuriosApi;

public class TestArmor extends Item {

  private static final Identifier ARMOR_ID =
      Identifier.fromNamespaceAndPath(CuriosConstants.MOD_ID, "armor");

  public TestArmor(Properties pProperties) {
    super(withSlotModifiers(pProperties.humanoidArmor(ArmorMaterials.GOLD, ArmorType.CHESTPLATE)));
  }

  // Fabric port: the slot modifiers are part of the item attribute modifiers component (an
  // override of the NeoForge Item#getDefaultAttributeModifiers in the original).
  private static Properties withSlotModifiers(Properties properties) {
    ItemAttributeModifiers modifiers = ArmorMaterials.GOLD.createAttributes(ArmorType.CHESTPLATE);
    EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(ArmorType.CHESTPLATE.getSlot());
    modifiers = CuriosApi.withSlotModifier(modifiers, "ring", ARMOR_ID, 1,
                                           AttributeModifier.Operation.ADD_VALUE, group);
    modifiers = CuriosApi.withSlotModifier(modifiers, "necklace", ARMOR_ID, -3,
                                           AttributeModifier.Operation.ADD_VALUE, group);
    return properties.attributes(modifiers);
  }
}
