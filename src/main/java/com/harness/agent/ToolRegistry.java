package com.harness.agent;

import com.harness.tool.Tool;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class ToolRegistry {

private final Map<String, Tool<?>> byName=new LinkedHashMap<>();

    public ToolRegistry(List<Tool<?>>tools) {
        for (Tool<?> tool:tools){
            Tool<?>clash=byName.put(tool.name(),tool);
            if (clash!=null){
                throw new IllegalArgumentException(
                        "два инструмента с именем '%s': %s и %s"
                                .formatted(tool.name(),clash.getClass(), tool.getClass());
            }
        }
    }
    public List<Tool<?>> tools(){
        return List.copyOf(byName.values());
    }
}
