---
description: "External session sources: contributes.sessions (new sessions.invoke protocol) and legacy sessionSources, handlers, response shapes, host.sessions/sessionSource push APIs, limits and timeout errors."
---

# External Session Source Protocol

A plugin can connect external services (remote hosts, third-party chats) into the AiVerse sidebar. Two protocols are supported side by side. Sources: `domain/PluginManifestParser.kt`, `domain/session/PluginSessionModels.kt`, `runtime/PluginSessionSourceService.kt`, `runtime/PluginSessionHostService.kt`, `runtime/PluginSessionRegistry.kt`, SDK `types/host.d.ts`.

| Contribution | Protocol | Invocation | Status |
|---|---|---|---|
| `contributes.sessionSources` | legacy | `ui.invoke` / `params.handler` | Kept |
| `contributes.sessions` | new | `sessions.invoke` / `params.handler` | Added; SDK accepts `sessions.invoke` |

A plugin may declare both kinds; each gets its own group.

## 1. New `contributes.sessions`

### Manifest shape

```json
{
  "contributes": {
    "sessions": [
      {
        "id": "remote",
        "title": { "default": "Remote Agents", "zh-CN": "Remote Agents" },
        "description": "Optional description",
        "handlers": {
          "refresh": "sessions.refresh",
          "readMessages": "sessions.read",
          "watchMessages": "sessions.watch",
          "readAttachment": "sessions.attachment",
          "createSession": "sessions.create",
          "deleteSession": "sessions.delete",
          "renameSession": "sessions.rename",
          "pinSession": "sessions.pin"
        }
      }
    ]
  }
}
```

- `sessions` holds at most **32** items. Each item allows only `id`, `title`, `description`, `handlers`; unknown keys fail with `UNSUPPORTED_FIELD`.
- `id` matches `^[A-Za-z][A-Za-z0-9_-]{0,63}$` and is unique in the array. Full `sourceKey` is `<pluginId>:<localId>`; host session id is `<sourceKey>|<rawSessionId>`.
- `title` is a required localized text ≤ 80; `description` optional ≤ 600, defaults to empty.
- `handlers` is required and allows only these 8 keys; names match `^[A-Za-z][A-Za-z0-9_.-]{0,63}$`:
  - **`readMessages` is required** (the host reads paged history through it).
  - Optional: `refresh`, `watchMessages`, `readAttachment`, `createSession`, `deleteSession`, `renameSession`, `pinSession`.
- `sessions` is process-backed: a non-empty declaration requires `runtime`. Use `engines.pluginApi: "^1.1.0"`; older hosts reject `sessions` as an unknown contribution.

### Host calls

JSON-RPC `method: "sessions.invoke"` with `params: { handler, args }`; SDK `definePlugin()` supports it. Every handler receives `sourceId` (local id) and `sourceKey` (`<pluginId>:<localId>`). `sessionId` is the raw id with the `<sourceKey>\|` prefix stripped.

| Handler | When called | Args | Return / current behavior |
|---|---|---|---|
| `refresh` | When the host refreshes the session list (20 s timeout) | `{sourceId, sourceKey}` | If it returns `{sessions:[...]}` and non-empty, replaces that source's session list. Omitting `refresh` is allowed; the plugin may push updates proactively |
| `readMessages` | Opening / paging conversation history (60 s timeout) | `{sourceId, sourceKey, sessionId, cursor?, maxMessages}`; `maxMessages` clamped 1–100 | `{messages | items: [...], sessionId?, title?, status?, hasMore?, nextCursor?}` |
| `watchMessages` | Once when starting to follow a session (60 s timeout) | `{sourceId, sourceKey, sessionId}` | Host currently **ignores the return value**; the call is only a notification. Push incremental updates via `host.sessions.*` or refresh with `readMessages`. `ExternalSessionWatchEvent` / `afterCursor` in SDK types are not wired into the host yet |
| `readAttachment` | Reads an attachment block from loaded messages (the block needs a stable `id`) | `{sourceId, sourceKey, sessionId, messageId, attachmentId, offset?, maxBytes?}` | `{data, offset, size, eof, mimeType}` (`data` is Base64; chunk default/max 256 KiB, attachment max 32 MiB) |
| `createSession` | Creates an external session | `{sourceId, sourceKey, title?}` | Returns `{session}` or a session object; sidebar updates |
| `deleteSession` | Deletes an external session | `{sourceId, sourceKey, sessionId}` | Returns `{ok?}`/`{deleted?}`; sidebar removes it and its persisted workflow overlay messages are deleted |
| `renameSession` | Renames an external session | `{sourceId, sourceKey, sessionId, title}` | Returns `{session?}`; sidebar updates title |
| `pinSession` | Pins/unpins an external session | `{sourceId, sourceKey, sessionId, pinned}` | Returns `{session?}`; sidebar updates pin state |

