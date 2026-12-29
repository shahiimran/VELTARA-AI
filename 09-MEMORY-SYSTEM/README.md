# Memory architecture

## Data model
Conversation(id, title, timestamps); Message(id, conversation_id, role, content, created_at, provider_status).
MemoryEntry(id, user_id, category, value, source_message_id, consent_at, updated_at, expiry).
ProjectNote(id, project_id, text, source, updated_at).
Do not record private identifiers, credentials, sensitive personal facts or screen observations automatically.

## Behavior
- Session history can be kept locally with a clear delete/export control.
- Durable personal memory is opt-in, with user-visible saved items, edit/delete and disable controls.
- Save only useful non-sensitive preferences explicitly requested. Use project notes for technical context instead of collecting personal data.
- Retrieval by relevant project/conversation; limit size and inject only needed entries.
- Prevent cross-project and cross-user leakage. Do not send saved memory to model unless relevant and authorized for the chosen provider.

## Storage
App-local Room/SQLite with app-private files; protect secrets using platform credential storage. Backend optional, authenticated and deletion-aware. Use retention settings; exclude raw audio/screenshots by default.
Tests: opt-out prevents durable memory, deletion removes retrieval, wrong user/project inaccessible, export contains only user-selected categories.
