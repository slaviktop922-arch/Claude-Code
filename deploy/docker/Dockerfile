# Build the self-contained Linux server and embed the customized Claude Code web UI.
FROM oven/bun:1.3.14 AS build

WORKDIR /workspace

RUN apt-get update \
    && apt-get install -y --no-install-recommends ca-certificates curl git python3 make g++ \
    && rm -rf /var/lib/apt/lists/*

# node-gyp's Bun-invoked downloader can fail while extracting Node headers.
# Fetch the exact headers with the system tar and make node-gyp use them locally.
ARG NODE_HEADERS_VERSION=24.3.0
RUN mkdir -p /opt/node-headers \
    && curl -fsSL "https://nodejs.org/dist/v${NODE_HEADERS_VERSION}/node-v${NODE_HEADERS_VERSION}-headers.tar.gz" \
       | tar -xz --strip-components=1 -C /opt/node-headers
ENV npm_config_nodedir=/opt/node-headers

COPY . .

RUN bun install

ENV OPENCODE_CHANNEL=prod
RUN bun run --cwd packages/opencode build --single --skip-install

# Runtime image: keep only the compiled server and tools needed by coding sessions.
FROM oven/bun:1.3.14 AS runtime

RUN apt-get update \
    && apt-get install -y --no-install-recommends ca-certificates git bash ripgrep \
    && rm -rf /var/lib/apt/lists/*

ENV HOME=/var/lib/claude-code \
    XDG_DATA_HOME=/var/lib/claude-code/.local/share \
    XDG_CONFIG_HOME=/var/lib/claude-code/.config \
    XDG_CACHE_HOME=/var/lib/claude-code/.cache \
    XDG_STATE_HOME=/var/lib/claude-code/.local/state \
    OPENCODE_DISABLE_AUTOUPDATE=true

WORKDIR /var/lib/claude-code/workspace
RUN mkdir -p /var/lib/claude-code/workspace

COPY --from=build /workspace/packages/opencode/dist/opencode-linux-x64/bin/opencode /usr/local/bin/claude-code

EXPOSE 10000

CMD ["sh", "-c", "exec /usr/local/bin/claude-code serve --hostname 0.0.0.0 --port $PORT"]
