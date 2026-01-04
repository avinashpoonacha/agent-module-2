package com.example.agent.api;

import com.example.agent.service.AgentService;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/agent")
public class AgentController {

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping("/run")
    public AgentResponse run(@RequestBody AgentRequest request) {

        var state = agentService.run(request.input());

        return new AgentResponse(
                state.finalAnswer(),
                state.steps().stream().map(s -> s.reasoning()).collect(Collectors.toList())
        );
    }
}