> The new `sessions` path now supports listing, history, attachment reads, and session management; `watchMessages` remains a notification call whose return value is ignored. Sending in new `sessions` opens with `PLUGIN_SESSION_SEND_UNSUPPORTED`; only legacy `sessionSources` supports `sendMessage` / `interruptSession`.
>
> `readAttachment` only accepts attachment blocks from already-loaded messages in the current source and session. Each attachment block must provide a stable `id` (≤ 256 chars) and may declare total bytes in `size`; otherwise the host accumulates chunks and rejects attachments over 32 MiB. The host never accepts plugin-supplied `path` / `url` and never reuses caches across sessions. The chat UI maps external historical attachments to real attachment cards; clicking reads chunks of 256 KiB and verifies session identity, invalidating caches after a session switch, source removal, or plugin version change. When `readAttachment` is absent, the attachment lacks an `id`, or the source cannot read attachments, it stays as the text fallback `[Attachment: file name]`.

### Session summary and page format

Each `sessions` entry in a `refresh` response may provide:

| Field | Meaning |
|---|---|
| `sessionId` / `id` | Raw session id (`<sourceKey>\|` prefix stripped automatically) |
| `title` | Displays "…" when absent |
| `status` | Defaults to `running` / `idle` from `running`; `running: true` wins |
| `updatedAt` | Millisecond timestamp |
| `group` | Default built from `hostName · workspaceTitle · sourceTitle` |
| `hostName` / `workspaceTitle` | Used for default grouping |
| `capabilities` | String array passed through to UI |
| `providerId` / `model` / `executionMode` | Passed through |
| `workflowId` | Optional plugin workflow id bound to the external session (trimmed, ≤ 200 chars). Takes effect only when registered on the host and owned by the session's plugin; otherwise the session falls back to unbound |
| `mode` | Optional current mode `BUILD` / `PLAN` / `AUTO` / `EXPERT` (trimmed, case-insensitive; invalid values ignored). Used as the initial mode when opening the session; defaults to `BUILD` when absent |
| `reasoningEffort` | Optional reasoning effort `NONE` / `AUTO` / `MINIMAL` / `LOW` / `MEDIUM` / `HIGH` / `XHIGH` / `MAX` (trimmed, case-insensitive). Used as the initial effort when opening the session; defaults to `MEDIUM` when absent or invalid |
| `isPinned` / `pinned` | Pinned flag |

`readMessages` responses are normalized by `parsePage`:

- `messages` (or `items`): each item needs at least `id` and `role` (default `assistant`), optional `createdAt?`, `status?` (default `done`), `blocks?`.
- Without `blocks`, flat fields are converted into blocks: `reasoning?`, `content` / `text`, `toolCalls?: [{id|callId, name, status, arguments|args, result|output}]`, `toolResult?`.
- Block types: `text`; `reasoning` / `thinking`; `tool` / `tool_call`; `attachment` / `file` / `image` (`kind?`, `name?`/`fileName?`, `mimeType?`, `path?`/`url?`, `id?`, `size?`); `notice` / `system` / `info`; unknown types carrying `text` become text blocks. `id` is the stable attachment ID and `size` is optional total bytes; reading an attachment must use `id`, never `path` / `url`.
- Response returns `sessionId`, `title` (also `session.title`), `status` (also `session.status`), `hasMore`, `nextCursor`.

### Binding a plugin workflow and mode

