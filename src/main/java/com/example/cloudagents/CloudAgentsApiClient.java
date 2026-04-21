package com.example.cloudagents;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

/**
 * Minimal Cloud Agents API client backed by Spring RestClient.
 */
public class CloudAgentsApiClient {
    public static final String DEFAULT_BASE_URL = "https://api.cursor.com";

    private final RestClient restClient;

    public CloudAgentsApiClient(RestClient restClient) {
        this.restClient = Objects.requireNonNull(restClient, "restClient must not be null");
    }

    public static CloudAgentsApiClient create(String apiKey) {
        return create(apiKey, DEFAULT_BASE_URL);
    }

    public static CloudAgentsApiClient create(String apiKey, String baseUrl) {
        RestClient restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, toBasicAuthHeader(apiKey))
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
        return new CloudAgentsApiClient(restClient);
    }

    public ListAgentsResponse listAgents() {
        return listAgents(new ListAgentsQuery(null, null, null));
    }

    public ListAgentsResponse listAgents(ListAgentsQuery query) {
        return restClient.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder.path("/v0/agents");
                    if (query.limit() != null) {
                        builder.queryParam("limit", query.limit());
                    }
                    if (query.cursor() != null && !query.cursor().isBlank()) {
                        builder.queryParam("cursor", query.cursor());
                    }
                    if (query.prUrl() != null && !query.prUrl().isBlank()) {
                        builder.queryParam("prUrl", query.prUrl());
                    }
                    return builder.build();
                })
                .retrieve()
                .body(ListAgentsResponse.class);
    }

    public AgentResponse getAgentStatus(String id) {
        return restClient.get()
                .uri("/v0/agents/{id}", id)
                .retrieve()
                .body(AgentResponse.class);
    }

    public AgentConversationResponse getAgentConversation(String id) {
        return restClient.get()
                .uri("/v0/agents/{id}/conversation", id)
                .retrieve()
                .body(AgentConversationResponse.class);
    }

    public AgentArtifactsResponse listArtifacts(String id) {
        return restClient.get()
                .uri("/v0/agents/{id}/artifacts", id)
                .retrieve()
                .body(AgentArtifactsResponse.class);
    }

    public ArtifactDownloadResponse downloadArtifactUrl(String id, String absolutePath) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/v0/agents/{id}/artifacts/download")
                        .queryParam("path", absolutePath)
                        .build(id))
                .retrieve()
                .body(ArtifactDownloadResponse.class);
    }

    public AgentResponse launchAgent(LaunchAgentRequest request) {
        return restClient.post()
                .uri("/v0/agents")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(AgentResponse.class);
    }

    public IdResponse addFollowup(String id, FollowupRequest request) {
        return restClient.post()
                .uri("/v0/agents/{id}/followup", id)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(IdResponse.class);
    }

    public IdResponse stopAgent(String id) {
        return restClient.post()
                .uri("/v0/agents/{id}/stop", id)
                .retrieve()
                .body(IdResponse.class);
    }

    public IdResponse deleteAgent(String id) {
        return restClient.delete()
                .uri("/v0/agents/{id}", id)
                .retrieve()
                .body(IdResponse.class);
    }

    public ApiKeyInfoResponse getApiKeyInfo() {
        return restClient.get()
                .uri("/v0/me")
                .retrieve()
                .body(ApiKeyInfoResponse.class);
    }

    public ModelsResponse listModels() {
        return restClient.get()
                .uri("/v0/models")
                .retrieve()
                .body(ModelsResponse.class);
    }

    public RepositoriesResponse listRepositories() {
        return restClient.get()
                .uri("/v0/repositories")
                .retrieve()
                .body(RepositoriesResponse.class);
    }

    private static String toBasicAuthHeader(String apiKey) {
        String value = Objects.requireNonNull(apiKey, "apiKey must not be null") + ":";
        String encoded = Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
        return "Basic " + encoded;
    }
}

record ListAgentsQuery(Integer limit, String cursor, String prUrl) {}

record ListAgentsResponse(List<AgentResponse> agents, String nextCursor) {}

record AgentResponse(
        String id,
        String name,
        String status,
        AgentSource source,
        AgentTarget target,
        String summary,
        String createdAt) {}

record AgentSource(String repository, String ref) {}

record AgentTarget(
        String branchName,
        String url,
        String prUrl,
        Boolean autoCreatePr,
        Boolean openAsCursorGithubApp,
        Boolean skipReviewerRequest) {}

record AgentConversationResponse(String id, List<ConversationMessage> messages) {}

record ConversationMessage(String id, String type, String text) {}

record AgentArtifactsResponse(List<ArtifactInfo> artifacts) {}

record ArtifactInfo(String absolutePath, Long sizeBytes, String updatedAt) {}

record ArtifactDownloadResponse(String url, String expiresAt) {}

record LaunchAgentRequest(
        Prompt prompt,
        String model,
        LaunchSource source,
        LaunchTarget target,
        WebhookConfig webhook) {}

record FollowupRequest(Prompt prompt) {}

record Prompt(String text, List<PromptImage> images) {}

record PromptImage(String data, ImageDimension dimension) {}

record ImageDimension(Integer width, Integer height) {}

record LaunchSource(String repository, String ref, String prUrl) {}

record LaunchTarget(
        Boolean autoCreatePr,
        Boolean openAsCursorGithubApp,
        Boolean skipReviewerRequest,
        String branchName,
        Boolean autoBranch) {}

record WebhookConfig(String url, String secret) {}

record IdResponse(String id) {}

record ApiKeyInfoResponse(String apiKeyName, String createdAt, String userEmail) {}

record ModelsResponse(List<String> models) {}

record RepositoriesResponse(List<RepositoryInfo> repositories) {}

record RepositoryInfo(String owner, String name, String repository) {}
