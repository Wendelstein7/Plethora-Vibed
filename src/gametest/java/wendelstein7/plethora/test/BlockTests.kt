package wendelstein7.plethora.test

import com.google.gson.JsonParser
import wendelstein7.plethora.Plethora
import wendelstein7.plethora.gameplay.manipulator.ManipulatorBlockEntity
import wendelstein7.plethora.gameplay.registry.Registration.ModBlocks
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.BlockPos
import net.minecraft.core.component.DataComponents
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.util.ProblemReporter
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.RedstoneLampBlock
import net.minecraft.world.level.block.entity.ChestBlockEntity
import net.minecraft.world.level.block.entity.SignBlockEntity
import net.minecraft.world.level.block.entity.SignTextSlot
import net.minecraft.world.level.storage.TagValueInput
import org.objectweb.asm.Type
import org.spongepowered.asm.service.MixinService
import net.minecraft.nbt.CompoundTag

class BlockTests {
  /**
   * Check that all our mixins can be applied, including those to classes which the other tests don't use. The ones of
   * other mods are not our concern: Trinkets has one which can't be loaded on a server, but this is harmless.
   */
  @GameTest
  fun mixins(helper: GameTestHelper) = with(helper) {
    val config = Plethora::class.java.getResourceAsStream("/plethora.mixins.json")!!.reader().use(JsonParser::parseReader).asJsonObject
    for (name in config["mixins"].asJsonArray) {
      val mixin = MixinService.getService().bytecodeProvider.getClassNode("${config["package"].asString}.${name.asString}", false)
      val targets = mixin.invisibleAnnotations.single { it.desc == "Lorg/spongepowered/asm/mixin/Mixin;" }.values[1] as List<*>
      for (target in targets) Class.forName((target as Type).className, false, Plethora::class.java.classLoader)
    }
    succeed()
  }

  @GameTest(maxTicks = 200)
  fun manipulatorScanner(helper: GameTestHelper) = with(helper) {
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, ModItems.SCANNER_MODULE)
    setBlock(BlockPos(2, 2, 2), Blocks.DIAMOND_ORE)
    setBlock(BlockPos(2, 1, 4), Blocks.FURNACE)

