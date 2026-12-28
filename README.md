# Claude Code — Personal Fork

**Claude Code** is an independent personal fork of [OpenCode](https://github.com/anomalyco/opencode), adapted as a multi-provider AI coding workspace.

> This project is not the official Anthropic Claude Code product and is not affiliated with or endorsed by Anthropic or the OpenCode maintainers. It is an independent fork. The upstream project name, package names, and notices remain where required for compatibility and attribution.

## Project goals

- Keep the proven OpenCode agent/runtime architecture as the foundation.
- Offer a clean, branded web experience first, while preserving the upstream terminal and desktop clients.
- Support multiple model providers through the existing provider system: Anthropic Claude, Google Gemini, OpenAI, DeepSeek, and compatible local or self-hosted endpoints where supported.
- Make model and provider selection explicit, with room for task-based model routing later.
- Preserve agent tools, sessions, permissions, MCP/plugin integrations, and project context.
- Add reliable deployment and build workflows without exposing provider API keys to the browser.
- Explore Android packaging only after the web/server experience is stable and its platform constraints are verified.

## Current status

This repository currently contains the upstream OpenCode codebase. The adaptation is in progress; goals above are the target direction, not a claim that every feature is already implemented.

## Development

This is a Bun workspaces monorepo. Use the version declared in `package.json` and follow the upstream contributor/build documentation before running scripts.

```bash
bun install
bun run dev
```

For package-specific commands and platform requirements, inspect the relevant package README and scripts. The root `test` script intentionally exits with a message; run the supported package-level tests instead.

## Security

- Keep API keys in server-side environment variables or the app's secure provider settings.
- Never commit real API keys, access tokens, passwords, or production secrets.
- Treat shell execution, file modification, network access, and deployment as permission-sensitive operations.
- Review generated code and destructive commands before applying them to important projects.

## Upstream and license

This project is based on [anomalyco/opencode](https://github.com/anomalyco/opencode). The upstream MIT license and required copyright notices are retained. See [LICENSE](./LICENSE) and the upstream [contributing guide](./CONTRIBUTING.md).

See [docs/CLAUDE-CODE-ROADMAP.md](./docs/CLAUDE-CODE-ROADMAP.md) for the adaptation plan.
