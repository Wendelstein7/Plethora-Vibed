package wendelstein7.plethora.gameplay.client.neural

import eu.pb4.trinkets.api.client.TrinketRendererRegistry
import wendelstein7.plethora.gameplay.registry.Registration.ModItems
import net.minecraft.client.model.HumanoidModel

/** Only use this when Trinkets is installed, as its classes do not exist otherwise. */
object TrinketsClientIntegration {
  fun register() = TrinketRendererRegistry.registerRenderer(ModItems.NEURAL_INTERFACE) {
      _, _, contextModel, poseStack, collector, light, state, _, _ ->
    if (contextModel is HumanoidModel<*>) {
      NeuralInterfaceRenderer.submit(poseStack, collector, light, state.outlineColor, contextModel)
    }
  }
}
