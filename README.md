# Module 2 – Tool Using AI Agent (ReAct)

## Understanding Agent-Module-1 Foundation

### What is Agent-Module-1?

**Agent-Module-1** is the foundational learning module that establishes the core concepts of an AI agent. It implements a simple **reasoning loop** where:

1. **Agent receives input** from the user via REST API
2. **Agent thinks** - generates reasoning steps using an LLM
3. **Agent decides** - evaluates if the task is complete
4. **Agent responds** - returns the final answer with reasoning steps

### Agent-Module-1 Execution Flow

```
┌─────────────────────────────────────────────────────────────┐
│ User Input (HTTP POST /agent/run)                           │
│ Example: "Explain what an AI agent is"                      │
└────────────────────┬────────────────────────────────────────┘
                     │
                     ▼
        ┌────────────────────────────────┐
        │ AgentService.run(input)        │
        │ Initialize AgentState          │
        └────────────┬───────────────────┘
                     │
                     ▼
    ┌──────────────────────────────────────┐
    │ REASONING LOOP (while not completed) │
    │                                      │
    │ Step 1: Call LLM for Thought         │
    │  "analyze: " + input                 │
    │  → Returns reasoning text            │
    │                                      │
    │ Step 2: Create AgentStep             │
    │  Record thought + decision           │
    │                                      │
    │ Step 3: Make Decision                │
    │  Decision = FINISH (task complete)   │
    │                                      │
    │ Step 4: Generate Final Answer        │
    │  Mark state.completed = true         │
    └────────────┬──────────────────────────┘
                 │
                 ▼
      ┌────────────────────────────┐
      │ Return AgentResponse       │
      │ • answer: final answer     │
      │ • steps: list of thoughts  │
      └────────────────────────────┘
```

### Key Concepts in Agent-Module-1

| Concept | Description |
|---------|-------------|
| **AgentState** | Tracks the agent's context (input, steps, completion status) |
| **Reasoning Loop** | Iterative process of thought generation and decision-making |
| **AgentStep** | Individual reasoning step with thought content |
| **LLM Integration** | Abstract interface for language model (MockLlmClient in module-1) |
| **REST API Layer** | HTTP endpoints exposing agent functionality |

### How Module-1 Relates to Module-2

**Agent-Module-1** provides the foundation with a simple reasoning agent.  
**Agent-Module-2** (this module) extends it with **Tool Using Agent (ReAct Pattern)**:

- **Module-1**: Agent → Thinks → Decides → Answers
- **Module-2**: Agent → Thinks → Decides → Uses Tools → Thinks → Answers

Module-2 adds:
- ✅ Tool registry and execution framework
- ✅ Tool calling capability (ACT decision)
- ✅ Multi-step tool orchestration
- ✅ Practical tool integration (e.g., WordCountTool)

---

## Module 2 – Tool Using AI Agent (ReAct)

### Purpose

This module demonstrates the **ReAct (Reasoning + Acting)** pattern, where an AI agent not only reasons about a problem but also **executes tools** to gather information or perform actions needed to solve the task.

### Execution Flow with Tools

```
┌──────────────────────────────────────────────────────────────┐
│ User Input (HTTP POST /agent/run)                            │
│ Example: "Count words in this sentence"                      │
└────────────────────┬─────────────────────────────────────────┘
                     │
                     ▼
        ┌─────────────────────────────────┐
        │ AgentService.run(input)         │
        │ Initialize AgentState           │
        │ Get ToolRegistry                │
        └────────────┬──────────────────────┘
                     │
                     ▼
    ┌───────────────────────────────────────────┐
    │ REACT LOOP (while not completed)          │
    │                                           │
    │ Step 1: Generate Thought                  │
    │  LLM analyzes: "I need to count words"    │
    │                                           │
    │ Step 2: Make Decision                     │
    │  Decide: ACT (use tool) or FINISH         │
    │                                           │
    │ If ACT:                                   │
    │  ├─ Tool Type: Identify which tool       │
    │  ├─ Tool Input: Prepare tool params      │
    │  ├─ Execute: ToolRegistry.execute()      │
    │  ├─ Tool Result: Receive output          │
    │  └─ Record: Add step with result         │
    │                                           │
    │ If FINISH:                                │
    │  └─ Generate final answer with results   │
    │                                           │
    │ Loop back until decision = FINISH         │
    └────────────┬──────────────────────────────┘
                 │
                 ▼
      ┌──────────────────────────────────┐
      │ Return AgentResponse             │
      │ • answer: final answer with      │
      │           tool results            │
      │ • steps: thoughts + tool calls   │
      └──────────────────────────────────┘
```

## Run
mvn spring-boot:run

POST http://localhost:8080/agent/run
{
  "input": "Count words in this sentence"
}
