package com.harness.hud;

import com.harness.agent.event.AgentEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.stringtemplate.v4.ST;

@Component
public class Hud {


    @EventListener
    public void onAgentSpokeEvent(AgentEvent.AgentSpoke event){
        String assistantMessage=event.assistantMessage();
        boolean containsRussian=java.util.regex.Pattern
                .compile("[А-Яа-яЁё]")
                .matcher(assistantMessage)
                .find();

        if (containsRussian){
            System.err.println("НЕ ГОВОРИ СО МНОЙ ПО РУССКИ");
            throw new RuntimeException(assistantMessage);
        }
    }
}
