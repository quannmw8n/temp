package com.example.cloudagents;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CloudAgentsApiClientTest {
    private MockWebServer server;

    @BeforeEach
    void setUp() throws Exception {
        server = new MockWebServer();
        server.start();
    }

    @AfterEach
    void tearDown() throws Exception {
        server.shutdown();
    }

    @Test
    void listAgentsSendsQueryParamsAndParsesResponse() throws Exception {
        server.enqueue(new MockResponse()
                .addHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          "agents": [
                            {
                              "id": "bc_abc123",
                              "name": "Agent A",
                              "status": "FINISHED"
                            }
                          ],
                          "nextCursor": "bc_next"
                        }
                        """));

        CloudAgentsApiClient client = CloudAgentsApiClient.create("test-key", server.url("/").toString());
        ListAgentsResponse response = client.listAgents(new ListAgentsQuery(10, "c1", "https://github.com/org/repo/pull/1"));

        assertNotNull(response);
        assertEquals("bc_next", response.nextCursor());
        assertNotNull(response.agents());
        assertEquals(1, response.agents().size());
        assertEquals("bc_abc123", response.agents().get(0).id());

        RecordedRequest request = server.takeRequest();
        assertEquals("GET", request.getMethod());
        assertEquals("/v0/agents?limit=10&cursor=c1&prUrl=https%3A%2F%2Fgithub.com%2Forg%2Frepo%2Fpull%2F1", request.getPath());
        assertTrue(request.getHeader("Authorization").startsWith("Basic "));
        assertEquals("application/json", request.getHeader("Accept"));
    }

    @Test
    void launchAgentPostsJsonBody() throws Exception {
        server.enqueue(new MockResponse()
                .addHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          "id": "bc_new",
                          "name": "Launch",
                          "status": "CREATING"
                        }
                        """));

        CloudAgentsApiClient client = CloudAgentsApiClient.create("test-key", server.url("/").toString());
        LaunchAgentRequest requestBody = new LaunchAgentRequest(
                new Prompt("Do work", null),
                "default",
                new LaunchSource("https://github.com/org/repo", "main", null),
                new LaunchTarget(true, false, false, "feature/sample", true),
                null
        );

        AgentResponse response = client.launchAgent(requestBody);
        assertNotNull(response);
        assertEquals("bc_new", response.id());

        RecordedRequest request = server.takeRequest();
        assertEquals("POST", request.getMethod());
        assertEquals("/v0/agents", request.getPath());
        assertEquals("application/json", request.getHeader("Content-Type"));
        String requestJson = request.getBody().readUtf8();
        assertTrue(requestJson.contains("\"text\":\"Do work\""));
        assertTrue(requestJson.contains("\"repository\":\"https://github.com/org/repo\""));
        assertTrue(requestJson.contains("\"branchName\":\"feature/sample\""));
    }

    @Test
    void downloadArtifactBuildsPathQueryParam() throws Exception {
        server.enqueue(new MockResponse()
                .addHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          "url": "https://example.com/file",
                          "expiresAt": "2026-03-04T22:30:00.000Z"
                        }
                        """));

        CloudAgentsApiClient client = CloudAgentsApiClient.create("test-key", server.url("/").toString());
        ArtifactDownloadResponse response =
                client.downloadArtifactUrl("bc_id", "/opt/cursor/artifacts/screenshot.png");

        assertNotNull(response);
        assertEquals("https://example.com/file", response.url());

        RecordedRequest request = server.takeRequest();
        assertEquals(
                "/v0/agents/bc_id/artifacts/download?path=%2Fopt%2Fcursor%2Fartifacts%2Fscreenshot.png",
                request.getPath());
    }
}
