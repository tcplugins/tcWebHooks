package webhook.teamcity.test.jerseyprovider;

import java.lang.reflect.Type;

import javax.ws.rs.core.Context;
import javax.ws.rs.ext.Provider;

import com.sun.jersey.core.spi.component.ComponentContext;
import com.sun.jersey.core.spi.component.ComponentScope;
import com.sun.jersey.spi.inject.Injectable;
import com.sun.jersey.spi.inject.InjectableProvider;

import webhook.teamcity.server.rest.WebHookWebLinks;

@Provider
public class WebHookWebLinksTestContextProvider implements InjectableProvider<Context, Type>, Injectable<WebHookWebLinks> {
  private final WebHookWebLinks webHookWebLinks;

  public WebHookWebLinksTestContextProvider() {
    System.out.println("We are here: Trying to provide a testable WebHookWebLinks instance");
    webHookWebLinks = new WebHookWebLinks(new TemplateDataProviderTestContextProvider.TestUrlHolder());
  }

  public ComponentScope getScope() {
    return ComponentScope.Singleton;
  }

  public Injectable<WebHookWebLinks> getInjectable(final ComponentContext ic, final Context context, final Type type) {
    if (type.equals(WebHookWebLinks.class)) {
      return this;
    }
    return null;
  }

  public WebHookWebLinks getValue() {
    return webHookWebLinks;
  }
}
