package com.harness.hud;

import com.harness.agent.Agent;
import com.harness.agent.event.AgentEvent;
import com.harness.context.TokenEstimator;
import org.springframework.ai.chat.messages.Message;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.stringtemplate.v4.ST;

import java.util.List;

@Component
public class Hud {
    private final MachineViewPrinter machinePrinter;
    private final Agent agent;

    public Hud(MachineViewPrinter machineViewPrinter, Agent agent) {
        this.machinePrinter = machineViewPrinter;
        this.agent=agent;
    }

    @EventListener
    public void onTrueStarted(AgentEvent.TurnStarted event){
        String userInput= event.userMessage();
        machinePrinter.showOrder(userInput);
        List<Message> promptMessages = agent.conversation().toPromptMessages();
        machinePrinter.showContext(promptMessages, TokenEstimator.estimate(promptMessages));

    }

    @EventListener
    public void onTrueFinished(AgentEvent.TurnFinished event){
        machinePrinter.showTurnFinished(event.duration());
    }

//    @EventListener
    public void onAgentSpokeEvent(AgentEvent.AgentSpoke event) {
        String assistantMessage = event.assistantMessage();
        boolean containsRussian = java.util.regex.Pattern
                .compile("[А-Яа-яЁё]")
                .matcher(assistantMessage)
                .find();

        if (containsRussian) {
            System.err.println("НЕ ГОВОРИ СО МНОЙ ПО РУССКИ");
            throw new RuntimeException(assistantMessage);
        }
    }
}
