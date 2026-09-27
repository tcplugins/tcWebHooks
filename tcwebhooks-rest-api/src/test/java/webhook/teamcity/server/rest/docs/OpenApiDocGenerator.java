package webhook.teamcity.server.rest.docs;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

import io.swagger.jaxrs.Reader;
import io.swagger.models.Info;
import io.swagger.models.Swagger;
import io.swagger.util.Json;
import webhook.teamcity.server.rest.request.Constants;
import webhook.teamcity.server.rest.request.StatisticsRequest;
import webhook.teamcity.server.rest.request.TemplateRequest;
import webhook.teamcity.server.rest.request.TemplateTestRequest;
import webhook.teamcity.server.rest.request.WebHookParametersRequest;
import webhook.teamcity.server.rest.request.WebHooksConfigRequest;
import webhook.teamcity.server.rest.request.WebHooksIndexRequest;
import webhook.teamcity.server.rest.request.WebHooksRequest;

/**
 * Generates Swagger/OpenAPI JSON derived from JAX-RS resources.
 */
public final class OpenApiDocGenerator {

    private OpenApiDocGenerator() {
    }

    public static void main(String[] args) throws Exception {
        Swagger seed = new Swagger();
        Info info = new Info();
        info.setTitle("tcWebHooks REST API");
        info.setVersion("generated");
        info.setDescription("Generated from JAX-RS resource classes in tcwebhooks-rest-api.");
        seed.setInfo(info);
        seed.setBasePath(Constants.API_URL);

        Set<Class<?>> resources = new LinkedHashSet<>(Arrays.asList(
                StatisticsRequest.class,
                TemplateRequest.class,
                TemplateTestRequest.class,
                WebHookParametersRequest.class,
                WebHooksConfigRequest.class,
                WebHooksIndexRequest.class,
                WebHooksRequest.class));

        Swagger swagger = new Reader(seed).read(resources);

        Path specFile = args != null && args.length > 0 && args[0] != null && !args[0].trim().isEmpty()
                ? Paths.get(args[0])
                : Paths.get("target", "rest-docs", "swagger.json");
        Files.createDirectories(specFile.getParent());
        Files.write(specFile, Json.pretty(swagger).getBytes(StandardCharsets.UTF_8));

        System.out.println("Generated Swagger spec:");
        System.out.println(" - " + specFile.toAbsolutePath());
    }
}
