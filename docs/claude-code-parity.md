# Claude Code UX parity plan

This document tracks transferable UX and workflow requirements for the Claude Code-inspired OpenCode fork. It does not copy Anthropic branding or proprietary assets.

## Architecture baseline

- The application uses the OpenCode V2 SDK surface (for example, `@opencode-ai/sdk/v2` imports in the web client).
- Keep the existing OpenCode server, provider abstraction, session model, plugin/MCP system, and agent loop. Implement UX presets on top of these systems rather than replacing them.
- V2 does not provide the V1 LSP integration. Use existing lint/typecheck/test commands or explicitly supported external integrations instead of promising built-in LSP diagnostics.

## Existing functionality verified in the branch

| Requirement | Current implementation |
|---|---|
| Permission requests and allow once / always / deny | `packages/app/src/pages/session/composer/session-permission-dock.tsx`, `packages/app/src/context/permission.tsx` |
| Plan agent that denies ordinary edits | `packages/opencode/src/agent/agent.ts`, `packages/opencode/src/session/prompt/plan-mode.txt` |
| Snapshot revert UI | `packages/app/src/pages/session/composer/session-revert-dock.tsx`, `packages/app/src/pages/session.tsx` |
| File review / diff side panel | `packages/app/src/pages/session/session-side-panel.tsx` |
| Stop active request | `packages/app/src/components/prompt-input.tsx`, `packages/app/src/pages/session.tsx` |
| Follow-up queue and steering | `packages/app/src/pages/session.tsx`, `packages/app/src/pages/session/composer/session-followup-dock.tsx` |
| Context usage view | `packages/app/src/components/session-context-usage.tsx`, `packages/app/src/components/session/session-context-tab.tsx` |
| Model and agent selection | `packages/app/src/components/prompt-input.tsx`, `packages/app/src/pages/session/composer/session-composer-region.tsx` |
| File mentions, slash commands, attachments | `packages/app/src/components/prompt-input.tsx`, `packages/app/src/components/prompt-input/` |

## P0 — safety and core workflow

- [x] Keep explicit permission prompts and per-session approval state.
- [x] Keep Plan as a separate primary agent that denies normal edit operations.
- [x] Keep snapshot restore, diff review, stop, and follow-up queue.
- [x] Ask before shell commands by default for the primary build agent.
- [x] Ask before editing `.env` and `.env.*`; keep `.env.example` editable.
- [ ] Add clear Manual / Accept edits / Plan presets to the composer. Do not implement Accept edits by reusing the broad auto-approve toggle: that toggle can approve permissions beyond edits. Add a narrowly scoped edit-only approval policy first.
- [ ] Add tests proving that denied actions cannot execute through any client or tool path.
- [ ] Add a visible explanation of snapshot restore limits (external side effects are not reverted).

## P1 — session workspace

- [ ] Add a dedicated Plan / Tasks / Subagents panel, reusing server task and subagent data.
- [ ] Add a context breakdown and manual compaction action where supported by the V2 API.
- [ ] Add line-comment batching in the diff review flow.
- [ ] Add clear session details for environment, changed-file counts, context, and active background processes.
- [ ] Improve the composer controls for model, effort, agent, and permission preset while preserving provider-specific capabilities.

## P2 — advanced workflows

- [ ] Add worktree-backed parallel sessions with explicit cleanup.
- [ ] Add preview automation through a permission-gated browser integration.
- [ ] Add GitHub PR and CI status integration using the existing connector/plugin architecture.
- [ ] Add durable project memory with user-visible controls and project-scoped storage.
- [ ] Complete mobile layouts for diff, terminal, and session details.

## P3 — isolated and remote execution

- [ ] Add automatic permission classification only after OS-level sandboxing is available and tested.
- [ ] Add cloud workers and remote control as a separately authenticated execution environment.
- [ ] Keep computer-use and simulator control out of the default local agent permission set.

## Acceptance gates

1. Existing providers, model metadata, plugins, MCP servers, custom agents, and project configuration continue to work.
2. Shell commands and external-directory access are not silently approved by new UI presets.
3. Plan mode cannot edit project files.
4. Stop cancels the active model request and owned child processes.
5. Snapshot restore clearly distinguishes file changes from external side effects.
6. Each new preset and permission boundary has unit tests before UI rollout.
7. Web, Windows desktop, and Android packaging workflows complete successfully before merging.
