# RIFAT SHADOW API

## Local development
Run the Termux backend on the same Android device at `http://127.0.0.1:8787`.
The Android app allows cleartext HTTP only for loopback hosts. For a remote
backend, use HTTPS; do not enable global cleartext traffic.

## Health
`GET /health` returns service health. It does not prove a Minecraft add-on is connected.

## Queue a command
`POST /api/command` requires the APK token in
`Authorization: Bearer YOUR_APK_TOKEN` and JSON:
```json
{"action":"player_status","payload":{}}
```
A 202 response means only that the command was queued, not executed. A trusted
Bedrock add-on must poll, validate player permissions, execute supported
actions, and post a result.

## Current scope
The Android app can check backend health and submit an authenticated
`player_status` request. It does not yet identify a Minecraft player, poll
command results, or control gameplay. Never embed production tokens in the APK
or commit them to Git.
