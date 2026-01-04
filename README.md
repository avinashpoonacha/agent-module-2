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

### Purpose & Learning Objectives

**Agent-Module-2** teaches you how to build an AI agent that can **autonomously decide when and how to use tools** to solve complex problems. This is a major step forward from Module-1:

#### Key Learning Goals:
1. **Understand Tool-Based Reasoning**: Learn how agents can extend their capabilities beyond raw reasoning by calling external tools
2. **Implement ReAct Pattern**: Master the "Reasoning + Acting" loop where agents think, decide, act, and repeat
3. **Tool Registry & Orchestration**: Understand how to register, manage, and execute different tools dynamically
4. **Multi-Step Problem Solving**: See how agents break down complex tasks into multiple reasoning and action steps
5. **Real-World Agent Design**: Bridge the gap from theoretical concepts to practical agent implementations

#### Why Tool Using Matters:
- **Module-1 Agent** can only reason about information already in the prompt
- **Module-2 Agent** can actively retrieve information, perform calculations, and execute actions
- This is how **modern AI assistants** (ChatGPT, Claude) work—combining reasoning with tool execution

### Detailed Execution Flow with Tools

```
┌────────────────────────────────────────────────────────────────────┐
│ USER INITIATES REQUEST                                             │
│ Input: "Count words in this sentence: Hello world example"         │
│ HTTP POST /agent/run                                               │
└────────────────────┬─────────────────────────────────────────────┘
                     │
                     ▼
        ┌────────────────────────────────────────┐
        │ AGENT INITIALIZATION                   │
        │ ┌──────────────────────────────────┐   │
        │ │ AgentService.run(input)          │   │
        │ │ • Create new AgentState          │   │
        │ │ • Store input: "Count words..."  │   │
        │ │ • Load ToolRegistry              │   │
        │ │ • Initialize reasoning loop      │   │
        │ └──────────────────────────────────┘   │
        └────────────┬──────────────────────────┘
                     │
                     ▼
    ┌────────────────────────────────────────────────────────────┐
    │ REACT LOOP ITERATION #1 (while !state.isCompleted)         │
    │                                                            │
    │ ┌──────────────────────────────────────────────────────┐  │
    │ │ THINK PHASE - Generate Reasoning                    │  │
    │ │ ┌────────────────────────────────────────────────┐  │  │
    │ │ │ LLM Prompt: "think: " + user_input             │  │  │
    │ │ │ Input: "Count words in this sentence..."       │  │  │
    │ │ │                                                │  │  │
    │ │ │ LLM Response:                                  │  │  │
    │ │ │ "I need to use a tool to count the words       │  │  │
    │ │ │  in the given sentence. Let me use the         │  │  │
    │ │ │  WordCountTool to analyze the text."           │  │  │
    │ │ └────────────────────────────────────────────────┘  │  │
    │ └──────────────────────────────────────────────────────┘  │
    │                                                            │
    │ ┌──────────────────────────────────────────────────────┐  │
    │ │ DECIDE PHASE - Determine Next Action                │  │
    │ │ ┌────────────────────────────────────────────────┐  │  │
    │ │ │ LLM Prompt: "decide: " + thought               │  │  │
    │ │ │                                                │  │  │
    │ │ │ LLM Response: "wordcount_tool"                │  │  │
    │ │ │                                                │  │  │
    │ │ │ Agent Decision:                                │  │  │
    │ │ │ • Decision Type: ACT                           │  │  │
    │ │ │ • Tool to Use: wordcount_tool                  │  │  │
    │ │ └────────────────────────────────────────────────┘  │  │
    │ └──────────────────────────────────────────────────────┘  │
    │                                                            │
    │ ┌──────────────────────────────────────────────────────┐  │
    │ │ ACT PHASE - Execute the Tool                         │  │
    │ │ ┌────────────────────────────────────────────────┐  │  │
    │ │ │ Extract Tool Input:                            │  │  │
    │ │ │ • Tool Name: "wordcount_tool"                  │  │  │
    │ │ │ • Tool Input: ToolInput {                       │  │  │
    │ │ │              text: "Hello world example"       │  │  │
    │ │ │            }                                    │  │  │
    │ │ │                                                │  │  │
    │ │ │ Execute via ToolRegistry:                      │  │  │
    │ │ │ • ToolRegistry.execute(toolName, toolInput)   │  │  │
    │ │ │ • Looks up WordCountTool in registry           │  │  │
    │ │ │ • Calls: wordCountTool.execute(input)          │  │  │
    │ │ │                                                │  │  │
    │ │ │ Tool Execution (WordCountTool):                │  │  │
    │ │ │ • Count words: "Hello" (1) + "world" (1)       │  │  │
    │ │ │              + "example" (1) = 3 words         │  │  │
    │ │ │                                                │  │  │
    │ │ │ Tool Output (ToolResult):                      │  │  │
    │ │ │ • result: "The text contains 3 words"          │  │  │
    │ │ │ • isError: false                               │  │  │
    │ │ └────────────────────────────────────────────────┘  │  │
    │ └──────────────────────────────────────────────────────┘  │
    │                                                            │
    │ ┌──────────────────────────────────────────────────────┐  │
    │ │ RECORD STEP - Store Tool Execution in Memory        │  │
    │ │ ┌────────────────────────────────────────────────┐  │  │
    │ │ │ Create AgentStep:                              │  │  │
    │ │ │ • thought: "I need to use a tool..."           │  │  │
    │ │ │ • decision: AgentDecision {                    │  │  │
    │ │ │             type: ACT                          │  │  │
    │ │ │             tool: "wordcount_tool"             │  │  │
    │ │ │           }                                     │  │  │
    │ │ │ • toolInput: {text: "Hello world example"}     │  │  │
    │ │ │ • toolResult: {result: "3 words", isError...}  │  │  │
    │ │ │                                                │  │  │
    │ │ │ Add step to AgentState:                        │  │  │
    │ │ │ state.addStep(step)                            │  │  │
    │ │ └────────────────────────────────────────────────┘  │  │
    │ └──────────────────────────────────────────────────────┘  │
    │                                                            │
    │ Loop: Continue iteration if more reasoning needed         │
    └────────────────────────────────────────────────────────────┘
                     │
                     ▼
    ┌────────────────────────────────────────────────────────────┐
    │ REACT LOOP ITERATION #2 (Decision to Finish)              │
    │                                                            │
    │ THINK: "I have the word count: 3 words. I can now         │
    │        provide the final answer."                         │
    │                                                            │
    │ DECIDE: Agent decides → "FINISH"                          │
    │ • No more tools needed                                    │
    │ • Have sufficient information                             │
    │ • Ready to provide final answer                           │
    │                                                            │
    │ ACTION: Mark completion                                   │
    │ • state.setCompleted(true)                                │
    │ • Exit reasoning loop                                     │
    └────────────────────────────────────────────────────────────┘
                     │
                     ▼
    ┌────────────────────────────────────────────────────────────┐
    │ GENERATE FINAL RESPONSE                                   │
    │ ┌──────────────────────────────────────────────────────┐  │
    │ │ LLM Prompt: "answer: " + all thoughts + results     │  │
    │ │                                                      │  │
    │ │ LLM Response:                                        │  │
    │ │ "The sentence 'Hello world example' contains         │  │
    │ │  3 words. I used the WordCountTool to count them."   │  │
    │ │                                                      │  │
    │ │ Store final answer in AgentResponse                 │  │
    │ └──────────────────────────────────────────────────────┘  │
    └────────────────────────────────────────────────────────────┘
                     │
                     ▼
      ┌──────────────────────────────────────────────────────┐
      │ RETURN RESPONSE TO USER (HTTP 200 OK)                │
      │ ┌────────────────────────────────────────────────┐   │
      │ │ {                                              │   │
      │ │   "answer": "The sentence contains 3 words...", │   │
      │ │   "steps": [                                    │   │
      │ │     {                                           │   │
      │ │       "thought": "I need to use a tool...",      │   │
      │ │       "decision": {                             │   │
      │ │         "type": "ACT",                          │   │
      │ │         "tool": "wordcount_tool"                │   │
      │ │       },                                        │   │
      │ │       "toolInput": {                            │   │
      │ │         "text": "Hello world example"           │   │
      │ │       },                                        │   │
      │ │       "toolResult": {                           │   │
      │ │         "result": "The text contains 3 words"   │   │
      │ │       }                                         │   │
      │ │     }                                           │   │
      │ │   ]                                             │   │
      │ │ }                                               │   │
      │ └────────────────────────────────────────────────┘   │
      └──────────────────────────────────────────────────────┘
```

