package wendelstein7.plethora.gameplay.data

import wendelstein7.plethora.Plethora.ModId
import wendelstein7.plethora.gameplay.registry.Registration.ModBlocks.*
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.minecraft.client.data.models.BlockModelGenerators
import net.minecraft.client.data.models.BlockModelGenerators.*
import net.minecraft.client.data.models.ItemModelGenerators
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator
import net.minecraft.client.data.models.blockstates.PropertyDispatch
import net.minecraft.client.data.models.model.ItemModelUtils
import net.minecraft.client.data.models.model.ModelTemplate
import net.minecraft.client.data.models.model.ModelTemplates.FLAT_ITEM
import net.minecraft.client.data.models.model.TextureMapping
import net.minecraft.client.data.models.model.TextureSlot.*
import net.minecraft.client.resources.model.sprite.Material
import net.minecraft.core.Direction
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING
import java.util.*

class ModelProvider(out: FabricPackOutput) : FabricModelProvider(out) {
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
    gen.generateFlatItem(ModItems.SCANNER_MODULE, FLAT_ITEM)
    gen.generateFlatItem(ModItems.SENSOR_MODULE, FLAT_ITEM)
    gen.generateFlatItem(ModItems.NEURAL_CONNECTOR, FLAT_ITEM)
    gen.generateFlatItem(ModItems.NEURAL_INTERFACE, FLAT_ITEM)

    // Laser model provided in JSON for custom rotations
    gen.itemModelOutput.accept(ModItems.LASER_MODULE, ItemModelUtils.plainModel(ModId("item/module_laser")))
  }

  private fun registerManipulator(gen: BlockModelGenerators, block: Block, mark: Int) {
    val model = manipulatorModel.create(
      block,
      TextureMapping()
        .put(PARTICLE, Material(ModId("block/manipulator_side")))
        .put(BOTTOM, Material(ModId("block/manipulator_bottom")))
        .put(TOP, Material(ModId("block/manipulator_top$mark")))
        .put(SIDE, Material(ModId("block/manipulator_side"))),
      gen.modelOutput
    )

    gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, plainVariant(model)).with(downFacing))
  }

  companion object {
    /** The rotations for a block which faces downwards by default. */
    private val downFacing = PropertyDispatch.modify(FACING)
      .select(Direction.DOWN, NOP)
      .select(Direction.UP, X_ROT_180)
      .select(Direction.NORTH, X_ROT_90.then(Y_ROT_180))
      .select(Direction.SOUTH, X_ROT_90)
      .select(Direction.EAST, X_ROT_90.then(Y_ROT_270))
      .select(Direction.WEST, X_ROT_90.then(Y_ROT_90))

    private val manipulatorModel = ModelTemplate(
      Optional.of(ModId("block/manipulator_base")), Optional.empty(),
      PARTICLE, BOTTOM, TOP, SIDE
    )
  }
}
