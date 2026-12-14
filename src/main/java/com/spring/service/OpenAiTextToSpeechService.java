package com.spring.service;

import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.stereotype.Service;

import java.util.Base64;

/**
 * Text-to-speech through OpenAI (model from spring.ai.openai.audio.speech.options.model).
 * Replaces the Hugging Face TTS model, which returned HTTP 400 on 2026-12-12.
 */
@Service
public class OpenAiTextToSpeechService {

    private final OpenAiAudioSpeechModel speechModel;

    public OpenAiTextToSpeechService(OpenAiAudioSpeechModel speechModel) {
        this.speechModel = speechModel;
    }

    /** Returns the MP3 audio as a data URL: "data:audio/mpeg;base64,..." */
    public String generateSpeech(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Text for speech generation cannot be null or blank.");
        }
        byte[] audio = speechModel.call(text);
        return "data:audio/mpeg;base64," + Base64.getEncoder().encodeToString(audio);
    }

    /** The app does not start without OPENAI_API_KEY, so once running it is configured. */
    public boolean isConfigured() {
        return true;
    }
}
