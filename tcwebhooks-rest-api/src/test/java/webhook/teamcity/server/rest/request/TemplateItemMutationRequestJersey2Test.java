package webhook.teamcity.server.rest.request;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;

import javax.ws.rs.client.Entity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import org.junit.Test;
import org.springframework.web.context.ContextLoader;
import org.springframework.web.context.WebApplicationContext;

import webhook.teamcity.payload.WebHookPayloadManager;
import webhook.teamcity.payload.WebHookPayloadTemplate;
import webhook.teamcity.payload.WebHookTemplateManager;
import webhook.teamcity.payload.template.SlackComCompactXmlWebHookTemplate;
import webhook.teamcity.server.rest.model.template.Template;
import webhook.teamcity.settings.entity.WebHookTemplateJaxHelper;

public class TemplateItemMutationRequestJersey2Test extends WebHookAbstractSpringAwareJersey2Test {

    @Test
    public void testUpdateTemplateItemBuildStateToggleUsingSlackCompactTemplate() {
        registerSlackCompactTemplate();

        Response itemResponse = target(TemplateRequest.API_TEMPLATES_URL + "/id:slack.com-compact/templateItems/id:1")
                .queryParam("fields", "$long")
                .request(MediaType.APPLICATION_JSON_TYPE)
                .get();
        assertHttpStatus(Status.OK, itemResponse);
        Template.TemplateItem item = itemResponse.readEntity(Template.TemplateItem.class);
        assertNotNull(item);
        assertEquals("1", item.getId());
        assertNotNull(item.getTemplateText());
        assertNotNull(item.getTemplateText().getUseTemplateTextForBranch());
        ensureTemplateTextIsValid(item);

        item.findConfigForBuildState("buildSuccessful").setEnabled(false);

        Response firstUpdateResponse = target(TemplateRequest.API_TEMPLATES_URL + "/id:slack.com-compact/templateItems/id:1")
                .request(MediaType.APPLICATION_JSON_TYPE)
                .put(Entity.entity(item, MediaType.APPLICATION_JSON_TYPE));
        assertHttpStatus(Status.OK, firstUpdateResponse);
        Template.TemplateItem firstUpdated = firstUpdateResponse.readEntity(Template.TemplateItem.class);
        assertFalse(firstUpdated.findConfigForBuildState("buildSuccessful").isEnabled());

        Response refreshedResponse = target(TemplateRequest.API_TEMPLATES_URL + "/id:slack.com-compact/templateItems/id:1")
                .queryParam("fields", "$long")
                .request(MediaType.APPLICATION_JSON_TYPE)
                .get();
        assertHttpStatus(Status.OK, refreshedResponse);
        Template.TemplateItem refreshed = refreshedResponse.readEntity(Template.TemplateItem.class);
        assertNotNull(refreshed.getTemplateText());
        assertNotNull(refreshed.getTemplateText().getUseTemplateTextForBranch());
        ensureTemplateTextIsValid(refreshed);

        refreshed.findConfigForBuildState("buildSuccessful").setEnabled(true);

        Response secondUpdateResponse = target(TemplateRequest.API_TEMPLATES_URL + "/id:slack.com-compact/templateItems/id:1")
                .request(MediaType.APPLICATION_JSON_TYPE)
                .put(Entity.entity(refreshed, MediaType.APPLICATION_JSON_TYPE));
        assertHttpStatus(Status.OK, secondUpdateResponse);
        Template.TemplateItem secondUpdated = secondUpdateResponse.readEntity(Template.TemplateItem.class);
        assertTrue(secondUpdated.findConfigForBuildState("buildSuccessful").isEnabled());
    }

