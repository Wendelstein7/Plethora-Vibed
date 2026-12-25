package wendelstein7.plethora.gameplay.registry;

import dan200.computercraft.api.detail.VanillaDetailRegistries;
import dan200.computercraft.api.peripheral.PeripheralLookup;
import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.turtle.ITurtleUpgrade;
import dan200.computercraft.api.upgrades.UpgradeType;
import dan200.computercraft.shared.computer.inventory.ComputerMenuWithoutInventory;
import dan200.computercraft.shared.network.container.ComputerContainerData;
import wendelstein7.plethora.util.ServerRegistries;
import wendelstein7.plethora.integration.computercraft.InventoryMethodsWrapper;
import wendelstein7.plethora.Plethora;
import wendelstein7.plethora.api.PlethoraEvents;
import wendelstein7.plethora.core.AbstractUpgradeModule;
import wendelstein7.plethora.core.PocketUpgradeModule;
import wendelstein7.plethora.core.TurtleUpgradeModule;
import wendelstein7.plethora.gameplay.BaseBlockEntity;
import wendelstein7.plethora.gameplay.BaseBlockItem;
import wendelstein7.plethora.gameplay.data.recipes.ModRecipeSerializers;
import wendelstein7.plethora.gameplay.manipulator.ManipulatorBlock;
import wendelstein7.plethora.gameplay.manipulator.ManipulatorBlockEntity;
import wendelstein7.plethora.gameplay.manipulator.ManipulatorPeripheral;
import wendelstein7.plethora.gameplay.manipulator.ManipulatorType;
import wendelstein7.plethora.gameplay.modules.glasses.GlassesModuleItem;
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasHandler;
import wendelstein7.plethora.gameplay.modules.introspection.IntrospectionModuleItem;
import wendelstein7.plethora.gameplay.modules.keyboard.KeyboardModuleItem;
import wendelstein7.plethora.gameplay.modules.keyboard.ServerKeyListener;
import wendelstein7.plethora.gameplay.modules.kinetic.KineticModuleItem;
import wendelstein7.plethora.gameplay.modules.kinetic.KineticTurtleUpgrade;
import wendelstein7.plethora.gameplay.modules.laser.LaserEntity;
import wendelstein7.plethora.gameplay.modules.laser.LaserModuleItem;
import wendelstein7.plethora.gameplay.modules.scanner.ScannerModuleItem;
import wendelstein7.plethora.gameplay.modules.sensor.SensorModuleItem;
import wendelstein7.plethora.gameplay.neural.NeuralConnectorItem;
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceItem;
import wendelstein7.plethora.gameplay.neural.NeuralInterfaceScreenHandler;
import wendelstein7.plethora.gameplay.redstone.RedstoneIntegratorBlock;
import wendelstein7.plethora.gameplay.redstone.RedstoneIntegratorBlockEntity;
import wendelstein7.plethora.gameplay.redstone.RedstoneIntegratorTicker;
import wendelstein7.plethora.integration.computercraft.registry.ComputerCraftMetaRegistration;
import wendelstein7.plethora.integration.computercraft.registry.ComputerCraftMethodRegistration;
import wendelstein7.plethora.integration.trinkets.TrinketsIntegration;
import wendelstein7.plethora.integration.vanilla.VanillaModules;
import wendelstein7.plethora.integration.vanilla.registry.VanillaConverterRegistration;
import wendelstein7.plethora.integration.vanilla.registry.VanillaMetaRegistration;
import wendelstein7.plethora.integration.vanilla.registry.VanillaMethodRegistration;
import wendelstein7.plethora.integration.vanilla.registry.VanillaPeripheralRegistration;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

import static wendelstein7.plethora.Plethora.log;
import static wendelstein7.plethora.Plethora.modId;
import static wendelstein7.plethora.gameplay.registry.Registration.ModItems.PLETHORA_ITEM_GROUP;

public final class Registration {
  private static final List<Item> items = new ArrayList<>();

  public static final EntityType<LaserEntity> LASER_ENTITY = registerEntity("laser",
    EntityType.Builder.<LaserEntity>of(LaserEntity::new, MobCategory.MISC)
      .sized(0.25F, 0.25F)
      .clientTrackingRange(4).updateInterval(10));

