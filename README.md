# Spring AI Multimodal App on OpenAI

A Spring Boot + Spring AI web app that uses OpenAI for four things: chat with per-user memory, a travel guide, image generation and text-to-speech.

## Features

- **Chat with per-session memory**: the HTTP session id is the conversation id for `MessageChatMemoryAdvisor`
- **Travel guide**: `PromptTemplate` on a memory-free client
- **Image generation**: `ImageModel` with `gpt-image-2`, returned as base64 and shown as a data URL
- **Text-to-speech**: `OpenAiAudioSpeechModel` with `gpt-4o-mini-tts` (voice ALLOY, MP3). The page plays it, and a REST endpoint returns the MP3 file

## Tech stack

| Part | Version |
|---|---|
| Java | 17 |
| Spring Boot | 3.5.10 |
| Spring AI | 1.0.0-M6 (OpenAI starter) |
| UI | Thymeleaf |

## Run locally

1. Set your OpenAI key as an environment variable `OPENAI_API_KEY` (there is no default, so the app fails fast without it).
2. Start the app:
   ```
   ./mvnw spring-boot:run
   ```
3. Open `http://localhost:8080`.

## Endpoints

| Method | Path | What it does |
|---|---|---|
| GET / POST | `/`, `/askAnything` | Chat with memory |
| GET / POST | `/showTravelGuide` | Travel guide form |
| GET / POST | `/imageGenerator` | Image generation |
| GET / POST | `/textToSpeech` | Text-to-speech page |
| GET | `/api/textToSpeech?text=...` | Returns the speech as an MP3 file |
| GET | `/api/provider-status` | Image provider status (JSON) |

## What I learned

- The image and speech features first ran on Hugging Face's free API. When the model returned `410 Gone`, I moved both to OpenAI behind Spring AI's interfaces; only config and service wiring changed
- Spring AI 1.0.0-M6 speech formats are MP3, OPUS, AAC and FLAC (no WAV)
- Data URLs are fine for small files; large audio or images belong in storage with a URL
