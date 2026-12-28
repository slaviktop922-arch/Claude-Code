# Claude Code adaptation roadmap

This document distinguishes the current upstream baseline from planned work. It is a plan, not a feature-completion claim.

## Baseline

- Upstream OpenCode monorepo imported into this repository.
- Bun workspaces and TypeScript-based packages.
- Existing agent runtime, session handling, tools, provider integrations, SDK/server, web application, and desktop application are retained.
- Upstream MIT license and attribution must remain intact.

## Product direction

1. **Identity and documentation**
   - Use Claude Code as the independent fork's product-facing name.
   - Clearly state that this is not Anthropic's official Claude Code and is not endorsed by Anthropic.
   - Avoid mass-renaming internal `@opencode-ai/*` packages or runtime identifiers until dependency and compatibility impact is mapped.

2. **Provider experience**
   - Preserve existing provider adapters and model catalog.
   - Verify Anthropic Claude, Gemini, OpenAI, DeepSeek, and OpenAI-compatible/local endpoints against the current provider implementation.
   - Keep credentials on the server or in the platform's secure credential store; never ship secrets in client bundles.
   - Add a persistent provider/model selector and clear connection/test feedback in the UI.

3. **Agent workflow**
   - Retain plan/build agent modes, subagents, tool permissions, project context, and session history.
   - Add task complexity routing only as an opt-in feature with a visible selected model and predictable fallback behavior.
   - Do not switch models in the middle of a tool operation.

4. **Web deployment**
   - Map the actual web app and server entry points before adding deployment configuration.
   - Provide a deployment recipe compatible with the selected host, persistent storage needs, and runtime requirements.
   - Do not assume a static web host can run the agent server or preserve sessions.

5. **Desktop and Android**
   - Preserve upstream desktop support while auditing product naming and application identifiers.
   - Android is an exploratory target: first determine whether the web client can be packaged safely and which native capabilities are required.
   - ARM64 and 32-bit ARM support must be tested independently; do not claim compatibility based on configuration alone.

## Implementation gates

- Work on `claude-code/adaptation`; do not merge to the default branch until the owner explicitly approves.
- After each code change, run the narrowest relevant formatter, typecheck, and tests, followed by the supported project checks.
- Verify GitHub Actions on the branch. The root test script is intentionally not a test suite and exits with an error; use package-level test commands.
- Review dependency/license notices and inspect the actual UI before broad rebranding.
- Never commit real provider credentials or weaken command/file permission safeguards.

## First adaptation pass

- Rebrand the repository's top-level README and root package metadata only.
- Keep upstream package names, runtime identifiers, licenses, and application internals unchanged pending a dependency-aware audit.
- No claim is made yet that provider UI, Render deployment, or Android builds are implemented.
