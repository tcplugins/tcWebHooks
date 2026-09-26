package webhook.teamcity.test.jerseyprovider;

import java.lang.reflect.Type;

import javax.ws.rs.core.Context;
import javax.ws.rs.ext.Provider;

import org.jetbrains.annotations.NotNull;
import org.mockito.Mockito;

import com.sun.jersey.core.spi.component.ComponentContext;
import com.sun.jersey.core.spi.component.ComponentScope;
import com.sun.jersey.spi.inject.Injectable;
import com.sun.jersey.spi.inject.InjectableProvider;

import webhook.teamcity.WebHookPluginDataResolver;

import static org.mockito.Mockito.when;

@Provider
public class WebHookPluginDataResolverTestProvider implements InjectableProvider<Context, Type>, Injectable<WebHookPluginDataResolver> {
  public ComponentScope getScope() {
    return ComponentScope.Singleton;
  }

  public Injectable<WebHookPluginDataResolver> getInjectable(final ComponentContext ic, final Context context, final Type type) {
    if (type.equals(WebHookPluginDataResolver.class)) {
      return this;
    }
    return null;
  }

  public WebHookPluginDataResolver getValue() {
    WebHookPluginDataResolver webHookPluginDataResolver = Mockito.mock(WebHookPluginDataResolver.class);
    when(webHookPluginDataResolver.getWebHooksCoreVersion()).thenReturn("test-core-version");
    when(webHookPluginDataResolver.getWebHooksRestApiVersion()).thenReturn("test-rest-version");
    return webHookPluginDataResolver;
  }
 
}