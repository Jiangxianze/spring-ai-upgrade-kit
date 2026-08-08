package example;

import org.springframework.ai.chat.client.advisor.ToolCallAdvisor;
import org.springframework.ai.model.function.FunctionCallback;

final class LegacyAiConfig {
    void configure() {
        chatClient.prompt().toolNames("weather").functions(callback);
        options.internalToolExecutionEnabled(true);
        OpenAiChatOptions.builder().N(1).build();
    }
}