- An external session can pre-bind a workflow through `workflowId` in its summary or switch it from the chat header workflow menu; the host accepts only registered workflows declared by the session's own plugin and ignores unknown or cross-plugin ids. Switching updates the source's session record.
- With a valid bound workflow, sending is executed by the host workflow (not `sendMessage` / remote-provider streaming): loaded history is mapped to `recentMessages` and workflow events are projected live. User prompts, assistant messages and tool messages are written to the host overlay store, merged and deduplicated with the plugin page replay by message id or same role + same content when reopening the session (persisted-only user prompts are inserted back before their assistant reply by timestamp), and one `chat.messages.changed` is emitted after the turn ends. Deleting the external session or uninstalling the plugin also cleans up the corresponding overlay messages. See [Plugin Agent Workflows](/en/advanced/plugin/workflows#session-binding-and-execution).
- When the bound workflow declares `capabilities.attachments: false` (or omits it), adding attachments to the external session or sending them is rejected while the input draft and pending attachments are preserved; only workflows with `attachments: true` receive attachment descriptors and can read content via `host.workflows.readAttachment`.
- An external session's current mode prefers the `mode` field in its summary (defaults to `BUILD` when absent or invalid). Switching mode in chat updates the active session summary and emits `chat.mode.changed` with the real previous mode and `source = user`.
- An external session's current reasoning effort prefers the `reasoningEffort` field in its summary (defaults to `MEDIUM` when absent or invalid). Switching reasoning effort in chat updates the active session summary and emits `chat.reasoning_effort.changed` with the real previous effort, the new effort, `sessionSource = external`, and `pluginId` / `sourceKey`.

### Pushing UI state: `host.sessionSource.*` / `host.sessions.*`

Both names map to the same implementation and validate that `sourceId` is an enabled `sessionSources` **or** `sessions` entry (`sourceKey` also accepted; the last segment is used):

| Method | Args | Meaning |
|---|---|---|
| `host.sessions.upsert` | `{sourceId, sessions | items}` | Add or replace the listed sessions by `sessionId`, preserving other sessions; up to 1000 items; returns `{ok, count}` |
| `host.sessions.replaceAll` / `host.sessionSource.setSessions` | `{sourceId, sessions | items}` | Replace the source's session list; up to 1000 items; returns `{ok, count}` |
| `host.sessions.remove` | `{sourceId, sessionIds}` | Remove given sessionIds and delete their persisted workflow overlay messages |
| `host.sessions.setLoading` / `host.sessionSource.setLoading` | `{sourceId, loading}` | Source loading state |
| `host.sessions.setError` / `host.sessionSource.setError` | `{sourceId, error}` | Source error text (≤ 1000 chars) |
| `host.sessions.setThinking` / `host.sessionSource.setThinking` | `{sourceId, sessionId, visible, text?}` | "Thinking" label (≤ 200, default "…") |
| `host.sessionSource.setMessages` | `{sourceId, sessionId, page: {messages: [...], ...}, revision?}` | Publish a whole message page as a `snapshot` event; > 100 messages or serialized > 4 MiB → `PARAM_INVALID` |
| `host.sessionSource.pushEvent` | `{sourceId, sessionId, type, ...}` | `type` only `tool-start` / `tool-output` / `tool-end` / `message` / `turn-end`; `tool-*` requires `callId`; total > 1 MiB rejected |
| `host.sessions.requestQuestion` / `cancelQuestion` | see [host API](/en/advanced/plugin/host-api) | Native structured question card |

SDK `index.ts` exports a typed `sessions` helper: `sessions.upsert(sourceId, sessions)`, `remove(sourceId, sessionIds)`, `replaceAll(sourceId, sessions)`, `setLoading(sourceId, loading)`, `setError(sourceId, error?)`, `setThinking(sourceId, sessionId, visible, text?)`, `requestQuestion(params)`, `cancelQuestion(params)`; `host.sessionSource.setMessages` / `pushEvent` correspond to SDK `sessionSource.setMessages(options)` / `sessionSource.pushEvent(options)`.

## 2. Legacy `contributes.sessionSources`

```json
{
  "id": "remote",
  "title": { "default": "Remote" },
  "handlers": {
    "listSessions": "sessions.list",
    "readSession": "sessions.read",
    "refresh": "sessions.refresh",
    "sendMessage": "sessions.send",
    "interruptSession": "sessions.interrupt",
    "createSession": "sessions.create"
  }
}
```

- Only `id`, `title`, `handlers` are allowed; handlers only `listSessions`, `readSession`, `sendMessage`, `interruptSession`, `createSession`, `refresh`, with `listSessions` and `readSession` required. Up to 64 items.
- The host calls these with `ui.invoke` via `params.handler`; args:
  - `listSessions`: `{offset: 0, limit: 200}` → `{sessions:[...], errors?:[...]}`.
  - `readSession`: `{sessionId, cursor?, maxMessages}` → same page structure as above.
  - `refresh`: `{sourceId}` (20 s timeout); the plugin then pushes via `host.sessionSource.setSessions`.
  - `sendMessage`: `{sessionId, message, operationId, attachments?}`; text ≤ 32,000 chars, up to 8 attachments; returns acceptance; the plugin fetches/pushes content afterwards.
  - `interruptSession`: `{sessionId}`.
- Legacy live-follow calls `sessionSource.follow` (`{sessionId}`) and `sessionSource.unfollow` on leave; they are not declared in the manifest.
- `createSession`: called with `{title?}`; returns `{session}` or a session object and updates the sidebar group (shared implementation with the new `sessions` path).
- Push APIs are shared with the new protocol above.

## Timeouts and errors

| Case | Timeout / behavior |
|---|---|
| `refresh` | 20 s; failure writes `PLUGIN_SESSION_REFRESH_FAILED:<reason>` to source error |
| `readAttachment` | 30 s |
| Other new handlers, legacy handlers | 60 s |
| Legacy source without `refresh` | Error `PLUGIN_SESSION_REFRESH_UNSUPPORTED`; new `sessions` may omit it |
| Source missing / plugin disabled | `PLUGIN_SESSION_SOURCE_NOT_FOUND` / `PLUGIN_INACTIVE` |
| New session `sendMessage` | `PLUGIN_SESSION_SEND_UNSUPPORTED` |
| Legacy without `sendMessage` / `interruptSession` | `PLUGIN_SESSION_SEND_UNSUPPORTED` / `PLUGIN_SESSION_INTERRUPT_UNSUPPORTED` |
| Invalid response (not an object) | `PLUGIN_SESSION_INVALID_RESPONSE` |

After a plugin is disabled, its sources disappear from the list and external messages are no longer written to the Room database; switching plugin version or reinstalling rebuilds that source group.
