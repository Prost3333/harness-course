package com.harness.agent;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("harness.aget")
public record AgentProperties(
        @DefaultValue("20") int maxTunes,
        @DefaultValue(".") String workSpaceRoot
) {

    public AgentProperties {
        if (maxTunes < 1) {
            throw new IllegalArgumentException("harness.agent.max-turns must be more >=1, get: " + maxTunes);
        }
        if (workSpaceRoot() == null || workSpaceRoot().isBlank()) {
            throw new IllegalArgumentException("harness.agent.max-turns not must be empty");
        }
    }
}
