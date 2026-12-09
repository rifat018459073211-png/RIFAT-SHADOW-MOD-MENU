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

## Project phases
1. Android floating menu UI
2. Client-side visual utilities (যেখানে Bedrock Android সমর্থন করে)
3. Termux API broker
4. BDS add-on with server-side permission checks
5. APK/backend/server integration and testing
