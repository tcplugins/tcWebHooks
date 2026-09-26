package webhook.teamcity.server.rest.request;

import static org.junit.Assert.fail;

import javax.ws.rs.core.Response.Status;

import org.junit.Before;
import org.springframework.web.context.ContextLoaderListener;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.riffpie.common.testing.AbstractSpringAwareJerseyTest;
import com.sun.jersey.api.client.ClientResponse;
import com.sun.jersey.test.framework.JerseyTest;
import com.sun.jersey.test.framework.WebAppDescriptor;

import webhook.teamcity.ProjectIdResolver;

public class WebHookAbstractSpringAwareJerseyTest extends AbstractSpringAwareJerseyTest {
	
	ProjectIdResolver projectIdResolver;

    private static final String JERSEY_CLASSNAMES = String.join(",",
            "webhook.teamcity.server.rest.request.StatisticsRequest",
            "webhook.teamcity.server.rest.request.TemplateRequest",
            "webhook.teamcity.server.rest.request.TemplateTestRequest",
            "webhook.teamcity.server.rest.request.WebHookParametersRequest",
            "webhook.teamcity.server.rest.request.WebHooksConfigRequest",
            "webhook.teamcity.server.rest.request.WebHooksIndexRequest",
            "webhook.teamcity.server.rest.request.WebHooksRequest",
            "webhook.teamcity.server.rest.errors.BadRequestExceptionMapper",
            "webhook.teamcity.server.rest.errors.JaxbClassCastExceptionMapper",
            "webhook.teamcity.server.rest.errors.OperationUnsupportedExceptionMapper",
            "webhook.teamcity.server.rest.errors.TemplateInUseExceptionMapper",
            "webhook.teamcity.server.rest.errors.TemplatePermissionExceptionMapper",
            "webhook.teamcity.server.rest.errors.UnprocessableEntityExceptionMapper",
            "webhook.teamcity.server.rest.errors.WebHookPermissionExceptionMapper",
            "webhook.teamcity.server.rest.jersey.HtmlErrorMessageBodyWriter",
            "webhook.teamcity.test.jerseyprovider.JacksonContextResolver",
            "webhook.teamcity.test.jerseyprovider.MainConfigBuilderTestContextProvider",
            "webhook.teamcity.test.jerseyprovider.MockingBeanContextProvider",
            "webhook.teamcity.test.jerseyprovider.MockingHttpServletRequestContextProvider",
            "webhook.teamcity.test.jerseyprovider.MockingWebHookUserRequestedExecutorProvider",
            "webhook.teamcity.test.jerseyprovider.PermissionCheckerTestContextProvider",
            "webhook.teamcity.test.jerseyprovider.ServiceLocatorTestContextProvider",
            "webhook.teamcity.test.jerseyprovider.TemplateDataProviderTestContextProvider",
            "webhook.teamcity.test.jerseyprovider.TemplateValidatorTestContextProvider",
            "webhook.teamcity.test.jerseyprovider.WebHookApiUrlBuilderTestContextProvider",
            "webhook.teamcity.test.jerseyprovider.WebHookConfigurationValidatorTestContextProvider",
            "webhook.teamcity.test.jerseyprovider.WebHookDataProviderTestContextProvider",
            "webhook.teamcity.test.jerseyprovider.WebHookParameterDataProviderTestContextProvider",
            "webhook.teamcity.test.jerseyprovider.WebHookParameterStoreTestContextProvider",
            "webhook.teamcity.test.jerseyprovider.WebHookParameterValidatorTestContextProvider",
            "webhook.teamcity.test.jerseyprovider.WebHookPayloadManagerTestProvider",
            "webhook.teamcity.test.jerseyprovider.WebHookPluginDataResolverTestProvider",
            "webhook.teamcity.test.jerseyprovider.WebHookWebLinksTestContextProvider",
            "webhook.teamcity.test.jerseyprovider.WebHookStatisticsDataProviderTestProvider",
            "webhook.teamcity.test.jerseyprovider.WebHookTemplateManagerTestProvider");
	
	public WebHookAbstractSpringAwareJerseyTest() {
        super(new WebAppDescriptor.Builder()
        .contextPath("testing")
        .contextParam("contextConfigLocation", "classpath:/TestSpringContext.xml")
    .initParam("com.sun.jersey.config.property.resourceConfigClass", "com.sun.jersey.api.core.ClassNamesResourceConfig")
        .initParam("com.sun.jersey.config.property.classnames", JERSEY_CLASSNAMES)
        .contextListenerClass(ContextLoaderListener.class)
        .build());
	}
	
	public void prettyPrint(Object responseMsg){
    	Gson gson = new GsonBuilder().setPrettyPrinting().create();
    	System.out.println(gson.toJson(responseMsg));
	}
	
    /**
     * Make sure that {@link JerseyTest#setUp()} is called by preventing
     * subclasses from overriding it without callin it.
     */
    @Before
    @Override
    public final void setUp() throws Exception {
        super.setUp();
    	projectIdResolver = new ProjectIdResolver() {
			
			@Override
			public String getInternalProjectId(String externalProjectId) {
				return "_Root";
			}
			
			@Override
			public String getExternalProjectId(String internalProjectId) {
				return "project0";
			}
		};        
    }
    
    /**
     * Verify that the response's status is as expected, provide useful error message if not, including
     * the response body (that might carry some details of the failure).
     * @param expectedStatus (required) What status you expected; example: {@link Status#OK}
     * @param actualResponse (required) Response from <code>{@code resource().path("exampleResource").get(ClientResponse.class);}</code>
     */
    public static void assertHttpStatus(final Status expectedStatus, final ClientResponse actualResponse) {
        int actualStatus = actualResponse.getStatus();
        if (actualStatus != expectedStatus.getStatusCode()) {
            String responseBody = actualResponse.getEntity(String.class);
            fail("Expected status " + expectedStatus.getStatusCode() + " but got " + actualStatus
                    + "; response body: '" + responseBody + "'" + "\nheaders:" + actualResponse.getHeaders());
        }

    }

}