    succeedAfter(placeComputer(COMPUTER, """
      local p = peripheral.find("manipulator")
      expect(p.hasModule("plethora:scanner"), true, "hasModule")
      expect(p.hasModule("plethora:sensor"), false, "hasModule(sensor)")
      expect(#p.listModules(), 1, "listModules")

      local ore
      for _, block in pairs(p.scan()) do
        if block.x == 0 and block.y == 1 and block.z == 0 then ore = block end
      end
      expect(ore and ore.name, "minecraft:diamond_ore", "scan")

      local meta = p.getBlockMeta(0, 0, 2)
      expect(meta.name, "minecraft:furnace", "name")
      expect(meta.state.facing, "north", "state.facing")
      expect(meta.state.lit, false, "state.lit")
      expect(meta.hardness, 3.5, "hardness")
      expect(meta.translationKey, "block.minecraft.furnace", "translationKey")
    """))
  }

  @GameTest(maxTicks = 200)
  fun manipulatorSensor(helper: GameTestHelper) = with(helper) {
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, ModItems.SENSOR_MODULE)
    val sheep = spawnWithNoFreeWill(EntityTypes.SHEEP, BlockPos(2, 1, 5))
    val item = spawnItem(Items.APPLE, BlockPos(5, 1, 2))

    succeedAfter(placeComputer(COMPUTER, """
      local p = peripheral.find("manipulator")
      local found
      for _, entity in pairs(p.sense()) do
        if entity.id == "${sheep.uuid}" then found = entity end
      end
      expect(found and found.name, "Sheep", "sense")
      expect(found.key, "minecraft:sheep", "key")

      local meta = p.getMetaByID("${sheep.uuid}")
      expect(meta.woolColour, "white", "woolColour")
      expect(meta.isAlive, true, "isAlive")
      expect(meta.maxHealth, 8, "maxHealth")

      local item = p.getMetaByID("${item.uuid}")
      expect(item.item.name, "minecraft:apple", "item.name")
      expect(item.item.hunger, 4, "item.hunger")
      if math.abs(item.item.saturation - 0.3) > 0.001 then error("saturation: " .. item.item.saturation) end
    """))
  }

  /** Every module can be used at once in a Mark II. */
  @GameTest(maxTicks = 200)
  fun manipulatorAllModules(helper: GameTestHelper) = with(helper) {
    placeManipulator(
      MANIPULATOR, ModBlocks.MANIPULATOR_MARK_2,
      ModItems.SCANNER_MODULE, ModItems.SENSOR_MODULE, ModItems.INTROSPECTION_MODULE, ModItems.KINETIC_MODULE,
      ModItems.LASER_MODULE
    )

    succeedAfter(placeComputer(COMPUTER, """
      local p = peripheral.find("manipulator")
      expect(#p.listModules(), 5, "listModules")
      for _, name in pairs { "scan", "sense", "fire", "getBlockMeta", "getMetaByID", "getMetaByName", "getDocs", "filterModules" } do
        expect(type(p[name]), "function", name)
      end
      expect(type(p.getDocs("scan")), "string", "docs")
    """))
  }

  /** Modules, their data and the owner are kept when the manipulator is saved and loaded. */
  @GameTest
  fun manipulatorSavesModules(helper: GameTestHelper) = with(helper) {
    val be = placeManipulator(
      MANIPULATOR, ModBlocks.MANIPULATOR_MARK_2, ModItems.SCANNER_MODULE, ModItems.LASER_MODULE
    )
    val module = Identifier.parse("plethora:glasses")
    be.getModuleData(module).putInt("id", 123)
    be.markModuleDataDirty()

    val registries = level.registryAccess()
    val saved = be.saveWithFullMetadata(registries)
    val loaded = ManipulatorBlockEntity(be.type, be.blockPos, be.blockState, be.manipulatorType)
    loaded.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, registries, saved))

    check(loaded.getStack(0).item === ModItems.SCANNER_MODULE, "First module was not saved")
    check(loaded.getStack(1).item === ModItems.LASER_MODULE, "Second module was not saved")
    checkEquals(OWNER.id, loaded.owningProfile?.id, "Owner")
    checkEquals(123, loaded.getModuleData(module).getIntOr("id", 0), "Module data")
    succeed()
  }

  @GameTest
  fun manipulatorDropsModules(helper: GameTestHelper) = with(helper) {
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_2, ModItems.SCANNER_MODULE, ModItems.LASER_MODULE)
    level.destroyBlock(absolutePos(MANIPULATOR), true)

    succeedWhen {
      assertItemEntityCountIs(ModItems.SCANNER_MODULE, MANIPULATOR, 3.0, 1)
      assertItemEntityCountIs(ModItems.LASER_MODULE, MANIPULATOR, 3.0, 1)
      assertItemEntityCountIs(ModItems.MANIPULATOR_MARK_2, MANIPULATOR, 3.0, 1)
    }
  }

  @GameTest(maxTicks = 200)
  fun redstoneIntegrator(helper: GameTestHelper) = with(helper) {
    setBlock(MANIPULATOR, ModBlocks.REDSTONE_INTEGRATOR)
    setBlock(BlockPos(2, 1, 3), Blocks.REDSTONE_LAMP)
    setBlock(BlockPos(2, 1, 1), Blocks.REDSTONE_BLOCK)

    succeedAfter(placeComputer(COMPUTER, """
      sleep(0.2)
      local p = peripheral.find("redstone_integrator")
      expect(p.getInput("north"), true, "getInput(north)")
      expect(p.getAnalogInput("north"), 15, "getAnalogInput(north)")
      expect(p.getInput("up"), false, "getInput(up)")
      p.setAnalogOutput("south", 7)
      expect(p.getAnalogOutput("south"), 7, "getAnalogOutput(south)")
      expect(p.getOutput("south"), true, "getOutput(south)")
    """)) {
      assertBlockProperty(BlockPos(2, 1, 3), RedstoneLampBlock.LIT, true)
    }
  }

  @GameTest(maxTicks = 200)
  fun genericPeripherals(helper: GameTestHelper) = with(helper) {
    val sign = BlockPos(1, 1, 3)
    setBlock(sign, Blocks.OAK_SIGN)
    setBlock(BlockPos(2, 1, 2), Blocks.FURNACE)
    setBlock(BlockPos(1, 1, 1), Blocks.BREWING_STAND)

    succeedAfter(placeComputer(COMPUTER, """
      local sign, furnace, stand = peripheral.find("minecraft:oak_sign") or peripheral.find("minecraft:sign"),
        peripheral.find("minecraft:furnace"), peripheral.find("minecraft:brewing_stand")
      sign.setSignText("a", "b", "", "d", "e")
      local text = sign.getSignText()
      expect(text[1], "a", "line 1")
      expect(text[4], "d", "line 4")
      expect(text[5], "e", "line 5")
      expect(furnace.getRemainingBurnTime(), 0, "getRemainingBurnTime")
      expect(furnace.getBurnTime(), 0, "getBurnTime")
      expect(furnace.getCookTime(), 0, "getCookTime")
      expect(stand.getBrewTime(), 0, "getBrewTime")
    """)) {
      val text = getBlockEntity(sign, SignBlockEntity::class.java)
      checkEquals("a", text.getText(SignTextSlot.FRONT).getMessages(false)[0].string, "Front of the sign")
      checkEquals("e", text.getText(SignTextSlot.BACK).getMessages(false)[0].string, "Back of the sign")
    }
  }

  /** The text of a sign can be written back without changing it, also if it has accents or colours. */
  @GameTest(maxTicks = 200)
  fun signText(helper: GameTestHelper) = with(helper) {
    val sign = COMPUTER.above()
    val lines = listOf("caf\u00e9", "\u00a7cred", "\u20ac 5", "\ud83d\udc22", "plain")
    setBlock(sign, Blocks.OAK_SIGN)
    placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, ModItems.SCANNER_MODULE)
    val text = getBlockEntity(sign, SignBlockEntity::class.java)
    fun line(i: Int) = text.getText(if (i < 4) SignTextSlot.FRONT else SignTextSlot.BACK).getMessages(false)[i % 4].string

    val offset = sign.subtract(MANIPULATOR)
    succeedAfter(placeComputer(COMPUTER, """
      local sign, scanner = peripheral.wrap("top"), peripheral.find("manipulator")
      sign.setSignText("caf\195\169", "\194\167cred", "\226\130\172 5", "\240\159\144\162", "plain")
      local text = sign.getSignText()
      expect(#text, 8, "lines")
      expect(text[1], "caf\195\169", "line 1")
      expect(text[5], "plain", "line 5")
      expect(text[8], "", "line 8")
      local meta = scanner.getBlockMeta(${offset.x}, ${offset.y}, ${offset.z}).lines
      for i = 1, 8 do expect(meta[i], text[i], "metadata of line " .. i) end
      sign.setSignText()
      expect(sign.getSignText()[1], "", "empty line 1")
      sign.setSignText(table.unpack(text))
    """)) {
      lines.forEachIndexed { i, expected -> checkEquals(expected, line(i), "Line ${i + 1}") }
    }
  }

  /** Items in a chest have Plethora's metadata, as well as CC's. */
  @GameTest(maxTicks = 200)
  fun itemDetails(helper: GameTestHelper) = with(helper) {
    setBlock(MANIPULATOR, Blocks.CHEST)
    val chest = getBlockEntity(MANIPULATOR, ChestBlockEntity::class.java)
    chest.setItem(0, ItemStack(Items.IRON_CHESTPLATE))
    chest.setItem(1, ItemStack(Items.GOLDEN_PICKAXE))
    chest.setItem(2, ItemStack(Items.LEATHER_BOOTS).also {
      it.set(DataComponents.CUSTOM_NAME, Component.literal("Boots"))
    })
    chest.setItem(3, ItemStack(ModItems.NEURAL_INTERFACE))
    chest.setItem(4, ItemStack(Items.TURTLE_HELMET))
    chest.setItem(5, ItemStack(Items.STICK))

    succeedAfter(placeComputer(COMPUTER, """
      local p = peripheral.find("minecraft:chest")
      local chestplate = p.getItemDetail(1)
      expect(chestplate.material, "iron", "chestplate.material")
      expect(chestplate.armor.armorType, "chest", "chestplate.armorType")
      expect(chestplate.armor.colour, nil, "chestplate.colour")
      expect(chestplate.rawName, "item.minecraft.iron_chestplate", "chestplate.rawName")
      expect(p.getItemDetail(2).material, "gold", "pickaxe.material")
      expect(p.getItemDetail(3).material, "leather", "boots.material")
      expect(p.getItemDetail(3).displayName, "Boots", "boots.displayName")
      expect(p.getItemDetail(3).armor.colour, 10511680, "boots.colour")
      expect(p.getItemDetail(4).computer.family, "advanced", "neural.family")
      expect(p.getItemDetail(5).material, "turtle", "helmet.material")
      expect(p.getItemDetail(6).material, nil, "stick.material")
      expect(p.getItemDetail(6).computer, nil, "stick.computer")
    """))
  }

  /** Saved data can contain anything, which should not make the chunk (or world) impossible to load. */
  @GameTest
  fun manipulatorInvalidData(helper: GameTestHelper) = with(helper) {
    val be = placeManipulator(MANIPULATOR, ModBlocks.MANIPULATOR_MARK_1, ModItems.SCANNER_MODULE)
    val module = Identifier.parse("plethora:glasses")
    be.getModuleData(module).putInt("id", 123)
    be.markModuleDataDirty()

    val registries = level.registryAccess()
    val saved = be.saveWithFullMetadata(registries)
    val key = saved.keySet().first { key -> saved.getCompound(key).map { it.contains("plethora:glasses") }.orElse(false) }
    saved.getCompoundOrEmpty(key).put("Not an ID!", CompoundTag())
    val loaded = ManipulatorBlockEntity(be.type, be.blockPos, be.blockState, be.manipulatorType)
    loaded.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, registries, saved))
    check(loaded.getStack(0).item === ModItems.SCANNER_MODULE, "Module was not loaded")
    checkEquals(123, loaded.getModuleData(module).getIntOr("id", 0), "Module data")
    succeed()
  }

  companion object {
    private val MANIPULATOR = BlockPos(2, 1, 2)
    private val COMPUTER = BlockPos(1, 1, 2)
  }
}
