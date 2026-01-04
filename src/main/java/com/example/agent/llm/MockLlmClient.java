package com.example.agent.llm;

import com.example.agent.core.*;
import org.springframework.stereotype.Component;

@Component
public class MockLlmClient {

    public AgentThought think(AgentState state) {

        if (state.observations().isEmpty()) {
            return new AgentThought(
                    "I should count the words first.",
                    AgentDecision.CALL_TOOL,
                    "word_count",
                    new ToolInput(state.input()),
                    null
            );
        }

        return new AgentThought(
                "I now have enough information.",
                AgentDecision.FINISH,
                null,
                null,
                "Final answer generated after tool usage."
        );
    }
}
