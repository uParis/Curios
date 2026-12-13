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

package top.theillusivec4.curiostest;

import java.util.List;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.data.advancements.AdvancementProvider;
import top.theillusivec4.curiostest.data.CuriosGenerator;
import top.theillusivec4.curiostest.data.CuriosTestProvider;

// Fabric port: the data generation of the original test mod (NeoForge GatherDataEvent).
public class CuriosTestDataGenerator implements DataGeneratorEntrypoint {

  @Override
  public void onInitializeDataGenerator(FabricDataGenerator generator) {
    FabricDataGenerator.Pack pack = generator.createPack();
    pack.addProvider((FabricDataGenerator.Pack.RegistryDependentFactory<AdvancementProvider>)
                         (output, registries) -> new AdvancementProvider(output, registries,
                                                                         List.of(
                                                                             new CuriosGenerator())));
    pack.addProvider(
        (FabricDataGenerator.Pack.RegistryDependentFactory<CuriosTestProvider>)
            (output, registries) -> new CuriosTestProvider(CuriosTest.MODID, output,
                                                           registries));
  }
}
