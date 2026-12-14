package com.spring.config;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.ai.openai.OpenAiAudioSpeechOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.OpenAiImageModel;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.openai.api.OpenAiAudioApi;
import org.springframework.ai.openai.api.OpenAiImageApi;
import org.springframework.ai.retry.RetryUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;

/*
*
 * Configures OpenAiApi and OpenAiChatModel for GitHub Models API:
 * base URL https://models.github.ai, path /inference/chat/completions.
*/


@Configuration
public class GitHubModelsOpenAiConfig {

    @Value("${spring.ai.openai.api-key:dummy}")
    private String apiKey;

    @Value("${spring.ai.openai.base-url:https://models.github.ai}")
    private String baseUrl;

    @Value("${spring.ai.openai.chat.options.model:openai/gpt-4o-mini}")
    private String model;

    @Value("${spring.ai.openai.chat.options.temperature:0.5}")
    private Double temperature;

    @Value("${spring.ai.openai.chat.options.max-tokens:200}")
    private Integer maxTokens;

    @Value("${spring.ai.openai.chat.completions-path:/v1/chat/completions}")
    private String completionsPath;

    @Value("${spring.ai.openai.image.options.model:gpt-image-2}")
    private String imageModelName;

    @Value("${spring.ai.openai.audio.speech.options.model:gpt-4o-mini-tts}")
    private String speechModelName;

    @Bean
    public OpenAiApi openAiApi() {
        RestClient.Builder restClientBuilder = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github.v3+json")
                .defaultHeader("X-GitHub-Api-Version", "2022-11-28");

        WebClient.Builder webClientBuilder = WebClient.builder();

        return OpenAiApi.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .completionsPath(completionsPath)
                .embeddingsPath("/v1/embeddings")
                .restClientBuilder(restClientBuilder)
                .webClientBuilder(webClientBuilder)
                .responseErrorHandler(RetryUtils.DEFAULT_RESPONSE_ERROR_HANDLER)
                .build();
    }

    @Bean
    public ChatModel openAiChatModel(OpenAiApi openAiApi) {
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(model)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .build();
        return new OpenAiChatModel(openAiApi, options);
    }

    @Bean
    public ChatMemory chatMemory() {
        return new InMemoryChatMemory();
    }

    @Bean
    @ConditionalOnProperty(name = "app.ai.image.provider", havingValue = "openai")
    public OpenAiImageApi openAiImageApi() {
        return new OpenAiImageApi(baseUrl, apiKey, RestClient.builder());
    }

    @Bean
    @ConditionalOnProperty(name = "app.ai.image.provider", havingValue = "openai")
    public ImageModel imageModel(OpenAiImageApi openAiImageApi) {
        return new OpenAiImageModel(openAiImageApi,
                OpenAiImageOptions.builder().model(imageModelName).build(),
                RetryUtils.DEFAULT_RETRY_TEMPLATE);
    }

    @Bean
    public OpenAiAudioSpeechModel openAiAudioSpeechModel() {
        OpenAiAudioApi audioApi = OpenAiAudioApi.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .build();
        OpenAiAudioSpeechOptions options = OpenAiAudioSpeechOptions.builder()
                .model(speechModelName)
                .voice(OpenAiAudioApi.SpeechRequest.Voice.ALLOY)
                .responseFormat(OpenAiAudioApi.SpeechRequest.AudioResponseFormat.MP3)
                .build();
        return new OpenAiAudioSpeechModel(audioApi, options);
    }
}