  private static <T extends Entity> EntityType<T> registerEntity(String id, EntityType.Builder<T> builder) {
    var key = key(Registries.ENTITY_TYPE, id);
    return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
  }

  private static <T> ResourceKey<T> key(ResourceKey<? extends Registry<T>> registry, String id) {
    return ResourceKey.create(registry, Identifier.fromNamespaceAndPath(Plethora.modId, id));
  }

  public static void init() {
    ModDataComponents.init();
    VanillaModules.register();

    Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, PLETHORA_ITEM_GROUP, FabricCreativeModeTab.builder()
      .title(Component.translatable("itemGroup." + modId + ".main"))
      .icon(() -> new ItemStack(ModItems.NEURAL_CONNECTOR))
      .displayItems((enabledFeatures, entries) -> items.forEach(entries::accept))
      .build());

    // Similar to how CC behaves - touch each static class to force the static initializers to run.
    Object[] o = {
      ModBlockEntities.MANIPULATOR_MARK_1,
      ModBlocks.MANIPULATOR_MARK_1,
      ModItems.NEURAL_CONNECTOR,
      ModScreens.NEURAL_INTERFACE_HANDLER_TYPE,
      ModTurtleUpgradeTypes.MODULE,
      ModPocketUpgradeTypes.MODULE,
      ModDamageSources.LASER,
    };
    log.trace("oh no:" + (o[0] != null ? "yes" : "NullPointerException")); // lig was here

    Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(Plethora.modId, "neural_interface"),
      ModScreens.NEURAL_INTERFACE_HANDLER_TYPE);
    Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath(Plethora.modId, "keyboard"),
      ModScreens.KEYBOARD_HANDLER_TYPE);

    PlethoraEvents.REGISTER.register(api -> {
      // Vanilla registration
      VanillaConverterRegistration.registerConverters(api.converterRegistry());
      VanillaMetaRegistration.registerMetaProviders(api.metaRegistry());
      VanillaMethodRegistration.registerMethods(api.methodRegistry());
      VanillaPeripheralRegistration.registerPeripherals();

      // Plethora registration
      PlethoraMetaRegistration.registerMetaProviders(api.metaRegistry());
      PlethoraMethodRegistration.registerMethods(api.methodRegistry());

      // ComputerCraft integration registration
      ComputerCraftMetaRegistration.registerMetaProviders(api.metaRegistry());
      ComputerCraftMethodRegistration.registerMethods(api.methodRegistry());

      VanillaDetailRegistries.ITEM_STACK.addProvider(ItemDetailsProvider.INSTANCE);

      // Manipulator peripheral
      PeripheralLookup.get().registerForBlockEntity(ManipulatorPeripheral::getPeripheral, ModBlockEntities.MANIPULATOR_MARK_1);
      PeripheralLookup.get().registerForBlockEntity(ManipulatorPeripheral::getPeripheral, ModBlockEntities.MANIPULATOR_MARK_2);
      PeripheralLookup.get().registerForBlockEntity((b, s) -> b.getPeripheral(), ModBlockEntities.REDSTONE_INTEGRATOR);
    });

    ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((blockEntity, world) -> {
      if (blockEntity instanceof BaseBlockEntity base) base.onChunkLoaded();
    });

    ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((blockEntity, world) -> {
      if (blockEntity instanceof BaseBlockEntity base) base.onChunkUnloaded();
    });

    ModPackets.register();

    RedstoneIntegratorTicker.registerEvents();
    ServerRegistries.registerServerEvents();
    InventoryMethodsWrapper.registerServerEvents();
    CanvasHandler.registerServerEvents();
    ServerKeyListener.registerEvents();
    LaserEntity.initLaserTracker();

    ModRecipeSerializers.init();
    TrinketsIntegration.register(ModItems.NEURAL_INTERFACE);
  }

  public static void bootstrapDamageTypes(BootstrapContext<DamageType> damageTypeRegisterable) {
    damageTypeRegisterable.register(ModDamageSources.LASER, new DamageType("plethora.laser", 0.1f));
  }

  public static final class ModItems {
    public static final NeuralConnectorItem NEURAL_CONNECTOR =
      register("neural_connector", "neuralConnector", NeuralConnectorItem::new, properties().stacksTo(1));
    public static final NeuralInterfaceItem NEURAL_INTERFACE =
      register("neural_interface", "neuralInterface", NeuralInterfaceItem::new, neuralInterfaceProperties());

    public static final GlassesModuleItem GLASSES_MODULE = registerModule("glasses", GlassesModuleItem::new);
    public static final IntrospectionModuleItem INTROSPECTION_MODULE = registerModule("introspection", IntrospectionModuleItem::new);
    public static final KeyboardModuleItem KEYBOARD_MODULE = registerModule("keyboard", KeyboardModuleItem::new);
    public static final KineticModuleItem KINETIC_MODULE = registerModule("kinetic", KineticModuleItem::new);
    public static final LaserModuleItem LASER_MODULE = registerModule("laser", LaserModuleItem::new);
    public static final ScannerModuleItem SCANNER_MODULE = registerModule("scanner", ScannerModuleItem::new);
    public static final SensorModuleItem SENSOR_MODULE = registerModule("sensor", SensorModuleItem::new);

    public static final BlockItem MANIPULATOR_MARK_1 = ofBlock(ModBlocks.MANIPULATOR_MARK_1);
    public static final BlockItem MANIPULATOR_MARK_2 = ofBlock(ModBlocks.MANIPULATOR_MARK_2);
    public static final BlockItem REDSTONE_INTEGRATOR = ofBlock(ModBlocks.REDSTONE_INTEGRATOR);

    public static final ResourceKey<CreativeModeTab> PLETHORA_ITEM_GROUP =
      ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(Plethora.modId, "main"));

    /** A neural interface is worn as a trinket if possible, so it is only a helmet without that mod. */
    private static Item.Properties neuralInterfaceProperties() {
      Item.Properties properties = properties().stacksTo(1);
      if (TrinketsIntegration.isLoaded) return properties;
      return properties.dispensed(DispenseBehaviorIds.EQUIPMENT).component(
        DataComponents.EQUIPPABLE,
        Equippable.builder(EquipmentSlot.HEAD).setAllowedEntities(EntityTypes.PLAYER).build()
      );
    }

    private static Item.Properties properties() {
      return new Item.Properties();
    }

    private static BlockItem ofBlock(Block parent) {
      var key = ResourceKey.create(Registries.ITEM, BuiltInRegistries.BLOCK.getKey(parent));
      return register(key, p -> new BaseBlockItem(parent, p), properties().useBlockDescriptionPrefix());
    }

    private static <T extends Item> T register(String id, String translationId, Function<Item.Properties, T> itemCtor, Item.Properties properties) {
      return register(key(Registries.ITEM, id), itemCtor,
        properties.overrideDescription("item." + Plethora.modId + "." + translationId));
    }

    private static <T extends Item> T register(ResourceKey<Item> key, Function<Item.Properties, T> itemCtor, Item.Properties properties) {
      var item = Registry.register(BuiltInRegistries.ITEM, key, itemCtor.apply(properties.setId(key)));
      items.add(item);
      return item;
    }

    private static <T extends Item> T registerModule(String id, Function<Item.Properties, T> itemCtor) {
      return register("module_" + id, "module.module_" + id, itemCtor, properties().stacksTo(16));
    }
  }

  public static class ModBlocks {
    public static final Block MANIPULATOR_MARK_1 = register("manipulator_mark_1",
      p -> new ManipulatorBlock(p, ManipulatorType.MARK_1), properties().noOcclusion());
    public static final Block MANIPULATOR_MARK_2 = register("manipulator_mark_2",
      p -> new ManipulatorBlock(p, ManipulatorType.MARK_2), properties().noOcclusion());
    public static final Block REDSTONE_INTEGRATOR = register("redstone_integrator",
      RedstoneIntegratorBlock::new, properties());

    private static <T extends Block> T register(String id, Function<BlockBehaviour.Properties, T> blockCtor, BlockBehaviour.Properties properties) {
      var key = key(Registries.BLOCK, id);
      return Registry.register(BuiltInRegistries.BLOCK, key, blockCtor.apply(properties.setId(key)));
    }

    private static BlockBehaviour.Properties properties() {
      return BlockBehaviour.Properties.of()
        .mapColor(MapColor.STONE)
        .instrument(NoteBlockInstrument.BASEDRUM)
        .strength(2.0F)
        .requiresCorrectToolForDrops();
    }
  }

  public static final class ModBlockEntities {
    public static final BlockEntityType<ManipulatorBlockEntity> MANIPULATOR_MARK_1 = ofBlock(
      ModBlocks.MANIPULATOR_MARK_1, "manipulator_mark_1", (blockPos, blockState) ->
        new ManipulatorBlockEntity(ModBlockEntities.MANIPULATOR_MARK_1, blockPos, blockState,
          ManipulatorType.MARK_1));
    public static final BlockEntityType<ManipulatorBlockEntity> MANIPULATOR_MARK_2 = ofBlock(
      ModBlocks.MANIPULATOR_MARK_2, "manipulator_mark_2", (blockPos, blockState) ->
        new ManipulatorBlockEntity(ModBlockEntities.MANIPULATOR_MARK_2, blockPos, blockState,
          ManipulatorType.MARK_2));
    public static final BlockEntityType<RedstoneIntegratorBlockEntity> REDSTONE_INTEGRATOR = ofBlock(
      ModBlocks.REDSTONE_INTEGRATOR, "redstone_integrator", (blockPos, blockState) ->
        new RedstoneIntegratorBlockEntity(ModBlockEntities.REDSTONE_INTEGRATOR, blockPos, blockState));

    private static <T extends BlockEntity> BlockEntityType<T> ofBlock(Block block, String id,
                                      BiFunction<BlockPos, BlockState, T> factory) {
      BlockEntityType<T> blockEntityType = FabricBlockEntityTypeBuilder.create(factory::apply, block).build();
      return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath(Plethora.modId, id), blockEntityType);
    }
  }

  public static final class ModScreens {
    public static final MenuType<NeuralInterfaceScreenHandler> NEURAL_INTERFACE_HANDLER_TYPE =
      new ExtendedMenuType<>(NeuralInterfaceScreenHandler::of, ComputerContainerData.STREAM_CODEC);

    public static final MenuType<ComputerMenuWithoutInventory> KEYBOARD_HANDLER_TYPE =
      new ExtendedMenuType<>((id, inv, data) ->
        new ComputerMenuWithoutInventory(ModScreens.KEYBOARD_HANDLER_TYPE, id, inv, data), ComputerContainerData.STREAM_CODEC);
  }

  /** Get one of CC's registries. This casts away the wildcards in the registry's type. */
  @SuppressWarnings("unchecked")
  private static <T> Registry<T> upgradeRegistry(ResourceKey<? extends Registry<?>> key) {
    var registry = (Registry<T>) BuiltInRegistries.REGISTRY.getValue(key.identifier());
    if (registry == null) throw new IllegalStateException("ComputerCraft has not initialised yet?");
    return registry;
  }

  public static final class ModTurtleUpgradeTypes {
    private static <T extends ITurtleUpgrade> UpgradeType<T> register(Identifier name, UpgradeType<T> type) {
      return Registry.register(upgradeRegistry(ITurtleUpgrade.typeRegistry()), name, type);
    }

    public static final UpgradeType<TurtleUpgradeModule> MODULE = register(
      Identifier.fromNamespaceAndPath(Plethora.modId, "module"),
      UpgradeType.create(AbstractUpgradeModule.codec(TurtleUpgradeModule::new)));

    public static final UpgradeType<KineticTurtleUpgrade> KINETIC_AUGMENT = register(
      ModItems.KINETIC_MODULE.getModule(),
      UpgradeType.create(AbstractUpgradeModule.codec(KineticTurtleUpgrade::new)));
  }

  public static final class ModPocketUpgradeTypes {
    public static final UpgradeType<PocketUpgradeModule> MODULE = Registry.register(
      upgradeRegistry(IPocketUpgrade.typeRegistry()),
      Identifier.fromNamespaceAndPath(Plethora.modId, "module"),
      UpgradeType.create(AbstractUpgradeModule.codec(PocketUpgradeModule::new)));
  }

  public static final class ModDamageSources {
    public static final ResourceKey<DamageType> LASER = ResourceKey.create(Registries.DAMAGE_TYPE,
      Identifier.fromNamespaceAndPath(Plethora.modId, "laser"));
  }
}
