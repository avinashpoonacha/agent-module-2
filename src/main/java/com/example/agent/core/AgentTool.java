package com.example.agent.core;

public interface AgentTool {
    String name();
    ToolResult execute(ToolInput input);
}
