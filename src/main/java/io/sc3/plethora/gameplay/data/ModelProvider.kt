package io.sc3.plethora.gameplay.data

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider
import net.minecraft.world.level.block.Block
import net.minecraft.data.models.BlockModelGenerators
import net.minecraft.data.models.blockstates.Variant
import net.minecraft.data.models.blockstates.PropertyDispatch
import net.minecraft.data.models.ItemModelGenerators
import net.minecraft.data.models.model.ModelTemplate
import net.minecraft.data.models.ModelProvider
import net.minecraft.data.models.model.TextureMapping
import net.minecraft.data.models.blockstates.VariantProperties
import net.minecraft.data.models.blockstates.MultiVariantGenerator
import net.minecraft.data.models.model.ModelTemplates.FLAT_ITEM
import net.minecraft.data.models.model.TextureSlot.*
import net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING
import net.minecraft.core.Direction
import io.sc3.plethora.Plethora.ModId
import io.sc3.plethora.gameplay.registry.Registration.ModBlocks.*
import io.sc3.plethora.gameplay.registry.Registration.ModItems
import java.util.*

class ModelProvider(out: FabricDataOutput) : FabricModelProvider(out) {
  override fun generateBlockStateModels(gen: BlockModelGenerators) {
    gen.createTrivialCube(REDSTONE_INTEGRATOR)

    registerManipulator(gen, MANIPULATOR_MARK_1, 1)
    registerManipulator(gen, MANIPULATOR_MARK_2, 2)
  }

  override fun generateItemModels(gen: ItemModelGenerators) {
    gen.generateFlatItem(ModItems.GLASSES_MODULE, FLAT_ITEM)
    gen.generateFlatItem(ModItems.INTROSPECTION_MODULE, FLAT_ITEM)
    gen.generateFlatItem(ModItems.KEYBOARD_MODULE, FLAT_ITEM)
    gen.generateFlatItem(ModItems.KINETIC_MODULE, FLAT_ITEM)
    // Laser provided in JSON for custom rotations
    gen.generateFlatItem(ModItems.SCANNER_MODULE, FLAT_ITEM)
    gen.generateFlatItem(ModItems.SENSOR_MODULE, FLAT_ITEM)
    gen.generateFlatItem(ModItems.NEURAL_CONNECTOR, FLAT_ITEM)
    gen.generateFlatItem(ModItems.NEURAL_INTERFACE, FLAT_ITEM)
  }

  private fun registerManipulator(gen: BlockModelGenerators, block: Block, mark: Int) {
    val modelId = manipulatorModel.create(
      block,
      TextureMapping()
        .put(PARTICLE, ModId("block/manipulator_side"))
        .put(BOTTOM, ModId("block/manipulator_bottom"))
        .put(TOP, ModId("block/manipulator_top$mark"))
        .put(SIDE, ModId("block/manipulator_side")),
      gen.modelOutput
    )

    val variants = createDownDefaultFacingVariantMap()

    gen.blockStateOutput.accept(MultiVariantGenerator.multiVariant(
      block,
      Variant.variant().with(VariantProperties.MODEL, modelId)
    ).with(variants))
  }

  private fun createDownDefaultFacingVariantMap(): PropertyDispatch.C1<Direction> =
    PropertyDispatch.property(FACING)
      .select(Direction.DOWN, Variant.variant())
      .select(Direction.UP, Variant.variant()
        .with(VariantProperties.X_ROT, VariantProperties.Rotation.R180))
      .select(Direction.NORTH, Variant.variant()
        .with(VariantProperties.X_ROT, VariantProperties.Rotation.R90)
        .with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
      .select(Direction.SOUTH, Variant.variant()
        .with(VariantProperties.X_ROT, VariantProperties.Rotation.R90))
      .select(Direction.EAST, Variant.variant()
        .with(VariantProperties.X_ROT, VariantProperties.Rotation.R90)
        .with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270))
      .select(Direction.WEST, Variant.variant()
        .with(VariantProperties.X_ROT, VariantProperties.Rotation.R90)
        .with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90))

  companion object {
    val manipulatorModel = ModelTemplate(
      Optional.of(ModId("block/manipulator_base")), Optional.empty(),
      PARTICLE, BOTTOM, TOP, SIDE
    )
  }
}
