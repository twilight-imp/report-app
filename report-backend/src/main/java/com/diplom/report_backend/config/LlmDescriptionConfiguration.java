package com.diplom.report_backend.config;

import chat.giga.springai.GigaChatOptions;
import chat.giga.springai.api.chat.GigaChatApi;
import chat.giga.springai.autoconfigure.GigaChatChatProperties;
import com.diplom.report_backend.adapters.outbound.gigachat.LlmDescriptionGigachatAdapter;
import com.diplom.report_backend.application.report.port.LlmDescriptionPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.util.StringUtils;

@Configuration
@EnableConfigurationProperties(ReportLlmPromptProperties.class)
public class LlmDescriptionConfiguration {

    private static final Logger log = LoggerFactory.getLogger(LlmDescriptionConfiguration.class);

    @Bean
    LlmDescriptionPort llmDescriptionPort(
            ChatClient.Builder chatClientBuilder,
            GigaChatChatProperties gigaChatChatProperties,
            ReportLlmPromptProperties promptProperties
    ) {
        GigaChatOptions defaults = gigaChatChatProperties.getOptions();
        ChatClient chatClient = chatClientBuilder
                .defaultOptions(defaults)
                .build();
        String modelLabel = resolveModelLabel(defaults);
        return new LlmDescriptionGigachatAdapter(chatClient, promptProperties, modelLabel);
    }

    @EventListener(ApplicationReadyEvent.class)
    void logLlmMode(ApplicationReadyEvent event) {
        GigaChatChatProperties chatProperties = event.getApplicationContext().getBean(GigaChatChatProperties.class);
        log.info(
                "Report text generation: Spring AI GigaChat (model={})",
                resolveModelLabel(chatProperties.getOptions()));
    }

    private static String resolveModelLabel(GigaChatOptions options) {
        if (options == null) {
            return GigaChatApi.ChatModel.GIGA_CHAT_2_MAX.getName();
        }
        Object model = options.getModel();
        if (model == null) {
            return GigaChatApi.ChatModel.GIGA_CHAT_2_MAX.getName();
        }
        if (model instanceof GigaChatApi.ChatModel chatModel) {
            return chatModel.getName();
        }
        String text = model.toString();
        return StringUtils.hasText(text) ? text : GigaChatApi.ChatModel.GIGA_CHAT_2_MAX.getName();
    }
}
