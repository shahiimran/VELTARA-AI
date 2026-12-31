# VELTARA Android (0.3.0-dev)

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
OpenAI-compatible streaming `/chat/completions` যে server দেয়, সেটি লাগবে।
- **Gemini:** Settings-এ **Gemini (online)** চাপুন, [Google AI Studio](https://aistudio.google.com/apikey) থেকে নেওয়া নিজের key দিন, Save → Test। আসল key দিয়ে এখনো যাচাই করা হয়নি। Model-এর নাম বদলে গেলে ঘরে নতুন নাম লিখুন।
- **Offline:** app-এর ভিতরে কোনো model নেই। ফোনে আলাদা server (যেমন Termux-এ llama.cpp, port 8080) চালালে **ফোনের local server** চাপুন। এটিও যাচাই করা হয়নি।
 কোনো key অ্যাপ বা repository-তে দেওয়া নেই।
HTTP শুধু `127.0.0.1` / `localhost`-এ (যেমন Termux-এ চলা model server) চলে; বাকি সব HTTPS।

## Phone control (ধাপ ১)
Voice দিয়ে অন্য app খোলা, tap, scroll, back, home, recent apps ও লেখা। AI provider বা API key লাগে না।

**চালু করা:**
1. VELTARA-র উপরের mic button থেকে একবার microphone permission দিন।
2. Android 13+ এ sideload করা app-এর জন্য: VELTARA → Settings → Phone control → **App info** → ⋮ → **Allow restricted settings** (option-টি সাধারণত একবার Accessibility চালু করার চেষ্টা করার পর দেখা যায়)।
3. **Accessibility settings** → VELTARA Phone control → On।
4. ভাসমান 🎤 চেপে বলুন। ■ = থামাও, ✕ = phone control পুরো বন্ধ।

**Command:** `YouTube খোলো` · `Search এ ক্লিক করো` · `নিচে যাও` · `উপরে যাও` · `পিছনে যাও` · `হোমে যাও` · `লেখো আমি আসছি` · `থামো`

**বারবার scroll:** `Instagram খুলে Reels scroll করতে থাকো` · `YouTube Shorts scroll করতে থাকো` · `৫ সেকেন্ড পর পর scroll করতে থাকো` · `৩ মিনিট auto scroll`।
থামাতে ■ বা 🎤 চাপুন। না চাপলে ১০ মিনিটে থামে (বললে সর্বোচ্চ ৩০)। App থেকে বেরোলে, screen বন্ধ হলে বা CAPTCHA/password screen এলে নিজে থামে। এটি শুধু scroll করে, like/comment/request কিছু করে না। Instagram বা YouTube-এ এখনো পরীক্ষা করা হয়নি।

**সীমা:** টাকার app, password/PIN/OTP-র screen ও permission/install dialog-এ কাজ করে না (নাম ও screen-এর লেখা দেখে চেনে, তাই সব ক্ষেত্রে ধরা পড়বে এমন নিশ্চয়তা নেই)। Send, delete, call, pay ধরনের লেখা থাকা button চাপার আগে হ্যাঁ/না জিজ্ঞেস করে; লেখা নেই এমন বা অচেনা শব্দের button এতে ধরা নাও পড়তে পারে।
Banking বা bKash app ব্যবহারের সময় phone control বন্ধ রাখুন।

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

## পরিকল্পনা থেকে ভিন্নতা
মূল নথিগুলো অন্য app নিয়ন্ত্রণ বাদ রেখেছিল। Repository-র মালিকের অনুরোধে (৩০ ডিসেম্বর ২০২৬) voice phone control যোগ করা হয়েছে, উপরের সীমাসহ।
