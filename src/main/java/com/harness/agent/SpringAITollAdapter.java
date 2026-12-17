package com.harness.agent;

import com.harness.tool.Tool;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SpringAITollAdapter {
    private  final ToolRegistry registry;

    public SpringAITollAdapter(ToolRegistry registry) {
        this.registry = registry;
    }


    public List<ToolCallback> toolCallbacks(){
        return registry.tools().stream()
                .map(SpringAITollAdapter::describe)
                .toList();
    }

    private static ToolCallback describe(Tool<?> tool) {
        ToolDefinition toolDefinition = ToolDefinition.builder()
                .name(tool.name())
                .description(tool.description())
                .inputSchema(tool.inputSchema())
                .build();
        return  new ToolCallback() {
            @Override
            public ToolDefinition getToolDefinition() {
                return toolDefinition;
            }

            @Override
            public String call(String s) {
                throw  new IllegalStateException(
                        "инструменты выполняет ToolRegistry, a yt Spring AI: "+tool.name());
            }
        };
    }
}