### Key Components in Module-2

#### 1. **AgentService** - The Brain of the Agent
- **Responsibility**: Orchestrates the entire reasoning and acting loop
- **Key Methods**:
  - `run(input)`: Main entry point that starts the ReAct loop
  - `think()`: Calls LLM to generate reasoning about the current state
  - `decide()`: Calls LLM to decide whether to use a tool (ACT) or finish (FINISH)
  - `act()`: Executes the chosen tool via ToolRegistry
  - `generateFinalAnswer()`: Synthesizes all reasoning and tool results into final answer

#### 2. **ToolRegistry** - The Tool Manager
- **Responsibility**: Manages available tools and executes them on demand
- **Key Methods**:
  - `register(toolName, tool)`: Register new tools the agent can use
  - `execute(toolName, toolInput)`: Look up and execute a specific tool
  - `getAvailableTools()`: List all registered tools
- **Why It Matters**: Decouples agent logic from tool implementation; new tools can be added without modifying the agent

#### 3. **AgentTool Interface** - The Standard Interface
- **Responsibility**: Ensures all tools follow the same contract
- **Key Methods**:
  - `execute(ToolInput)`: Takes structured input and returns ToolResult
  - `getToolName()`: Returns identifier for the tool
  - `getDescription()`: Explains what the tool does
- **Example**: WordCountTool implements AgentTool to count words in text

