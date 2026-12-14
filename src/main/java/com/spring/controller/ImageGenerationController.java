package com.spring.controller;

import com.spring.service.OpenAIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.Map;

@Controller
public class ImageGenerationController {

    @Autowired
    private OpenAIService openAIService;

    @GetMapping("/imageGenerator")
    public String showImageGenerationPage(Model model) {
        model.addAttribute("isImageEnabled", openAIService.isImageGenerationSupported());
        model.addAttribute("currentProvider", openAIService.getCurrentImageProvider());
        return "imageGenerator";
    }

    @PostMapping("/imageGenerator")
    public String generateImage(@RequestParam String prompt, Model model) {

        model.addAttribute("isImageEnabled", openAIService.isImageGenerationSupported());
        model.addAttribute("currentProvider", openAIService.getCurrentImageProvider());
        model.addAttribute("prompt", prompt);

        try {
            String imageData = openAIService.generateImage(prompt);

            model.addAttribute("imageData", imageData);
            model.addAttribute("success", true);

        } catch (UnsupportedOperationException e) {
            model.addAttribute("error", e.getMessage());
        } catch (Exception e) {
            model.addAttribute("error", "Failed to generate image: " + e.getMessage());
            System.err.println("[DEBUG_LOG] Image generation failed: " + e.getMessage());
            e.printStackTrace();
        }
        return "imageGenerator";
    }

    @GetMapping("/api/provider-status")
    @ResponseBody
    public Map<String, Object> getProviderStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("currentProvider", openAIService.getCurrentImageProvider());
        status.put("imageEnabled", openAIService.isImageGenerationSupported());
        return status;
    }
}
