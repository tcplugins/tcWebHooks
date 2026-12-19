package webhook.teamcity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import jetbrains.buildServer.StatusDescriptor;
import jetbrains.buildServer.messages.Status;
import jetbrains.buildServer.parameters.ParametersProvider;
import jetbrains.buildServer.serverSide.BuildHistory;
import jetbrains.buildServer.serverSide.SBuild;
import jetbrains.buildServer.serverSide.SBuildAgent;
import jetbrains.buildServer.serverSide.SBuildServer;
import jetbrains.buildServer.serverSide.SFinishedBuild;
import jetbrains.buildServer.serverSide.TriggeredBy;
import webhook.TestingWebHookFactory;
import webhook.WebHook;
import webhook.teamcity.payload.WebHookPayloadManager;
import webhook.teamcity.payload.WebHookPayloadTemplate;
import webhook.teamcity.payload.WebHookTemplateManager;
import webhook.teamcity.payload.template.AbstractXmlBasedWebHookTemplate;
import webhook.teamcity.payload.variableresolver.VariableResolverFactory;
import webhook.teamcity.payload.variableresolver.WebHookVariableResolverManager;
import webhook.teamcity.payload.variableresolver.WebHookVariableResolverManagerImpl;
import webhook.teamcity.payload.variableresolver.standard.WebHooksBeanUtilsVariableResolverFactory;
import webhook.teamcity.settings.WebHookConfig;
import webhook.teamcity.settings.entity.WebHookTemplateJaxHelper;
import webhook.teamcity.settings.entity.WebHookTemplateJaxTestHelper;
import webhook.teamcity.settings.project.WebHookParameterStore;
import webhook.testframework.WebHookSemiMockingFrameworkImpl;

public class WebHookContentBuilderTest {
	
	SFinishedBuild previousSuccessfulBuild = mock(SFinishedBuild.class);
	SFinishedBuild previousFailedBuild = mock(SFinishedBuild.class);
	List<SFinishedBuild> finishedSuccessfulBuilds = new ArrayList<>();
	List<SFinishedBuild> finishedFailedBuilds = new ArrayList<>();
	MockSBuildType sBuildType = new MockSBuildType("Test Build", "A Test Build", "bt1");
	MockSRunningBuild sRunningBuild = new MockSRunningBuild(sBuildType, "SubVersion", Status.NORMAL, "Running", "TestBuild01");
	MockSProject sProject = new MockSProject("Test Project", "A test project", "project1", "ATestProject", sBuildType);
	BuildHistory buildHistory = mock(BuildHistory.class);
	SBuildServer server = mock(SBuildServer.class);
	WebHookTemplateJaxHelper webHookTemplateJaxHelper = new WebHookTemplateJaxTestHelper();
	
	TestingWebHookFactory factory = new TestingWebHookFactory();
	WebHookVariableResolverManager resolverManager = new WebHookVariableResolverManagerImpl();
	VariableResolverFactory variableResolverFactory = new WebHooksBeanUtilsVariableResolverFactory();
	ProjectIdResolver projectIdResolver = mock(ProjectIdResolver.class);
	WebHookParameterStore webHookParameterStore = mock(WebHookParameterStore.class);
	

	@Before
	public void setUp() throws Exception {
		resolverManager.registerVariableResolverFactory(variableResolverFactory);
		when(previousSuccessfulBuild.getBuildStatus()).thenReturn(Status.NORMAL);
		when(previousSuccessfulBuild.isPersonal()).thenReturn(false);
		when(previousFailedBuild.getBuildStatus()).thenReturn(Status.FAILURE);
		when(previousFailedBuild.isPersonal()).thenReturn(false);
		when(buildHistory.getEntriesBefore(sRunningBuild, false)).thenReturn(finishedSuccessfulBuilds);
		when(server.getHistory()).thenReturn(buildHistory);
		sBuildType.setProject(sProject);
		
		when(webHookParameterStore.getAllWebHookParameters(sProject)).thenReturn(Collections.emptyList());
	}

	@Test
	public void testGetPreviousNonPreviousNonPersonalBuild_WhenPreviousIsPersonal() {
		WebHookContentBuilder builder = new WebHookContentBuilder(null, null, resolverManager, webHookParameterStore);
		WebHook wh = factory.getWebHook();
		
		SBuild runningBuild = mock(SBuild.class);
		SFinishedBuild personalPreviousBuild = mock(SFinishedBuild.class);
		SFinishedBuild nonPersonalPreviousBuild = mock(SFinishedBuild.class);
		
		when(runningBuild.getPreviousFinished()).thenReturn(personalPreviousBuild);
		when(runningBuild.getBuildId()).thenReturn(100L);
		when(personalPreviousBuild.isPersonal()).thenReturn(true);
		when(personalPreviousBuild.getBuildId()).thenReturn(99L);
		when(personalPreviousBuild.getPreviousFinished()).thenReturn(nonPersonalPreviousBuild);
		when(nonPersonalPreviousBuild.getBuildId()).thenReturn(98L);
		
		SBuild previousBuild = builder.getPreviousNonPersonalBuild(wh, runningBuild);
		assertEquals(nonPersonalPreviousBuild, previousBuild);
		assertEquals(nonPersonalPreviousBuild, wh.getPreviousNonPersonalBuild());
		assertEquals(98L, previousBuild.getBuildId());
		
	}
	
