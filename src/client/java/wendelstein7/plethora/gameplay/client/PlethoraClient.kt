package wendelstein7.plethora.gameplay.client

import dan200.computercraft.api.client.FabricComputerCraftAPIClient
import wendelstein7.plethora.Plethora.log
import wendelstein7.plethora.gameplay.client.block.ManipulatorOutlineRenderer
import wendelstein7.plethora.gameplay.client.block.ManipulatorRenderer
import wendelstein7.plethora.gameplay.client.entity.LaserRenderer
import wendelstein7.plethora.gameplay.client.entity.SquidFeatureRenderer
import wendelstein7.plethora.gameplay.client.gui.NeuralInterfaceScreen
import wendelstein7.plethora.gameplay.client.neural.NeuralInterfaceRenderer
import wendelstein7.plethora.gameplay.client.neural.TrinketsClientIntegration
import wendelstein7.plethora.gameplay.client.render.OverlayRenderTypes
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
import net.minecraft.client.gui.screens.MenuScreens
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers
import net.minecraft.client.renderer.entity.EntityRenderers
import net.minecraft.client.renderer.entity.player.AvatarRenderer

object PlethoraClient : ClientModInitializer {
  override fun onInitializeClient() {
    log.info("Initializing client...")

    // Renderers
    OverlayRenderTypes.init()
    EntityRenderers.register(Registration.LASER_ENTITY, ::LaserRenderer)
    BlockEntityRenderers.register(ModBlockEntities.MANIPULATOR_MARK_1, ::ManipulatorRenderer)
    BlockEntityRenderers.register(ModBlockEntities.MANIPULATOR_MARK_2, ::ManipulatorRenderer)
    ArmorRenderer.register(NeuralInterfaceRenderer, Registration.ModItems.NEURAL_INTERFACE)
    if (TrinketsIntegration.isLoaded) TrinketsClientIntegration.register()
    FabricComputerCraftAPIClient.registerTurtleUpgradeModeller(ModuleUpgradeModel.ID, ModuleUpgradeModel.CODEC)

    LivingEntityRenderLayerRegistrationCallback.EVENT.register { _, renderer, helper, _ ->
      if (renderer is AvatarRenderer<*>) helper.register(SquidFeatureRenderer(renderer))
    }

    // Custom outline renderer for the manipulator
    LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register(ManipulatorOutlineRenderer::onBlockOutline)

    // Screens
    MenuScreens.register(ModScreens.NEURAL_INTERFACE_HANDLER_TYPE, ::NeuralInterfaceScreen)
    MenuScreens.register(ModScreens.KEYBOARD_HANDLER_TYPE, ::KeyboardComputerScreen)
    Tooltips.holdingShift = { Minecraft.getInstance().hasShiftDown() }

    CanvasClientHandler.registerEvents()
    ClientKeyListener.registerEvents()
  }
}
