package com.spring.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class OpenAIService {

    private final ChatClient chatClient;
    // Travel guide is a one-shot request, so it uses a client without chat memory
    private final ChatClient travelChatClient;

    @Autowired(required = false)
    private ImageModel imageModel;

    @Value("${app.ai.image.enabled:false}")
    private boolean imageEnabled;

    @Value("${app.ai.image.provider:openai}")
    private String imageProvider;

    public OpenAIService(ChatClient.Builder builder, ChatMemory chatMemory, ChatModel chatModel) {
        this.chatClient = builder.defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build()).build();
        this.travelChatClient = ChatClient.create(chatModel);
    }

    // conversationId keeps each user's chat history apart (the controller passes the HTTP session id)
    public String askAnything(String question, String conversationId) {
        System.out.println("[DEBUG_LOG] Asking question: " + question);
        try {
            String content = chatClient.prompt()
                    .user(question)
                    .advisors(a -> a.param(AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY, conversationId))
                    .call()
                    .content();
            System.out.println("[DEBUG_LOG] Received response");
            return content;
        } catch (Exception e) {
            System.err.println("[DEBUG_LOG] AI call failed: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public String getTravelGuidance(String place, String month, String language, String budget) {
        String template = "I am planning a trip to {place} in {month} and I need some guidance. " +
                "Can you suggest some popular tourist attractions and activities? " +
                "Also, provide me with some travel tips and recommendations. " +
                "I would like to travel in {language} and my budget is {budget}.";

        PromptTemplate promptTemplate = new PromptTemplate(template);
        Map<String, Object> params = Map.of(
                "place", place,
                "month", month,
                "language", language,
                "budget", budget
        );

        String prompt = promptTemplate.render(params);
        return travelChatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

    public String generateImage(String prompt) {
        if (!isImageGenerationSupported()) {
            throw new UnsupportedOperationException(
                    "Image generation is not enabled. Check configuration.");
        }

        try {
            return generateWithOpenAi(prompt);
        } catch (Exception e) {
            throw new RuntimeException("Image generation failed: " + e.getMessage(), e);
        }
    }

    private String generateWithOpenAi(String prompt) {
        ImageResponse response = imageModel.call(new ImagePrompt(prompt));
        if (response != null && response.getResult() != null) {
            // dall-e returns a URL; gpt-image models return base64 only, so show it as a data URL
            var image = response.getResult().getOutput();
            if (image.getUrl() != null) {
                return image.getUrl();
            }
            if (image.getB64Json() != null) {
                return "data:image/png;base64," + image.getB64Json();
            }
        }
        throw new RuntimeException("No image generated from OpenAI");
    }

    public boolean isImageGenerationSupported() {
        // imageModel exists only when app.ai.image.provider = openai (see GitHubModelsOpenAiConfig)
        return imageEnabled && imageModel != null;
    }

    public String getCurrentImageProvider() {
        return imageProvider;
    }
}