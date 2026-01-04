package com.example.agent.core;

import java.util.*;

public class AgentState {

    private final String input;
    private boolean completed;
    private String finalAnswer;

    private final List<AgentStep> steps = new ArrayList<>();
    private final List<ToolResult> observations = new ArrayList<>();

    public AgentState(String input) {
        this.input = input;
    }

    public String input() { return input; }
    public boolean isCompleted() { return completed; }
    public String finalAnswer() { return finalAnswer; }

    public void addStep(AgentStep step) {
        steps.add(step);
    }

    public void addObservation(ToolResult result) {
        observations.add(result);
    }

    public List<ToolResult> observations() {
        return observations;
    }

    public List<AgentStep> steps() {
        return steps;
    }

    public void complete(String answer) {
        this.completed = true;
        this.finalAnswer = answer;
    }
}