	@Test
	public void testGetPreviousNonPreviousNonPersonalBuild_WhenPreviousIsNonPersonal() {
		WebHookContentBuilder builder = new WebHookContentBuilder(null, null, resolverManager, webHookParameterStore);
		WebHook wh = factory.getWebHook();
		
		SBuild runningBuild = mock(SBuild.class);
		SFinishedBuild nonPersonalPreviousBuild = mock(SFinishedBuild.class);
		
		when(runningBuild.getPreviousFinished()).thenReturn(nonPersonalPreviousBuild);
		when(runningBuild.getBuildId()).thenReturn(100L);
		when(nonPersonalPreviousBuild.getBuildId()).thenReturn(98L);
		
		SBuild previousBuild = builder.getPreviousNonPersonalBuild(wh, runningBuild);
		assertEquals(nonPersonalPreviousBuild, previousBuild);
		assertEquals(nonPersonalPreviousBuild, wh.getPreviousNonPersonalBuild());
		assertEquals(98L, previousBuild.getBuildId());
		
	}
	
	@Test
	public void testGetPreviousNonPreviousNonPersonalBuild_WhenPersonalPreviousReturnsNull() {
		WebHookContentBuilder builder = new WebHookContentBuilder(null, null, resolverManager, webHookParameterStore);
		WebHook wh = factory.getWebHook();
		
		SBuild runningBuild = mock(SBuild.class);
		SFinishedBuild personalPreviousBuild = mock(SFinishedBuild.class);
		
		when(runningBuild.getPreviousFinished()).thenReturn(personalPreviousBuild);
		when(runningBuild.getBuildId()).thenReturn(100L);
		when(personalPreviousBuild.isPersonal()).thenReturn(true);
		when(personalPreviousBuild.getBuildId()).thenReturn(99L);
		when(personalPreviousBuild.getPreviousFinished()).thenReturn(null);
		
		SBuild previousBuild = builder.getPreviousNonPersonalBuild(wh, runningBuild);
		assertNull(previousBuild);
		assertNull(wh.getPreviousNonPersonalBuild());
		
	}
	
	@Test
	public void testGetPreviousNonPreviousNonPersonalBuild_WhenNonPersonalPreviousReturnsNull() {
		WebHookContentBuilder builder = new WebHookContentBuilder(null, null, resolverManager, webHookParameterStore);
		WebHook wh = factory.getWebHook();
		
		SBuild runningBuild = mock(SBuild.class);
		
		when(runningBuild.getPreviousFinished()).thenReturn(null);
		when(runningBuild.getBuildId()).thenReturn(100L);
		
		SBuild previousBuild = builder.getPreviousNonPersonalBuild(wh, runningBuild);
		assertNull(previousBuild);
		assertNull(wh.getPreviousNonPersonalBuild());
		
	}
	
	@Test
	public void testSuccessTempalteIsReturnedIfFixedIsNotAvailable() {
		when(projectIdResolver.getInternalProjectId("_Root")).thenReturn("_Root");
		WebHookSemiMockingFrameworkImpl framework = WebHookSemiMockingFrameworkImpl.create(BuildStateEnum.BUILD_FIXED, null);
		new SuccessTemplate(framework.getWebHookTemplateManager(), framework.getWebHookPayloadManager(), webHookTemplateJaxHelper, projectIdResolver, null).register();
		WebHookContentBuilder builder = new WebHookContentBuilder(server, framework.getWebHookTemplateResolver(), resolverManager, webHookParameterStore);
		WebHook wh = factory.getWebHook();
		BuildState buildStates = new BuildState().enable(BuildStateEnum.BUILD_SUCCESSFUL);
		wh.setBuildStates(buildStates);
		WebHookConfig whc = new WebHookConfig(sProject.getProjectId(), sProject.getExternalId(), "http://url/1", "PROJECT_EXT_14", true, buildStates, "testFormat", true, true, null, null, null, null, null, true);

		SBuild runningBuild = mock(SBuild.class);
		SFinishedBuild nonPersonalPreviousBuild = mock(SFinishedBuild.class);
		
		StatusDescriptor runningStatus = new StatusDescriptor(Status.NORMAL, "SUCCESS");
		when(runningBuild.getStatusDescriptor()).thenReturn(runningStatus);
		when(runningBuild.getBuildStatus()).thenReturn(runningStatus.getStatus());

		when(runningBuild.getPreviousFinished()).thenReturn(nonPersonalPreviousBuild);
		when(runningBuild.getBuildId()).thenReturn(100L);
		when(runningBuild.getBuildType()).thenReturn(sBuildType);
		when(runningBuild.getParametersProvider()).thenReturn(mock(ParametersProvider.class));
		when(runningBuild.getStartDate()).thenReturn(new Date());
		when(runningBuild.getFinishDate()).thenReturn(new Date());
		when(runningBuild.getAgent()).thenReturn(mock(SBuildAgent.class));
		when(runningBuild.getTriggeredBy()).thenReturn(mock(TriggeredBy.class));
		
		// Setup previous builds failed so that status will be "FIXED"
		when(nonPersonalPreviousBuild.getBuildId()).thenReturn(98L);
		StatusDescriptor previousStatus = new StatusDescriptor(Status.FAILURE, "FAILED");
		when(nonPersonalPreviousBuild.getStatusDescriptor()).thenReturn(previousStatus);
		when(nonPersonalPreviousBuild.getBuildStatus()).thenReturn(previousStatus.getStatus());
		when(server.getRootUrl()).thenReturn("http://test/test");
		
		WebHook whContent = builder.buildWebHookContent(wh, whc, runningBuild, BuildStateEnum.BUILD_FINISHED, "test", "comment", false, Collections.emptyMap());
		assertEquals("{ \"test\": true, \"success\": true, \"branch\": false }", whContent.getPayload());
	}
	
