package com.harness.hud;

import com.harness.agent.Agent;
import com.harness.agent.event.AgentEvent;
import com.harness.context.TokenEstimator;
import org.springframework.ai.chat.messages.Message;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.stringtemplate.v4.ST;

import java.util.ArrayList;
import java.util.List;

@Component
public class Hud {
    private final MachineViewPrinter machinePrinter;
    private final Agent agent;

    public Hud(MachineViewPrinter machineViewPrinter, Agent agent) {
        this.machinePrinter = machineViewPrinter;
        this.agent=agent;
    }
    @EventListener(ApplicationStartedEvent.class)
    public void onApplicationStarted(ApplicationStartedEvent event){
        machinePrinter.showBootLog(collectBootLines(event.getApplicationContext().getBeanDefinitionCount()));
    }

    private List<BootLine> collectBootLines(int beanDefinitionCount) {
        List<BootLine>lines=new ArrayList<>();
        lines.add(BootLine.of(BodyPart.POWER_CELL,BootStatus.ONLINE,
                "спринг контекст " +LanguageUtils.plural(beanDefinitionCount,"бин","бина","бинов")));
        lines.add(BootLine.of(BodyPart.NEUROPROCESSOR,BootStatus.ONLINE, agent.chatModel()));
        lines.add(BootLine.of(BodyPart.MEMORY_BANK,BootStatus.ONLINE,agent.conversation().getClass().getSimpleName()));
        lines.add(BootLine.of(BodyPart.DIAGNOSTIC_BUS,BootStatus.ONLINE,"Agent Events:"+AgentEvent.class.getPermittedSubclasses().length));
    return lines;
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
