package com.harness.agent;

import com.harness.agent.event.AgentEvent;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class  Agent {

    private static final String SYSTEM_PROMPT = """
            You are Harness, a coding agent that works in a local repository.
            Answer concisely.""";
    private final ApplicationEventPublisher publisher;
    private final ToolRegistry toolRegistry;
    private  final SpringAITollAdapter springAITollAdapter;

    private Conversation conversation= new Conversation(SYSTEM_PROMPT);

    public Conversation conversation(){
        return conversation;
    }
    public String chatModel(){
        return chatModel.getOptions().getModel();
    }

    private  final ChatModel chatModel;

    public Agent(ChatModel chatModel, ApplicationEventPublisher publisher, ToolRegistry toolRegistry, SpringAITollAdapter springAITollAdapter){
        this.publisher=publisher;
        this.chatModel=chatModel;
        this.toolRegistry = toolRegistry;
        this.springAITollAdapter = springAITollAdapter;
    }

    public String run(String userMessage) {
        Instant startTime=Instant.now();
        conversation.addUserMessage(userMessage);
        publisher.publishEvent(new AgentEvent.TurnStarted(userMessage));
        Prompt prompt=Prompt.builder().messages(conversation.toPromptMessages()).chatOptions(toolOptions()).build();
        AssistantMessage assistantMessage=chatModel.call(prompt).getResult().getOutput();
        conversation.addAssistantMessage(assistantMessage);
        publisher.publishEvent(new AgentEvent.AgentSpoke(assistantMessage.getText()));
        publisher.publishEvent(new AgentEvent.TurnFinished(Duration.between(startTime,Instant.now())));
        return assistantMessage.getText();
    }

    private ChatOptions toolOptions() {
        return  chatModel
                .getOptions()
                .mutate()
                .combineWith(
                        ToolCallingChatOptions
                                .builder()
                                .toolCallbacks(springAITollAdapter.toolCallbacks())
                )
                .build();
    }
}
