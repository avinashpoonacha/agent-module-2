package com.example.agent.llm;

import com.example.agent.core.*;

public record AgentThought(
        String reasoning,
        AgentDecision decision,
        String toolName,
        ToolInput toolInput,
        String finalAnswer
) {}
