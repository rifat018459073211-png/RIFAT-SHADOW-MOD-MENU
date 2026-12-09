# RIFAT SHADOW Backend (Termux)

A small Python standard-library command broker for the Android APK and an
**authorized** Minecraft Bedrock Dedicated Server (BDS) add-on.

It does not exploit worlds, bypass operator permissions, execute shell
commands, or directly change Minecraft state. The BDS add-on must independently
check the player, world configuration, and permissions before applying an action.

## Termux setup

```sh
pkg update && pkg install python
cd ~/RIFAT-SHADOW-MOD-MENU/backend
export SHADOW_APK_TOKEN='replace-with-a-long-random-secret'
export SHADOW_BDS_TOKEN='use-a-different-long-random-secret'
export SHADOW_HOST='127.0.0.1'
export SHADOW_PORT='8787'
python server.py
```

Generate secrets with Python:

```sh
python -c "import secrets; print(secrets.token_urlsafe(32))"
```

Use a different secret for the APK and BDS. Do not commit real secrets to GitHub
or share them in screenshots. The default bind address is loopback, so the API
is reachable only from the same device until you deliberately configure a
trusted private network/tunnel. Do not expose this development server directly
to the public internet.

## API

All POST bodies are JSON. Send tokens in an HTTP header:
`Authorization: Bearer YOUR_TOKEN`.

- `GET /health` — basic health check (no secret).
- `POST /api/command` — APK token; body: `{"action":"player_status","payload":{}}`.
- `GET /api/poll` — BDS token; returns queued commands.
- `POST /api/result` — BDS token; body: `{"id":"COMMAND_ID","result":{"ok":true}}`.

Only the action names in `ALLOWED_ACTIONS` are accepted. Add new action names
only when the BDS add-on implements them with server-side permission checks.
The SQLite database is created automatically as `shadow_queue.sqlite3`.

## Current limitation

This is the backend foundation only. The Android APK is not yet wired to these
endpoints, and a BDS Script API add-on/polling client is not yet included.
Do not treat queued commands as successful until the server add-on returns a
result. X-Ray/Fullbright/Zoom are client-side visual features and require their
own compatible implementation; they are not server commands.
