#!/usr/bin/env python3
"""RIFAT SHADOW MOD MENU - minimal authenticated command broker.

This service never executes shell commands or modifies Minecraft directly.
A separately installed, authorized Bedrock server add-on must poll the queue
and decide whether a requested action is permitted in that world.
"""
import hashlib
import hmac
import json
import os
import secrets
import sqlite3
import time
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import urlparse

ROOT = Path(__file__).resolve().parent
DB_PATH = Path(os.environ.get("SHADOW_DB", ROOT / "shadow_queue.sqlite3"))
HOST = os.environ.get("SHADOW_HOST", "127.0.0.1")
PORT = int(os.environ.get("SHADOW_PORT", "8787"))
APK_TOKEN = os.environ.get("SHADOW_APK_TOKEN", "")
BDS_TOKEN = os.environ.get("SHADOW_BDS_TOKEN", "")
MAX_BODY = 16 * 1024
ALLOWED_ACTIONS = {
    "player_status", "set_effect", "set_flight", "safe_teleport",
    "auto_heal", "get_coordinates", "get_world_info"
}


def connect_db():
    db = sqlite3.connect(DB_PATH, timeout=10)
    db.row_factory = sqlite3.Row
    db.execute("""
        CREATE TABLE IF NOT EXISTS commands (
            id TEXT PRIMARY KEY,
            action TEXT NOT NULL,
            payload TEXT NOT NULL,
            status TEXT NOT NULL DEFAULT 'queued',
            result TEXT,
            created_at INTEGER NOT NULL,
            updated_at INTEGER NOT NULL
        )
    """)
    db.commit()
    return db


def valid_token(header, expected):
    if not expected:
        return False
    supplied = header.removeprefix("Bearer ").strip()
    return hmac.compare_digest(
        hashlib.sha256(supplied.encode()).digest(),
        hashlib.sha256(expected.encode()).digest()
    )


class Handler(BaseHTTPRequestHandler):
    server_version = "RifatShadowBackend/0.1"

    def log_message(self, fmt, *args):
        print("%s - %s" % (self.address_string(), fmt % args))

    def send_json(self, code, data):
        raw = json.dumps(data, ensure_ascii=False).encode()
        self.send_response(code)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(raw)))
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(raw)

    def read_json(self):
        try:
            length = int(self.headers.get("Content-Length", "0"))
        except ValueError:
            raise ValueError("Invalid Content-Length")
        if length < 1 or length > MAX_BODY:
            raise ValueError("Request body missing or too large")
        data = json.loads(self.rfile.read(length))
        if not isinstance(data, dict):
            raise ValueError("JSON object required")
        return data

    def do_GET(self):
        path = urlparse(self.path).path
        if path == "/health":
            return self.send_json(200, {"ok": True, "service": "RIFAT SHADOW", "time": int(time.time())})
        if path == "/api/poll":
            if not valid_token(self.headers.get("Authorization", ""), BDS_TOKEN):
                return self.send_json(401, {"ok": False, "error": "BDS authentication required"})
            with connect_db() as db:
                rows = db.execute(
                    "SELECT id, action, payload, created_at FROM commands WHERE status='queued' ORDER BY created_at LIMIT 10"
                ).fetchall()
                ids = [r["id"] for r in rows]
                if ids:
                    db.executemany("UPDATE commands SET status='sent', updated_at=? WHERE id=?",
                                   [(int(time.time()), item) for item in ids])
                return self.send_json(200, {"ok": True, "commands": [
                    {"id": r["id"], "action": r["action"], "payload": json.loads(r["payload"]),
                     "created_at": r["created_at"]} for r in rows
                ]})
        return self.send_json(404, {"ok": False, "error": "Not found"})

    def do_POST(self):
        path = urlparse(self.path).path
        if path == "/api/command":
            if not valid_token(self.headers.get("Authorization", ""), APK_TOKEN):
                return self.send_json(401, {"ok": False, "error": "APK authentication required"})
            try:
                data = self.read_json()
                action = data.get("action")
                payload = data.get("payload", {})
                if action not in ALLOWED_ACTIONS:
                    return self.send_json(400, {"ok": False, "error": "Action is not in the allowlist"})
                if not isinstance(payload, dict):
                    return self.send_json(400, {"ok": False, "error": "payload must be an object"})
                command_id = secrets.token_urlsafe(16)
                now = int(time.time())
                with connect_db() as db:
                    db.execute(
                        "INSERT INTO commands(id, action, payload, created_at, updated_at) VALUES(?,?,?,?,?)",
                        (command_id, action, json.dumps(payload), now, now)
                    )
                return self.send_json(202, {"ok": True, "id": command_id, "status": "queued"})
            except (ValueError, json.JSONDecodeError) as exc:
                return self.send_json(400, {"ok": False, "error": str(exc)})

        if path == "/api/result":
            if not valid_token(self.headers.get("Authorization", ""), BDS_TOKEN):
                return self.send_json(401, {"ok": False, "error": "BDS authentication required"})
            try:
                data = self.read_json()
                command_id = data.get("id")
                result = data.get("result")
                if not isinstance(command_id, str) or not isinstance(result, dict):
                    return self.send_json(400, {"ok": False, "error": "id and result object required"})
                with connect_db() as db:
                    cur = db.execute(
                        "UPDATE commands SET status='completed', result=?, updated_at=? WHERE id=?",
                        (json.dumps(result), int(time.time()), command_id)
                    )
                    if cur.rowcount == 0:
                        return self.send_json(404, {"ok": False, "error": "Command not found"})
                return self.send_json(200, {"ok": True})
            except (ValueError, json.JSONDecodeError) as exc:
                return self.send_json(400, {"ok": False, "error": str(exc)})
        return self.send_json(404, {"ok": False, "error": "Not found"})


if __name__ == "__main__":
    if not APK_TOKEN or not BDS_TOKEN:
        raise SystemExit("Set SHADOW_APK_TOKEN and SHADOW_BDS_TOKEN before starting.")
    connect_db().close()
    print(f"RIFAT SHADOW backend listening on http://{HOST}:{PORT}")
    print("Keep HOST=127.0.0.1 unless you have configured a trusted private tunnel/firewall.")
    ThreadingHTTPServer((HOST, PORT), Handler).serve_forever()
