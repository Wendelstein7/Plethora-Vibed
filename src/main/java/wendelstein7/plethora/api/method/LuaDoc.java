package wendelstein7.plethora.api.method;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Documents a method with CC's {@code LuaFunction} annotation, in the same way as {@link IMethod#getDocString()} does for
 * other methods. It is used to generate our documentation.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LuaDoc {
	String value();
}
