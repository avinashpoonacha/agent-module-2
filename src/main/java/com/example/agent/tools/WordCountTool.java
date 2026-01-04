package com.example.agent.tools;

import com.example.agent.core.*;
import org.springframework.stereotype.Component;

@Component
public class WordCountTool implements AgentTool {

    @Override
    public String name() {
        return "word_count";
    }

    @Override
    public ToolResult execute(ToolInput input) {
        int count = input.payload().split("\\s+").length;
        return new ToolResult(name(), "Word count = " + count);
    }
}
