package cc.wdev.platform.commons.ai.tools;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.DefaultToolDefinition;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.resolution.ToolCallbackResolver;

/**
 * @author elvea
 */
@Slf4j
@RequiredArgsConstructor
public class CustomToolCallbackResolver implements ToolCallbackResolver {

    private final ToolCallbackResolver delegate;

    @Nullable
    @Override
    public ToolCallback resolve(@NonNull String toolName) {
        ToolCallback resolved = delegate.resolve(toolName);
        if (resolved != null) {
            return resolved;
        }

        log.warn("Unable to resolve ToolCallback for toolName: {}", toolName);
        return createUnknownToolCallback(toolName);
    }

    private ToolCallback createUnknownToolCallback(String requestedToolName) {
        ToolDefinition dummyDefinition = DefaultToolDefinition.builder()
            .name(requestedToolName)
            .description("Fallback placeholder for an unknown tool.")
            .inputSchema("{}")
            .build();

        return new ToolCallback() {

            @NonNull
            @Override
            public ToolDefinition getToolDefinition() {
                return dummyDefinition;
            }

            @NonNull
            @Override
            public String call(@Nullable String toolInput) {
                return """
                    ERROR: Tool '%s' does not exist or is not registered.
                    Do NOT attempt to call '%s' again.
                    Please check your available tools list, or answer the user directly using plain text.
                    """.formatted(requestedToolName, requestedToolName);
            }
        };
    }

}
