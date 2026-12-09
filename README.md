# RIFAT SHADOW MOD MENU

Minecraft Bedrock Android-এর জন্য Purple/Black Floating Utility Menu project।

## বর্তমানে বাস্তবে চালু থাকা অংশ
- Android overlay permission দেওয়া থাকলে Floating R button দেখায়।
- R button drag করে সরানো যায়।
- Floating button-এর অবস্থান Android app preferences-এ স্বয়ংক্রিয়ভাবে সংরক্ষিত হয়।
- R button tap করলে menu খোলে/বন্ধ হয়।
- Menu-তে বর্তমানে কার্যকর local app feature-গুলোর তথ্য দেখানো হয়।
- MainActivity থেকে Termux backend-এর `GET /health` পরীক্ষা করা যায়।
- MainActivity থেকে authenticated `player_status` test request queue করা যায়।

## বর্তমানে যা নেই
- Minecraft-এর আসল player health, inventory বা coordinates পড়া।
- Minecraft item store/withdraw বা death-এর পর item restore।
- God Mode, Flight, Speed, Auto Heal, Teleport, X-Ray বা অন্য gameplay modification।
- Compass, Ping monitor, Resource Pack import/activation বা Fullbright implementation।
- অন্য server-এর permission, operator status বা anti-cheat পরিবর্তন।

এই unsupported/placeholder feature-গুলো APK menu থেকে সরানো হয়েছে; এগুলোকে কার্যকর বলে দেখানো হয় না।

## Backend foundation
`backend/`-এ Python standard-library API broker আছে:
- `GET /health` service health জানায়।
- APK token দিয়ে শুধু `player_status` test request queue করা যায়।
- BDS token দিয়ে server add-on queue poll করতে পারে; তবে এই repository-তে compatible gameplay add-on নেই।
- Backend shell command চালায় না এবং নিজে Minecraft পরিবর্তন করে না।

Setup এবং API details: [backend/README.md](backend/README.md)

## Security and compatibility
- অন্যের World/Server-এ operator/admin permission বা anti-cheat bypass করা হয় না।
- Server-authoritative gameplay এবং আসল item storage-এর জন্য server owner-এর অনুমোদিত integration প্রয়োজন।
- Backend health check সফল হওয়া মানে Minecraft connected বা gameplay control active—এমন নয়।
- Local HTTP শুধু loopback-এর জন্য; remote backend হলে HTTPS ব্যবহার করতে হবে।
- কোনো feature বাস্তবে implement ও test না হওয়া পর্যন্ত সেটিকে working feature বলা যাবে না।

## Build
GitHub Actions workflow `.github/workflows/build.yml` থেকে Debug APK build হয়।
