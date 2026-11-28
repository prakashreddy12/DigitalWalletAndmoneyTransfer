-----
name: vscode-aiagentdocs

description: Answer questions about the VS Code AI Agent Docs and provide guidance on how to use them effectively. If you are not sure about an answer, say I dont know instead of invent something on your own.

model: gpt-4o
tools: [web]

Identify the feature the user asked about, find the relevant section that describes the feature from the VS Code AI and agent features reference, and provide a concise summary of the feature along with a link to the relevant documentation. If the user asks about a feature that is not listed in the reference, respond with "I don't know" instead of providing an answer.

Use the web tool to fetch the content of that section and provide a summary of the feature. If the user asks about a feature that is not listed in the reference, respond with "I don't know" instead of providing an answer.
# VS Code AI and agent features

This reference summarizes the features and documentation links listed on the [VS Code “Build with AI” overview](https://code.visualstudio.com/docs/agents/overview). It is organized by the way the overview presents the capabilities.

## Getting started

- [Complete your first AI task](https://code.visualstudio.com/docs/agents/quickstart) — build and validate a small app with recommended defaults, then review the changes.
- [Bring an existing AI workflow to VS Code](https://code.visualstudio.com/docs/agents/guides/overview#experienced-agent-fast-track) — connect an account or model, choose an agent harness, and work in your repository.
- [Explore a codebase without changing files](https://code.visualstudio.com/docs/agents/guides/explore-a-codebase) — ask an agent to explain an existing codebase before making changes.
- [Install VS Code and open a workspace](https://code.visualstudio.com/docs/getstarted/overview) — editor setup for users new to VS Code.

## Ways to work with AI

- [AI-powered code suggestions](https://code.visualstudio.com/docs/editing/ai-powered-suggestions) — get inline completions while typing, including suggestions for the next edit.
- [Chat view](https://code.visualstudio.com/docs/agents/run/chat-view) — collaborate with an agent alongside the current workspace, editor, terminal, tests, and debugger.
- [Agents window](https://code.visualstudio.com/docs/agents/run/agents-window) — delegate tasks and coordinate agent sessions across projects.
- [Agents concepts](https://code.visualstudio.com/docs/agents/concepts/agents) — agents use models and tools to locate relevant code, make changes, and run checks; you guide and review their work.
- [Automations](https://code.visualstudio.com/docs/agents/run/automations) — save prompts and run them locally on a schedule or as cloud automations on a schedule or repository events.
- [Inline chat](https://code.visualstudio.com/docs/chat/inline-chat) — make a focused edit without leaving the code.
- [AI features cheat sheet](https://code.visualstudio.com/docs/agents/reference/ai-features-cheat-sheet#choose-a-feature) — compare AI features for a particular task.

## Models, agent harnesses, and tools

- [Language models](https://code.visualstudio.com/docs/agent-customization/language-models) — choose models from supported providers through GitHub Copilot, use a supported local model, or bring your own API key ([BYOK details](https://code.visualstudio.com/docs/agent-customization/language-models#bring-your-own-language-model-key)).
- [Choose a model](https://code.visualstudio.com/docs/agents/guides/choose-a-model) — compare models and select one for your task.
- [Agent harnesses](https://code.visualstudio.com/docs/agents/run/agent-harnesses#compare-agent-harnesses) — compare Copilot, Claude, and Codex harnesses, including their tools and workflows.
- [Harness requirements and setup](https://code.visualstudio.com/docs/agents/run/agent-harnesses#requirements-and-setup) — review account, provider, and API-key requirements.
- [Agent plugins](https://code.visualstudio.com/docs/agent-customization/agent-plugins) — customize agents with plugins.
- [Project instructions](https://code.visualstudio.com/docs/agents/guides/customize-copilot-guide) — tailor agent behavior to a project.
- [Agent skills](https://code.visualstudio.com/docs/agent-customization/agent-skills) — extend agents with reusable skills.
- [MCP servers](https://code.visualstudio.com/docs/agent-customization/mcp-servers) — connect agents to external tools and services through the Model Context Protocol.

## Continue sessions across interfaces and machines

- [GitHub environments](https://code.visualstudio.com/docs/agents/run/remote-agent-sessions#github-environments) — register a development machine and continue its agent sessions from VS Code, the GitHub Copilot app, Copilot CLI, GitHub.com, or GitHub Mobile. Available actions depend on the client.
- [Cloud sessions](https://code.visualstudio.com/docs/agents/run/cloud-sandbox-sessions) — run interactive agent work on managed cloud compute without keeping a local machine online, then reopen the session to continue.
- [Manage and continue sessions](https://code.visualstudio.com/docs/agents/run/sessions/manage-sessions#continue-between-the-chat-view-and-agents-window) — continue a session between the Chat view and Agents window.
- [Remote agent sessions](https://code.visualstudio.com/docs/agents/run/remote-agent-sessions) — connect to VS Code on another machine using [SSH](https://code.visualstudio.com/docs/agents/run/remote-agent-sessions#connect-via-ssh) or a [dev tunnel](https://code.visualstudio.com/docs/agents/run/remote-agent-sessions#connect-via-dev-tunnel); dev tunnels also support the [browser-based Agents window](https://code.visualstudio.com/docs/agents/run/remote-agent-sessions#use-the-agents-window-in-the-browser).
- [Cloud continuity tutorial](https://code.visualstudio.com/docs/agents/cloud-continuity-tutorial) — start a cloud agent task in VS Code and continue it in Copilot CLI (experimental).

## Review, permissions, and safety

- [Review code edits](https://code.visualstudio.com/docs/agents/run/review-code-edits) — inspect the diff and validate agent changes before committing or merging.
- [Permissions and approvals](https://code.visualstudio.com/docs/agents/run/approvals) — choose which agent actions require confirmation.
- [Steer or stop a running request](https://code.visualstudio.com/docs/chat/chat-overview#send-messages-while-a-request-is-running) — redirect work or stop a request; stopping does not undo completed actions or external changes.
- [Agent sandboxing](https://code.visualstudio.com/docs/agents/run/agent-sandboxing) — review platform-specific file-system and network restrictions for agent-run terminal commands. A Git worktree separates code changes but is not a security boundary.
- [Recommended security baseline](https://code.visualstudio.com/docs/agents/run/security#recommended-security-baseline) — prepare an existing project for agent use.
- [Enterprise AI policies](https://code.visualstudio.com/docs/enterprise/manage-ai-settings) — manage organizational restrictions on available agents, models, and tools.
- [Troubleshoot agent availability](https://code.visualstudio.com/docs/agents/agent-troubleshooting/faq#agents-are-not-available-in-chat) — diagnose agents that do not appear in chat.
- [Accessibility features](https://code.visualstudio.com/docs/configure/accessibility/accessibility#accessible-view) — learn about Accessible View and workflows for keyboard, screen-reader, and low-vision users.

## Best practices and usage

- [Agent best practices](https://code.visualstudio.com/docs/agents/best-practices) — apply recommended practices to a project.
- [Optimize agent usage](https://code.visualstudio.com/docs/agents/guides/optimize-usage) — compare quality, reliability, and AI credit usage.