	@Test
	public void testFailureTempalteIsReturnedIfBrokenIsNotAvailable() {
		when(projectIdResolver.getInternalProjectId("_Root")).thenReturn("_Root");
		WebHookSemiMockingFrameworkImpl framework = WebHookSemiMockingFrameworkImpl.create(BuildStateEnum.BUILD_BROKEN, null);
		new SuccessTemplate(framework.getWebHookTemplateManager(), framework.getWebHookPayloadManager(), webHookTemplateJaxHelper, projectIdResolver, null).register();
		WebHookContentBuilder builder = new WebHookContentBuilder(server, framework.getWebHookTemplateResolver(), resolverManager, webHookParameterStore);
		WebHook wh = factory.getWebHook();
		BuildState buildStates = new BuildState().enable(BuildStateEnum.BUILD_FAILED);
		wh.setBuildStates(buildStates);
		WebHookConfig whc = new WebHookConfig(sProject.getProjectId(), sProject.getExternalId(), "http://url/1", "PROJECT_EXT_14", true, buildStates, "testFormat", true, true, null, null, null, null, null, true);
		
		SBuild runningBuild = mock(SBuild.class);
		SFinishedBuild nonPersonalPreviousBuild = mock(SFinishedBuild.class);
		
		StatusDescriptor runningStatus = new StatusDescriptor(Status.FAILURE, "FAILED");
		when(runningBuild.getStatusDescriptor()).thenReturn(runningStatus);
		when(runningBuild.getBuildStatus()).thenReturn(runningStatus.getStatus());
		
		when(runningBuild.getPreviousFinished()).thenReturn(nonPersonalPreviousBuild);
		when(runningBuild.getBuildId()).thenReturn(100L);
		when(runningBuild.getBuildType()).thenReturn(sBuildType);
		when(runningBuild.getParametersProvider()).thenReturn(mock(ParametersProvider.class));
		when(runningBuild.getStartDate()).thenReturn(new Date());
		when(runningBuild.getFinishDate()).thenReturn(new Date());
		when(runningBuild.getAgent()).thenReturn(mock(SBuildAgent.class));
		when(runningBuild.getTriggeredBy()).thenReturn(mock(TriggeredBy.class));
		
		// Setup previous builds failed so that status will be "FIXED"
		when(nonPersonalPreviousBuild.getBuildId()).thenReturn(98L);
		StatusDescriptor previousStatus = new StatusDescriptor(Status.NORMAL, "SUCCESS");
		when(nonPersonalPreviousBuild.getStatusDescriptor()).thenReturn(previousStatus);
		when(nonPersonalPreviousBuild.getBuildStatus()).thenReturn(previousStatus.getStatus());
		when(server.getRootUrl()).thenReturn("http://test/test");
		
		WebHook whContent = builder.buildWebHookContent(wh, whc, runningBuild, BuildStateEnum.BUILD_FINISHED, "test", "comment", false, Collections.emptyMap());
		assertEquals("{ \"test\": true, \"failure\": true, \"branch\": false }", whContent.getPayload());
	}
	
	class SuccessTemplate extends AbstractXmlBasedWebHookTemplate implements WebHookPayloadTemplate {
		
		private static final String CONF_PROPERTIES = "success-and-failure-template.xml";
		
		public SuccessTemplate(
				WebHookTemplateManager templateManager,
				WebHookPayloadManager payloadManager,
				WebHookTemplateJaxHelper webHookTemplateJaxHelper,
				ProjectIdResolver projectIdResolver,
				DeferrableServiceManager deferrableServiceManager) {
			super(templateManager, payloadManager, webHookTemplateJaxHelper, projectIdResolver, deferrableServiceManager);
		}

		@Override
		public String getLoggingName() {
			return "SuccessAndFailureTemplate";
		}

		@Override
		public String getXmlFileName() {
			return CONF_PROPERTIES;
		}
	}
}
