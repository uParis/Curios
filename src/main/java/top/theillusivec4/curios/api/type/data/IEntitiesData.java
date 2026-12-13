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

package top.theillusivec4.curios.api.type.data;

import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.ApiStatus;
import top.theillusivec4.curios.api.CuriosSlotTypes;
import top.theillusivec4.curios.api.internal.CuriosServices;

/**
 * Used in data generation to represent the entities data
 */
public interface IEntitiesData {

  IEntitiesData replace(boolean replace);

  IEntitiesData addPlayer();

  IEntitiesData addEntities(EntityType<?>... entityTypes);

  IEntitiesData addEntities(TagKey<EntityType<?>>... entityTag);

  IEntitiesData addAllPresetSlots();

  IEntitiesData addAllPresetSlotsExcept(CuriosSlotTypes.Preset... presets);

  IEntitiesData addPresetSlots(CuriosSlotTypes.Preset... preset);

  IEntitiesData addSlots(String... slots);

  IEntitiesData addSlots(boolean create, ISlotData... slotData);

  IEntitiesData addSlots(ISlotData... slotData);

  IEntitiesData addCondition(ResourceCondition condition);

  @ApiStatus.Internal
  IEntitiesData.Entry build();

  @Deprecated(forRemoval = true)
  JsonObject serialize(HolderLookup.Provider provider);

  interface Entry {

    Codec<IEntitiesData.Entry> CODEC = CuriosServices.CODECS.entitiesDataEntryCodec();

    boolean replace();

    List<Either<TagKey<EntityType<?>>, ResourceKey<EntityType<?>>>> entities();

    List<Either<String, IEntitySlotEntry>> slots();

    List<ResourceCondition> conditions();
  }

  interface IEntitySlotEntry {

    boolean create();

    ISlotData.Entry slot();
  }
}
