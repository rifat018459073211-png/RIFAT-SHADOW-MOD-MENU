# RIFAT SHADOW MOD MENU

Minecraft Bedrock Android-এর জন্য Purple/Black Floating Utility Menu এবং
নিজস্ব Bedrock Dedicated Server-এর জন্য অনুমতিনির্ভর integration project।

## Android APK
- Draggable floating R button এবং categorized menu
- HOME, PLAYER, MOVEMENT, VISUAL, TELEPORT, SERVER, SETTINGS tabs
- বর্তমানে gameplay toggles placeholder; এগুলো Minecraft-এ বাস্তব প্রভাব ফেলে না
- Build: GitHub Actions-এর `RIFAT-SHADOW-MOD-MENU-debug` artifact

## Termux Backend foundation
`backend/`-এ Python standard-library API broker আছে:
- APK token দিয়ে command queue-তে অনুরোধ পাঠায়
- BDS token দিয়ে অনুমোদিত server add-on queued request poll করে
- BDS add-on result ফেরত দিতে পারে
- SQLite-এ queue রাখা হয়
- Action allowlist আছে; backend shell command execute করে না

Setup এবং API details: [backend/README.md](backend/README.md)

## Important security and compatibility notes
- এই project কোনো অন্য World-এর operator/admin permission বা anti-cheat bypass করে না।
- God Mode, Flight, Speed, Jump Boost, Teleport, Auto Heal ইত্যাদি কেবল নিজের
  World/Server-এ server-side permission/configuration দিয়ে অনুমোদিত হলে কার্যকর হবে।
- অন্যের World-এ server add-on বা অনুমোদন না থাকলে server-authoritative gameplay
  পরিবর্তন করা যাবে না।
- Zoom, Fullbright, X-Ray-এর মতো visual feature আলাদা client-side implementation
  বা compatible resource pack চাইতে পারে।
- Backend foundation তৈরি হয়েছে, কিন্তু APK ↔ Backend integration এবং BDS Script
  API add-on এখনো সম্পূর্ণ হয়নি। কোনো feature বাস্তবে যুক্ত না হওয়া পর্যন্ত
  সেটিকে working feature বলা যাবে না।

## Totem and Shadow Storage scope
- Totem Mode uses the normal Minecraft Totem of Undying mechanic; it does not create unlimited totems or bypass server-authoritative death rules.
- Shadow Storage menu entries are UI placeholders until a compatible world/server storage integration is implemented. The app must not claim items were stored or withdrawn without server confirmation.

## Project phases
1. Android floating menu UI
2. Client-side visual utilities (যেখানে Bedrock Android সমর্থন করে)
3. Termux API broker
4. BDS add-on with server-side permission checks
5. APK/backend/server integration and testing

## Android ↔ Backend connection (initial implementation)
- The app now has a backend URL field (defaults to `http://127.0.0.1:8787`).
- **TEST BACKEND CONNECTION** calls `GET /health`.
- **SEND PLAYER STATUS TEST** submits an authenticated `player_status` request using the APK token entered for that session.
- The backend URL is saved locally; the APK token is not persisted.
- A queued request is not a completed Minecraft action. A Bedrock server add-on is still required.
- Local HTTP is permitted only for loopback addresses. Use HTTPS for a remote backend.

See [API documentation](docs/API.md).


## Shadow Storage item blueprint
The Android STORAGE tab lists a proposed survival kit:
- Netherite armor set: Protection IV, Unbreaking III, Mending
- Purple/black custom armor appearance (resource-pack cosmetic)
- Netherite sword: Sharpness V, Looting III, Fire Aspect II, Unbreaking III, Mending
- Elytra: Unbreaking III, Mending
- One vanilla Totem of Undying
- Flint and Steel (Minecraft lighter); enchantment compatibility depends on Bedrock version
- Auto Heal is a player/server feature, not an item enchantment

This is a blueprint only. It does not create, store, or transfer items. Real item delivery/storage needs a compatible Behavior Pack installed in a world/server where the owner has enabled the required permissions. Mending repairs gear using XP; it does not heal player health.
