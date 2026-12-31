package com.veltara.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.veltara.app.AppViewModel
import com.veltara.core.ProviderPreset

private val implemented = listOf(
    "Chat (streaming, Stop, retry, local history)", "Task Center (ধাপ, progress, pause/resume/cancel, checkpoint)",
    "Project text ফাইল, import, export, ZIP", "Smart Fast / Balanced", "Push-to-talk ও app-এর ভিতরে voice navigation",
    "Research browser (আপনি চালান) ও অনুমতি নিয়ে পেজ সারাংশ", "Encrypted API key", "Phone control ধাপ ১: voice দিয়ে app খোলা, tap, scroll, back, লেখা",
    "এক command-এ থামানো পর্যন্ত scroll (সময়সীমা সহ)", "Gemini ও ফোনের local server preset",
    "AI agent: এক কথায় কয়েক ধাপের phone control (পরীক্ষামূলক)",
)
private val future = listOf(
    "Routine শেখানো ও save করা, কথা বলে উত্তর", "Built-in offline model ও Auto/Hybrid mode", "AI দিয়ে browser চালানো", "Code Studio, diff, live preview, code চালানো",
    "Screen vision", "Voice reply (TTS), memory", "SPIDER AI Brain adapter", "Background-এ কাজ",
)

@Composable
fun SettingsScreen(model: AppViewModel) {
    val settings = model.data.settings
    var base by remember(settings.baseUrl) { mutableStateOf(settings.baseUrl) }
    var fast by remember(settings.fastModel) { mutableStateOf(settings.fastModel) }
    var balanced by remember(settings.balancedModel) { mutableStateOf(settings.balancedModel) }
    var key by remember { mutableStateOf("") } // never saved into instance state

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).testTag("screen-SETTINGS"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        PhoneControlPanel()
        Panel {
            Heading("AI provider")
            Muted("OpenAI-compatible /chat/completions API। আপনার message ও বাছাই করা পেজের লেখা এই server-এ যায়।")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (preset in ProviderPreset.entries) {
                    OutlinedButton(onClick = { base = preset.baseUrl; fast = preset.fastModel; balanced = preset.balancedModel }) {
                        Text(preset.label)
                    }
                }
            }
            Muted("Button চাপলে ঘরগুলো ভরে, তারপর Save চাপুন। Gemini-র জন্য Google AI Studio থেকে নিজের API key লাগবে। Local server আপনাকে ফোনে আলাদা চালাতে হবে; app-এর ভিতরে কোনো offline model নেই।")
            OutlinedTextField(base, { base = it }, label = { Text("Base URL") }, placeholder = { Text("https://…/v1") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(fast, { fast = it }, label = { Text("Smart Fast model") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(balanced, { balanced = it }, label = { Text("Balanced model") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                key, { key = it },
                label = { Text(if (model.keySaved) "API key save করা আছে — বদলাতে লিখুন" else "API key") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { model.saveProvider(base, fast, balanced, key); key = "" }) { Text("Save") }
                OutlinedButton(enabled = !model.testingProvider, onClick = model::testProvider) {
                    Text(if (model.testingProvider) "Testing…" else "Test")
                }
                if (model.keySaved) TextButton(onClick = model::removeKey) { Text("Key মুছুন") }
            }
        }
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("AI agent (পরীক্ষামূলক)", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                Switch(settings.agentEnabled, { on -> model.setSettings { it.copy(agentEnabled = on) } }, Modifier.testTag("agent-switch"))
            }
            Muted("এক কথায় কয়েক ধাপের কাজ: ভাসমান mic-এ বলুন, যেমন \"YouTube খুলে lofi গান চালাও\"। Phone control ও AI provider লাগবে।")
            Muted("চালু করলে সেই কাজের সময় screen-এর লেখা (নাম, message সহ যা দেখা যায়) আপনার AI provider-এ যায়। Gemini free tier-এ পাঠানো লেখা Google তাদের product উন্নত করতে ব্যবহার করে। ব্যক্তিগত screen-এ চালাবেন না।")
            Muted("Send, delete, follow, setting বদলানো ইত্যাদির আগে হ্যাঁ/না চায়। AI ভুল করতে পারে, তাই চলার সময় screen দেখুন; থামাতে ■।")
        }
        Panel {
            Heading("Response mode")
            ModeSelector(model)
            Muted("Fast: ছোট উত্তর (সর্বোচ্চ 600 token)। Balanced: বিস্তারিত (2000 token)। গতি provider-এর উপর নির্ভর করে।")
        }
        Panel {
            Heading("Voice ভাষা")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for ((tag, name) in listOf("bn-BD" to "বাংলা", "en-IN" to "Banglish / en-IN", "en-US" to "English")) {
                    FilterChip(settings.voiceLocale == tag, { model.setSettings { it.copy(voiceLocale = tag) } }, { Text(name) })
                }
            }
            Muted("কোন ভাষা কাজ করবে তা ফোনের recognizer-এর উপর নির্ভর করে।")
        }
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Animation", Modifier.weight(1f))
                Switch(settings.animations, { on -> model.setSettings { it.copy(animations = on) } })
            }
        }
        Panel {
            Heading("এখন যা আছে")
            implemented.forEach { Text("✓ $it") }
            Heading("ভবিষ্যতে (এখনো নেই)")
            future.forEach { Muted("○ $it") }
        }
        Muted("Version 0.4.0-dev")
    }
}
