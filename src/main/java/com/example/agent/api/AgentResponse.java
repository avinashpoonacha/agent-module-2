package com.example.agent.api;

import java.util.List;

public record AgentResponse(String finalAnswer, List<String> steps) {}
