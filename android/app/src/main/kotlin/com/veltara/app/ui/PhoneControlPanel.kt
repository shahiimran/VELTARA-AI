package com.veltara.app.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.veltara.app.control.ControlService

@Composable
fun PhoneControlPanel() {
    val context = LocalContext.current
    var on by remember { mutableStateOf(ControlService.instance != null) }
    // Re-check after the user comes back from Android settings.
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) on = ControlService.instance != null
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    Panel {
        Heading("Phone control (voice)")
        Text(if (on) "চালু আছে — ভাসমান mic button ব্যবহার করুন" else "বন্ধ আছে", color = if (on) Cyan else Amber, modifier = Modifier.testTag("control-state"))
        Muted("চালু করলে VELTARA আপনার command অনুযায়ী অন্য app-এর screen পড়ে ও tap করে। তথ্য save বা পাঠানো হয় না। টাকার app, password ও OTP-র screen-এ কাজ করে না। Banking app ব্যবহারের সময় বন্ধ রাখুন।")
        Muted("১) নিচের App info → ⋮ → Allow restricted settings (Android 13+, option দেখা গেলে)\n২) Accessibility settings → VELTARA Phone control → On")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }) { Text("Accessibility settings") }
            OutlinedButton(onClick = {
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
            }) { Text("App info") }
        }
        Muted("Command: YouTube খোলো · Search এ ক্লিক করো · নিচে যাও · পিছনে যাও · লেখো আমি আসছি · থামো")
        Muted("বারবার: Instagram খুলে Reels scroll করতে থাকো · ৫ সেকেন্ড পর পর scroll করতে থাকো। থামাতে ■ চাপুন; না চাপলে ১০ মিনিটে নিজে থামে (বললে সর্বোচ্চ ৩০)।")
        Muted("Microphone permission আগে উপরের mic button থেকে একবার দিন।")
    }
}