    @Test
    public void testUpdateTemplateItemEnablingInvalidBuildStateReturns422() {
        registerSlackCompactTemplate();

        Response itemResponse = target(TemplateRequest.API_TEMPLATES_URL + "/id:slack.com-compact/templateItems/id:1")
                .queryParam("fields", "$long")
                .request(MediaType.APPLICATION_JSON_TYPE)
                .get();
        assertHttpStatus(Status.OK, itemResponse);
        Template.TemplateItem item = itemResponse.readEntity(Template.TemplateItem.class);
        assertNotNull(item);
        assertNotNull(item.getTemplateText());
        assertNotNull(item.getTemplateText().getUseTemplateTextForBranch());
        ensureTemplateTextIsValid(item);

        item.findConfigForBuildState("buildFailed").setEnabled(true);

        Response updateResponse = target(TemplateRequest.API_TEMPLATES_URL + "/id:slack.com-compact/templateItems/id:1")
                .request(MediaType.APPLICATION_JSON_TYPE)
                .put(Entity.entity(item, MediaType.APPLICATION_JSON_TYPE));

        assertEquals(422, updateResponse.getStatus());
        String body = updateResponse.readEntity(String.class);
        assertFalse(body.isEmpty());
    }

    @Test
    public void testCreateDefaultTemplateItemForUserTemplate() {
        String templateId = "j2-item-default-" + System.nanoTime();

        Response createTemplateResponse = target(TemplateRequest.API_TEMPLATES_URL + "/_Root")
                .request(MediaType.APPLICATION_JSON_TYPE)
                .post(Entity.entity(buildMinimalTemplate(templateId), MediaType.APPLICATION_JSON_TYPE));
        assertHttpStatus(Status.OK, createTemplateResponse);

        registerSlackCompactTemplate();

        Response sourceItemResponse = target(TemplateRequest.API_TEMPLATES_URL + "/id:slack.com-compact/templateItems/id:1")
                .queryParam("fields", "$long")
                .request(MediaType.APPLICATION_JSON_TYPE)
                .get();
        assertHttpStatus(Status.OK, sourceItemResponse);
        Template.TemplateItem sourceItem = sourceItemResponse.readEntity(Template.TemplateItem.class);
        assertNotNull(sourceItem);
        assertNotNull(sourceItem.getTemplateText());
        assertNotNull(sourceItem.getTemplateText().getUseTemplateTextForBranch());
        ensureTemplateTextIsValid(sourceItem);

        sourceItem.setId("_new");
        sourceItem.setBuildStates(new ArrayList<Template.WebHookTemplateStateRest>());

        Response createDefaultResponse = target(TemplateRequest.API_TEMPLATES_URL + "/id:" + templateId + "/defaultTemplate")
                .request(MediaType.APPLICATION_JSON_TYPE)
                .post(Entity.entity(sourceItem, MediaType.APPLICATION_JSON_TYPE));

        assertEquals(201, createDefaultResponse.getStatus());
        Template.TemplateItem createdDefault = createDefaultResponse.readEntity(Template.TemplateItem.class);
        assertNotNull(createdDefault);
        assertEquals("defaultTemplate", createdDefault.getId());
    }

    private Template buildMinimalTemplate(String id) {
        Template t = new Template();
        t.id = id;
        t.description = "template-" + id;
        t.format = "jsontemplate";
        t.rank = 500;
        return t;
    }

    private void registerSlackCompactTemplate() {
        WebApplicationContext context = ContextLoader.getCurrentWebApplicationContext();
        WebHookTemplateManager templateManager = context.getBean(WebHookTemplateManager.class);
        WebHookPayloadManager payloadManager = context.getBean(WebHookPayloadManager.class);
        WebHookTemplateJaxHelper templateJaxHelper = context.getBean(WebHookTemplateJaxHelper.class);

        WebHookPayloadTemplate slackCompact = new SlackComCompactXmlWebHookTemplate(
                templateManager,
                payloadManager,
                templateJaxHelper,
                projectIdResolver,
                null);
        slackCompact.register();
    }

        private void ensureTemplateTextIsValid(Template.TemplateItem item) {
                if (item.getTemplateText().getContent() == null || item.getTemplateText().getContent().trim().isEmpty()) {
                        item.getTemplateText().setContent("template-content");
                }
                if (item.getTemplateText().getUseTemplateTextForBranch() == null) {
                        item.getTemplateText().setUseTemplateTextForBranch(true);
                }
                if (!item.getTemplateText().getUseTemplateTextForBranch()
                                && item.getBranchTemplateText() != null
                                && (item.getBranchTemplateText().getContent() == null || item.getBranchTemplateText().getContent().trim().isEmpty())) {
                        item.getBranchTemplateText().setContent("branch-template-content");
                }
        }
}
