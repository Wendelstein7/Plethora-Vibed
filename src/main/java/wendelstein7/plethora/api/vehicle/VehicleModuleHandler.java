package wendelstein7.plethora.api.vehicle;

import net.minecraft.world.item.Item;
import net.minecraft.resources.Identifier;
import wendelstein7.plethora.api.module.BasicModuleHandler;

/**
 * A {@link BasicModuleHandler} which also provides a {@link IVehicleUpgradeHandler}.
 */
public class VehicleModuleHandler extends BasicModuleHandler {
	private IVehicleUpgradeHandler handler;

	public VehicleModuleHandler(Identifier id, Item item) {
		super(id, item);
	}

	protected IVehicleUpgradeHandler createVehicle() {
		return null; // TODO
		// return PlethoraAPI.instance().moduleRegistry().toVehicleUpgrade(this);
	}
}
