package com.clinic.triage.config;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Spring Configuration for LangChain4j connecting to Google Gemini (or OpenAI)
 * with session-isolated ChatMemory for patient follow-up questions.
 */
@Configuration
public class LangChainConfig {

    private static final Logger log = LoggerFactory.getLogger(LangChainConfig.class);

    // Google Gemini Configuration (Primary Recommended Provider)
    @Value("${gemini.api-key:${GEMINI_API_KEY:}}")
    private String geminiApiKey;

    @Value("${gemini.model-name:gemini-1.5-flash}")
    private String geminiModelName;

    @Value("${gemini.base-url:https://generativelanguage.googleapis.com/v1beta/openai/}")
    private String geminiBaseUrl;

    // OpenAI Configuration (Alternative Provider)
    @Value("${langchain4j.open-ai.chat-model.api-key:${OPENAI_API_KEY:}}")
    private String openAiApiKey;

    @Value("${langchain4j.open-ai.chat-model.base-url:https://api.openai.com/v1}")
    private String openAiBaseUrl;

    @Value("${langchain4j.open-ai.chat-model.model-name:gpt-4o-mini}")
    private String openAiModelName;

    @Value("${ai.temperature:0.2}")
    private Double temperature;

    @Value("${ai.timeout-seconds:45}")
    private Integer timeoutSeconds;

    /**
     * Map storing independent LangChain4j ChatMemory instances keyed by sessionUuid.
     * Ensures strict isolation between different patient sessions.
     */
    private final Map<String, ChatMemory> sessionMemoryMap = new ConcurrentHashMap<>();

    private String activeProviderName = "Clinical Heuristic Engine";
    private String activeModelName = "Local Heuristic";
    private boolean liveKeyActive = false;

    @Bean
    public ChatLanguageModel chatLanguageModel() {
        String effectiveApiKey = "";
        String effectiveBaseUrl = "";
        String effectiveModelName = "";

        // Check if Gemini API key is provided
        boolean hasGeminiKey = (geminiApiKey != null && !geminiApiKey.trim().isEmpty() && !"demo-key".equalsIgnoreCase(geminiApiKey.trim()));
        // Check if OpenAI key starts with Google's AIzaSy prefix
        boolean openAiKeyIsGemini = (openAiApiKey != null && openAiApiKey.trim().startsWith("AIzaSy"));

        if (hasGeminiKey || openAiKeyIsGemini) {
            // Configure Google Gemini via official OpenAI-compatible endpoint
            effectiveApiKey = hasGeminiKey ? geminiApiKey.trim() : openAiApiKey.trim();
            effectiveBaseUrl = geminiBaseUrl.trim();
            effectiveModelName = geminiModelName.trim();
            activeProviderName = "Google Gemini AI";
            activeModelName = effectiveModelName;
            liveKeyActive = true;

            log.info("==========================================================================");
            log.info("[LangChain4j] CONNECTED TO GOOGLE GEMINI API!");
            log.info("[LangChain4j] Provider: Google Gemini");
            log.info("[LangChain4j] Model:    {}", effectiveModelName);
            log.info("[LangChain4j] Endpoint: {}", effectiveBaseUrl);
            log.info("==========================================================================");

        } else if (openAiApiKey != null && !openAiApiKey.trim().isEmpty() && !"demo-key".equalsIgnoreCase(openAiApiKey.trim())) {
            // Configure standard OpenAI
            effectiveApiKey = openAiApiKey.trim();
            effectiveBaseUrl = openAiBaseUrl.trim();
            effectiveModelName = openAiModelName.trim();
            activeProviderName = "OpenAI";
            activeModelName = effectiveModelName;
            liveKeyActive = true;

            log.info("[LangChain4j] Connected to OpenAI with model='{}'", effectiveModelName);

        } else {
            // No API key provided: use smart local clinical heuristics
            liveKeyActive = false;
            activeProviderName = "Smart Clinical Heuristic Engine (No API key set)";
            activeModelName = "Heuristic Triage v1.0";

            log.warn("==========================================================================");
            log.warn("[LangChain4j] No GEMINI_API_KEY or OPENAI_API_KEY detected.");
            log.warn("[LangChain4j] Running with built-in clinical triage heuristic engine.");
            log.warn("[LangChain4j] To connect Gemini, add 'gemini.api-key=YOUR_KEY' in application.properties");
            log.warn("==========================================================================");
            return null;
        }

        try {
            return OpenAiChatModel.builder()
                    .apiKey(effectiveApiKey)
                    .baseUrl(effectiveBaseUrl)
                    .modelName(effectiveModelName)
                    .temperature(temperature)
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .maxRetries(2)
                    .logRequests(false)
                    .logResponses(false)
                    .build();
        } catch (Exception e) {
            log.error("[LangChain4j] Failed to initialize ChatLanguageModel: {}", e.getMessage());
            liveKeyActive = false;
            return null;
        }
    }

    /**
     * Retrieves or creates a new MessageWindowChatMemory for a specific patient session.
     * Retains up to 25 message turns to maintain comprehensive clinical conversation context.
     */
    public ChatMemory getOrCreateMemory(String sessionUuid) {
        return sessionMemoryMap.computeIfAbsent(sessionUuid, id ->
                MessageWindowChatMemory.builder()
                        .id(id)
                        .maxMessages(25)
                        .build()
        );
    }

    /**
     * Clears memory for a completed or reset session.
     */
    public void clearMemory(String sessionUuid) {
        ChatMemory memory = sessionMemoryMap.remove(sessionUuid);
        if (memory != null) {
            memory.clear();
        }
    }

    public boolean hasLiveApiKey() {
        return liveKeyActive;
    }

    public String getActiveProviderName() {
        return activeProviderName;
    }

    public String getModelName() {
        return activeModelName;
    }
}
