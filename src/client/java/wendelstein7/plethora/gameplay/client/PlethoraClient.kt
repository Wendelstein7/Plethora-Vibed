package wendelstein7.plethora.gameplay.client

import dan200.computercraft.api.client.turtle.TurtleUpgradeModel
import wendelstein7.plethora.Plethora.log
import wendelstein7.plethora.gameplay.client.block.ManipulatorOutlineRenderer
import wendelstein7.plethora.gameplay.client.block.ManipulatorRenderer
import wendelstein7.plethora.gameplay.client.entity.LaserRenderer
import wendelstein7.plethora.gameplay.client.entity.SquidFeatureRenderer
import wendelstein7.plethora.gameplay.client.gui.NeuralInterfaceScreen
import wendelstein7.plethora.gameplay.client.neural.NeuralInterfaceRenderer
import wendelstein7.plethora.gameplay.client.neural.TrinketsClientIntegration
import wendelstein7.plethora.gameplay.client.turtle.ModuleUpgradeModel
import wendelstein7.plethora.gameplay.modules.glasses.canvas.CanvasClientHandler
import wendelstein7.plethora.gameplay.modules.keyboard.ClientKeyListener
import wendelstein7.plethora.gameplay.modules.keyboard.KeyboardComputerScreen
import wendelstein7.plethora.gameplay.registry.Registration
import wendelstein7.plethora.gameplay.registry.Registration.ModBlockEntities
import wendelstein7.plethora.gameplay.registry.Registration.ModScreens
import wendelstein7.plethora.integration.trinkets.TrinketsIntegration
import wendelstein7.plethora.util.Tooltips
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.core.registries.BuiltInClientRegistries
import net.minecraft.client.gui.screens.MenuScreens
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.MenuAccess
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.player.AvatarRenderer
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType

object PlethoraClient : ClientModInitializer {
  override fun onInitializeClient() {
    log.info("Initializing client...")

    // Renderers
    register(Registration.LASER_ENTITY, ::LaserRenderer)
    register(ModBlockEntities.MANIPULATOR_MARK_1, ::ManipulatorRenderer)
    register(ModBlockEntities.MANIPULATOR_MARK_2, ::ManipulatorRenderer)
    ArmorRenderer.register(NeuralInterfaceRenderer, Registration.ModItems.NEURAL_INTERFACE)
    if (TrinketsIntegration.isLoaded) TrinketsClientIntegration.register()
    Registry.register(clientRegistry(TurtleUpgradeModel.typeRegistry()), ModuleUpgradeModel.ID, ModuleUpgradeModel.CODEC)

    LivingEntityRenderLayerRegistrationCallback.EVENT.register { _, renderer, helper, _ ->
      if (renderer is AvatarRenderer<*>) helper.register(SquidFeatureRenderer(renderer))
    }

    // Custom outline renderer for the manipulator
    LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register(ManipulatorOutlineRenderer::onBlockOutline)

    // Screens
    register(ModScreens.NEURAL_INTERFACE_HANDLER_TYPE, ::NeuralInterfaceScreen)
    register(ModScreens.KEYBOARD_HANDLER_TYPE, ::KeyboardComputerScreen)
    Tooltips.holdingShift = { Minecraft.getInstance().hasShiftDown() }

    CanvasClientHandler.registerEvents()
    ClientKeyListener.registerEvents()
  }

  // Minecraft looks for each of these using the id of the type they belong to

  private fun <T : Entity> register(type: EntityType<T>, renderer: EntityRendererProvider<T>) {
    Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), renderer)
  }

  private fun <T : BlockEntity, S : BlockEntityRenderState> register(
    type: BlockEntityType<T>, renderer: BlockEntityRendererProvider<T, S>
  ) {
    val id = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type)!!
    Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, id, renderer)
  }

  private fun <M : AbstractContainerMenu, U> register(
    type: MenuType<M>, screen: MenuScreens.ScreenConstructor<M, U>
  ) where U : Screen, U : MenuAccess<M> {
    Registry.register(BuiltInClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(type)!!, screen)
  }

  /** Get a registry which was added by another mod. */
  @Suppress("UNCHECKED_CAST")
  private fun <T : Any> clientRegistry(key: ResourceKey<Registry<T>>): Registry<T> =
    (BuiltInClientRegistries.REGISTRY as Registry<Registry<*>>).getValueOrThrow(key as ResourceKey<Registry<*>>) as Registry<T>
}
