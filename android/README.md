# VELTARA Android (0.1.0-dev)

নেটিভ Kotlin + Jetpack Compose অ্যাপ। এটি **প্রথম development version**, release নয়।
বর্তমান যাচাইয়ের ফল: [STATUS.md](STATUS.md)

## ফোন থেকেই APK নামানো ও install
1. GitHub-এ এই repository → **Actions** → **Android** → সবচেয়ে নতুন সবুজ (সফল) run খুলুন। (Browser-এ GitHub-এ login করে "Desktop site" লাগতে পারে।)
2. নিচে **Artifacts** থেকে `veltara-debug-apk` নামান, ZIP extract করুন।
3. `app-debug.apk` খুলুন; Android চাইলে ওই file manager-কে "Install unknown apps" অনুমতি দিন (install শেষে বন্ধ করে দিতে পারেন)।
4. Android 8.0 বা তার পরের ফোন লাগবে।

প্রতিটি CI build-এর debug signature আলাদা, তাই নতুন build install করার আগে পুরনোটি uninstall করতে হবে (**এতে অ্যাপের data মুছে যাবে** — আগে project export করুন)।

## AI provider যোগ করা
Settings → Base URL (`…/v1` পর্যন্ত), model-এর নাম, API key → Save → Test।
OpenAI-compatible streaming `/chat/completions` যে server দেয়, সেটি লাগবে। কোনো key অ্যাপ বা repository-তে দেওয়া নেই।
HTTP শুধু `127.0.0.1` / `localhost`-এ (যেমন Termux-এ চলা model server) চলে; বাকি সব HTTPS।

## Voice command উদাহরণ
`Task Center খোলো` · `Open Code Studio` · `Browser workspace খোলো` · `এই কাজ pause করো` · `আমার project দেখাও` · `Home-এ ফিরে যাও`
উপরের mic button চেপে ধরে বলুন, বা একই panel-এ লিখুন।

## Build (computer বা CI)
JDK 17 ও Android SDK 35 লাগবে:
```sh
cd android
./gradlew :core:test :app:lintDebug :app:assembleDebug
```
Version: Gradle 8.11.1, AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, min SDK 26, target SDK 35।
এগুলো ইচ্ছা করে সর্বশেষ নয়, পরস্পরের সাথে মানানসই একটি পুরনো set; পরে upgrade করা যায়।

## কাঠামো
| অংশ | কাজ |
|---|---|
| `core/` | খাঁটি Kotlin: task state machine, storage, project ফাইলের সীমানা, voice command, browser policy, `ModelProvider` |
| `app/` | Compose UI, ViewModel, Keystore, speech recognizer, WebView |

Future SPIDER Brain বা অন্য provider `ModelProvider` interface implement করে যোগ হবে।
Coding, agent ও browser automation পরে আলাদা module হিসেবে আসবে।
