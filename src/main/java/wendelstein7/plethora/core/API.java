package wendelstein7.plethora.core;

import wendelstein7.plethora.api.PlethoraAPI;
import wendelstein7.plethora.api.converter.IConverterRegistry;
import wendelstein7.plethora.api.meta.IMetaRegistry;
import wendelstein7.plethora.api.method.IMethodRegistry;
import wendelstein7.plethora.api.module.IModuleRegistry;

public final class API implements PlethoraAPI.IPlethoraAPI {
	@Override
	public IConverterRegistry converterRegistry() {
		return ConverterRegistry.instance;
	}

	@Override
	public IMetaRegistry metaRegistry() {
		return MetaRegistry.instance;
	}

	@Override
	public IMethodRegistry methodRegistry() {
		return MethodRegistry.instance;
	}

	@Override
	public IModuleRegistry moduleRegistry() {
		return ModuleRegistry.instance;
	}
}
