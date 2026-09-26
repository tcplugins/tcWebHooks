package webhook.teamcity.test.jerseyprovider;

import java.lang.reflect.Type;

import javax.ws.rs.core.Context;
import javax.ws.rs.ext.Provider;

import jetbrains.buildServer.server.rest.ApiUrlBuilder;
import jetbrains.buildServer.server.rest.PathTransformer;
import webhook.teamcity.server.rest.request.Constants;

import com.sun.jersey.core.spi.component.ComponentContext;
import com.sun.jersey.core.spi.component.ComponentScope;
import com.sun.jersey.spi.inject.Injectable;
import com.sun.jersey.spi.inject.InjectableProvider;

@Provider
public class WebHookApiUrlBuilderTestContextProvider implements InjectableProvider<Context, Type>, Injectable<ApiUrlBuilder> {
  private final ApiUrlBuilder apiUrlBuilder;
  
  public WebHookApiUrlBuilderTestContextProvider() {
    System.out.println("We are here: Trying to provide a testable ApiUrlBuilder instance");
    	apiUrlBuilder = new ApiUrlBuilder(new PathTransformer() {
			
			@Override
			public String transform(String path) {
        if (path == null || path.isEmpty()) {
          return Constants.API_URL;
        }
        if (path.startsWith(Constants.API_URL)) {
          return path;
        }
        return path.startsWith("/") ? Constants.API_URL + path : Constants.API_URL + "/" + path;
			}
		});

  }

  public ComponentScope getScope() {
    return ComponentScope.Singleton;
  }

  public Injectable<ApiUrlBuilder> getInjectable(final ComponentContext ic, final Context context, final Type type) {
    if (type.equals(ApiUrlBuilder.class)) {
      return this;
    }
    return null;
  }

  public ApiUrlBuilder getValue() {
	return apiUrlBuilder;
  }
  
}