#### 4. **AgentState** - The Memory
- **Responsibility**: Tracks agent's progress through the reasoning process
- **Stores**:
  - `input`: Original user request
  - `steps`: All reasoning steps taken (thoughts + tool calls)
  - `completed`: Whether the task is finished
  - `toolRegistry`: Available tools
- **Why It Matters**: Allows the agent to reference past reasoning when making new decisions

#### 5. **AgentStep** - The Record Keeper
- **Responsibility**: Captures each iteration of the ReAct loop
- **Contains**:
  - `thought`: What the agent was thinking
  - `decision`: What action was decided (ACT vs FINISH)
  - `toolInput`: Parameters passed to the tool (if ACT)
  - `toolResult`: Output from the tool (if ACT)

### Module-1 vs Module-2 Comparison

| Aspect | Module-1 | Module-2 |
|--------|----------|----------|
| **Agent Type** | Pure Reasoning | Reasoning + Acting (ReAct) |
| **Input Processing** | Agent reasons about input only | Agent can use tools to process input |
| **Loop Structure** | THINK → DECIDE → FINISH | THINK → DECIDE → [ACT] → repeat |
| **Available Tools** | None | Multiple tools via registry |
| **Use Cases** | Analysis, explanation | Calculation, retrieval, execution |
| **Iteration Count** | Usually 1-2 | Can be multiple (depends on task) |
| **Decision Options** | FINISH only | ACT or FINISH |
| **Real-World Example** | Ask agent to explain a concept | Ask agent to calculate and verify results |

### The ReAct Pattern in Detail

**ReAct** = **Reasoning** + **Acting**

```
┌─────────────────────────────────────────┐
│ Traditional AI (Just Reasoning)          │
│ ────────────────────────────────────────│
│ Input → Think → Provide Answer           │
│                                         │
│ Problem: Limited by prompt information  │
└─────────────────────────────────────────┘

                    VS

┌──────────────────────────────────────────────┐
│ ReAct Agent (Reasoning + Acting)             │
│ ──────────────────────────────────────────  │
│ Input → Think → Decide → [Use Tools] ↴      │
│         ↑─────────────────────────────┘      │
│         └─ Reason about tool results  →     │
│            Provide Answer                    │
│                                             │
│ Advantage: Can gather info, verify, compute │
└──────────────────────────────────────────────┘
```

### Why Tool Usage Matters for AI Agents

1. **Information Retrieval**: Agent can fetch current data, not rely on training data
2. **Calculation Accuracy**: Tools provide precise results vs. LLM approximation
3. **Action Execution**: Agent can trigger real-world actions (send email, create file, etc.)
4. **Verification**: Agent can check its own reasoning with tool results
5. **Scalability**: New tools added without retraining the LLM

### Execution Example Walkthrough

**User Request**: `"Count words in: Hello world example"`

**Step 1 - THINK**
- LLM: "The user wants me to count words in a sentence. I should use the word count tool."
- Reasoning added to state

**Step 2 - DECIDE**
- LLM: "I need to call the wordcount_tool"
- Decision recorded as ACT with tool="wordcount_tool"

**Step 3 - ACT**
- ToolRegistry looks up "wordcount_tool"
- Executes WordCountTool with input: `{text: "Hello world example"}`
- Tool returns: `{result: "The text contains 3 words", isError: false}`
- Tool result recorded in state

**Step 4 - THINK AGAIN** (Next iteration)
- LLM: "I have the result: 3 words. I can now provide the final answer."
- New reasoning added to state

**Step 5 - DECIDE**
- LLM: "FINISH"
- Decision recorded as FINISH
- Loop exits

**Step 6 - RESPOND**
- Agent crafts final response: "The sentence 'Hello world example' contains 3 words"
- Returns all steps showing: initial thought → tool call → tool result → final answer

## Running the Agent

### Setup & Run
```bash
mvn spring-boot:run
```

### Example Request
```bash
POST http://localhost:8080/agent/run
Content-Type: application/json

{
  "input": "Count words in this sentence: The quick brown fox"
}
```

### Expected Response
```json
{
  "answer": "The sentence 'The quick brown fox' contains 4 words. I used the WordCountTool to analyze the text.",
  "steps": [
    {
      "thought": "I need to use the word count tool to analyze the sentence...",
      "decision": {
        "type": "ACT",
        "tool": "wordcount_tool"
      },
      "toolInput": {
        "text": "The quick brown fox"
      },
      "toolResult": {
        "result": "The text contains 4 words",
        "isError": false
      }
    }
  ]
}
```

### Adding New Tools

To add a new tool to the agent:

1. **Create Tool Class** - Implement `AgentTool` interface
   ```java
   public class YourTool implements AgentTool {
       @Override
       public ToolResult execute(ToolInput input) {
           // Your tool logic
       }
       
       @Override
       public String getToolName() {
           return "your_tool_name";
       }
   }
   ```

2. **Register Tool** - Add to ToolRegistry in AgentService
   ```java
   toolRegistry.register("your_tool_name", new YourTool());
   ```

3. **Test** - The agent can now decide to use your tool when needed
