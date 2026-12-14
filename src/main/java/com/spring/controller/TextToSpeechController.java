package com.spring.controller;

import com.spring.service.OpenAiTextToSpeechService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class TextToSpeechController {

    @Autowired
    private OpenAiTextToSpeechService textToSpeechService;

    @GetMapping("/textToSpeech")
    public String showTextToSpeechPage(Model model) {
        model.addAttribute("ttsConfigured", textToSpeechService.isConfigured());
        return "textToSpeech";
    }

    @PostMapping("/textToSpeech")
    public String generateSpeech(
            @RequestParam String text,
            Model model) {
        model.addAttribute("ttsConfigured", textToSpeechService.isConfigured());
        model.addAttribute("text", text);

        try {
            String audioDataUrl = textToSpeechService.generateSpeech(text);
            model.addAttribute("audioDataUrl", audioDataUrl);
            model.addAttribute("success", true);
        } catch (Exception e) {
            model.addAttribute("error", "Failed to generate speech: " + e.getMessage());
        }
        return "textToSpeech";
    }

    /**
     * API endpoint: returns generated audio as a binary file (e.g. for download or direct playback).
     * Use query param: ?text=Your+text+here
     */
    @GetMapping(value = "/api/textToSpeech", produces = "audio/mpeg")
    @ResponseBody
    public ResponseEntity<byte[]> generateSpeechApi(@RequestParam String text) {
        String dataUrl = textToSpeechService.generateSpeech(text);
        int commaIndex = dataUrl.indexOf(',');
        if (!dataUrl.startsWith("data:") || commaIndex < 0) {
            return ResponseEntity.badRequest().build();
        }

        String meta = dataUrl.substring("data:".length(), commaIndex);
        if (!meta.endsWith(";base64")) {
            return ResponseEntity.badRequest().build();
        }

        String mime = meta.substring(0, meta.length() - ";base64".length());
        byte[] audioBytes = java.util.Base64.getDecoder().decode(dataUrl.substring(commaIndex + 1));

        MediaType responseType = MediaType.parseMediaType(mime);
        String fileExt = mime.endsWith("mpeg") ? ".mp3" : ".wav";
        String filename = "speech" + fileExt;
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .contentType(responseType)
                .body(audioBytes);
    }
}
