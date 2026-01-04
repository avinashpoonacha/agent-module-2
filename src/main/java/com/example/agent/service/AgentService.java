package com.example.agent.service;

import com.example.agent.core.*;
import com.example.agent.llm.*;
import org.springframework.stereotype.Service;

@Service
public class AgentService {

    private final MockLlmClient llm;
    private final ToolRegistry toolRegistry;

    public AgentService(MockLlmClient llm, ToolRegistry toolRegistry) {
        this.llm = llm;
        this.toolRegistry = toolRegistry;
    }

    public AgentState run(String input) {

        AgentState state = new AgentState(input);

        while (!state.isCompleted()) {

            AgentThought thought = llm.think(state);
            state.addStep(new AgentStep(thought.reasoning(), thought.decision()));

            if (thought.decision() == AgentDecision.CALL_TOOL) {
                AgentTool tool = toolRegistry.get(thought.toolName());
                ToolResult result = tool.execute(thought.toolInput());
                state.addObservation(result);
                continue;
            }

            if (thought.decision() == AgentDecision.FINISH) {
                state.complete(thought.finalAnswer());
            }
        }
        return state;
    }
}
