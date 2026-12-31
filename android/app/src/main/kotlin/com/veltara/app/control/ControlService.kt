package com.veltara.app.control

import android.Manifest
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Path
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import com.veltara.app.VoiceController
import com.veltara.core.*
import java.io.File

/** What happened to one command. [message] is shown to the user as it is. */
sealed class ActionResult(val message: String) {
    class Done(message: String) : ActionResult(message)
    class Refused(message: String) : ActionResult(message)
    class Failed(message: String) : ActionResult(message)
    /** Nothing was pressed yet; run the same command again with `confirmed = true` after a visible yes. */
    class Confirm(val label: String) : ActionResult("\"$label\" চাপব?")
}

/**
 * Voice control of the phone. It acts only when a command arrives (from the floating button or the app):
 * it does not watch, record or send screen content.
 */
class ControlService : AccessibilityService() {
    companion object {
        /** Set only while the user has this service switched on in Android settings. */
        var instance: ControlService? = null
            private set
    }

    private var overlay: ControlOverlay? = null
    private var voice: VoiceController? = null
    private var pending: Pair<PhoneCommand.Tap, String>? = null

    private class Routine(val command: PhoneCommand.Repeat) {
        val startedAt = SystemClock.elapsedRealtime()
        var appPackage = ""
        var attempts = 0
        var scrolls = 0
        var failures = 0
    }

    private val handler = Handler(Looper.getMainLooper())
    private var routine: Routine? = null

    /** Completed swipes of the running routine, or null when nothing is repeating. */
    val routineScrolls: Int? get() = routine?.scrolls

    override fun onServiceConnected() {
        instance = this
        voice = VoiceController(this, onChange = ::showVoiceState, onResult = ::onSpeech)
        overlay = ControlOverlay(
            this,
            onMic = ::toggleMic,
            onStop = ::stopEverything,
            onClose = ::disableSelf,
            onConfirm = ::confirmPending,
        ).also { it.show() }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = stopEverything()

    override fun onDestroy() {
        endRoutine()
        instance = null
        voice?.cancel()
        voice = null
        overlay?.remove()
        overlay = null
        super.onDestroy()
    }

    // ---- voice and floating button ----

    private fun toggleMic() {
        val v = voice ?: return
        if (v.listening) {
            v.finish()
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            overlay?.say("আগে VELTARA খুলে mic button থেকে microphone permission দিন")
            return
        }
        pending = null
        overlay?.hideConfirm()
        endRoutine()
        v.start(savedLocale())
    }

    private fun showVoiceState() {
        val v = voice ?: return
        val view = overlay ?: return
        view.setListening(v.listening)
        when {
            v.listening -> view.say("শুনছি… ${v.partial}", keep = true)
            v.error != null -> view.say(v.error.orEmpty())
            else -> view.clearStatus()
        }
    }

    private fun onSpeech(text: String) {
        val command = PhoneCommandParser.parse(text)
        if (command == null) {
            overlay?.say("\"$text\" — command বুঝিনি")
            return
        }
        report(text, run(command))
    }

    private fun report(heard: String, result: ActionResult) {
        overlay?.say("\"$heard\" → ${result.message}")
    }

    private fun stopEverything() {
        pending = null
        voice?.cancel()
        overlay?.hideConfirm()
        val scrolls = endRoutine()
        overlay?.say(if (scrolls == null) "থামানো হলো" else "থামানো হলো ($scrolls বার scroll হয়েছে)")
    }

    private fun confirmPending(yes: Boolean) {
        val (command, label) = pending ?: return
        pending = null
        overlay?.hideConfirm()
        if (!yes) {
            overlay?.say("বাতিল করা হলো")
            return
        }
        // The screen is read and checked again; a changed button is not pressed.
        report(label, tap(command, confirmedLabel = label))
    }

    private fun savedLocale(): String = runCatching {
        AppDataCodec.decode(File(filesDir, "veltara.json").readText()).settings.voiceLocale
    }.getOrDefault("bn-BD")

    // ---- actions ----

    fun run(command: PhoneCommand): ActionResult {
        // A new command always ends a running routine and drops an unanswered confirmation.
        pending = null
        overlay?.hideConfirm()
        if (command != PhoneCommand.Stop) endRoutine()
        return when (command) {
            PhoneCommand.Back -> global(GLOBAL_ACTION_BACK, "পিছনে গেলাম")
            PhoneCommand.Home -> global(GLOBAL_ACTION_HOME, "Home-এ গেলাম")
            PhoneCommand.Recents -> global(GLOBAL_ACTION_RECENTS, "Recent apps খুললাম")
            PhoneCommand.Stop -> {
                stopEverything()
                ActionResult.Done("থামানো হলো")
            }
            is PhoneCommand.OpenApp -> openApp(command.name)
            is PhoneCommand.Tap -> tap(command, confirmedLabel = null)
            is PhoneCommand.Type -> type(command.text)
            is PhoneCommand.Scroll -> scroll(command.down)
            is PhoneCommand.Repeat -> startRoutine(command)
        }
    }

    // ---- repeat until stopped ----

    private fun startRoutine(command: PhoneCommand.Repeat): ActionResult {
        command.app?.let { name ->
            val opened = openApp(name)
            if (opened !is ActionResult.Done) return opened
        }
        val started = Routine(command)
        routine = started
        later(started, if (command.app == null) 1_000L else 3_000L) { prepare(started) }
        return ActionResult.Done("Scroll শুরু হচ্ছে, সর্বোচ্চ ${command.maxMinutes} মিনিট। থামাতে ■ চাপুন")
    }

    private fun later(owner: Routine, millis: Long, step: () -> Unit) {
        handler.postDelayed({ if (routine === owner) step() }, millis)
    }

    /** Waits for the app, then opens the asked section, before the first swipe. */
    private fun prepare(current: Routine) {
        val front = frontRoot()?.packageName?.toString()
        // Right after "open app" our own screen or the launcher may still be in front.
        val arrived = front != null && (current.command.app == null || front == appPackageOpened)
        if (!arrived) {
            if (++current.attempts >= 15) finishRoutine("App সামনে আসেনি")
            else later(current, 1_000) { prepare(current) }
            return
        }
        current.appPackage = front.orEmpty()
        val section = current.command.section
        if (section == null) {
            overlay?.say("Scroll চলছে… থামাতে ■", keep = true)
            tick(current)
            return
        }
        when (val result = tap(PhoneCommand.Tap(section), confirmedLabel = null)) {
            is ActionResult.Done -> {
                current.attempts = 0
                overlay?.say("$section চলছে… থামাতে ■", keep = true)
                later(current, current.command.intervalSeconds * 1_000L) { tick(current) }
            }
            is ActionResult.Refused -> finishRoutine(result.message)
            is ActionResult.Confirm -> {
                pending = null
                overlay?.hideConfirm()
                finishRoutine("\"$section\" নিজে থেকে চাপা নিরাপদ নয়")
            }
            is ActionResult.Failed ->
                if (++current.attempts >= 10) finishRoutine(result.message)
                else later(current, 1_000) { prepare(current) }
        }
    }

    private fun tick(current: Routine) {
        val screen = readScreen()
        val reason = RoutineGuard.stopReason(
            elapsedMillis = SystemClock.elapsedRealtime() - current.startedAt,
            maxMinutes = current.command.maxMinutes,
            startPackage = current.appPackage,
            frontPackage = screen?.root?.packageName?.toString(),
            screen = screen?.let(::itemsOn).orEmpty(),
            screenOn = getSystemService(PowerManager::class.java).isInteractive,
            failures = current.failures,
        )
        if (reason != null) {
            finishRoutine(reason)
            return
        }
        val pause = current.command.intervalSeconds * 1_000L
        val done = object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {
                if (routine !== current) return
                current.scrolls++
                current.failures = 0
                later(current, pause) { tick(current) }
            }

            override fun onCancelled(gestureDescription: GestureDescription?) {
                if (routine !== current) return
                current.failures++
                later(current, pause) { tick(current) }
            }
        }
        // Left of centre, so the status box on the right is never under the finger.
        if (!swipe(down = true, xFraction = 0.35f, callback = done)) {
            current.failures++
            later(current, pause) { tick(current) }
        }
    }

    /** Stops the routine without a message. Returns how many swipes it made, or null if none was running. */
    private fun endRoutine(): Int? {
        val scrolls = routine?.scrolls
        routine = null
        handler.removeCallbacksAndMessages(null)
        return scrolls
    }

    private fun finishRoutine(reason: String) {
        val scrolls = endRoutine() ?: return
        overlay?.say("Scroll থামল: $reason ($scrolls বার)")
    }

    private fun global(action: Int, done: String): ActionResult =
        if (performGlobalAction(action)) ActionResult.Done(done) else ActionResult.Failed("করা গেল না")

    private fun openApp(name: String): ActionResult {
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(launcher, 0)
        val labels = apps.map { it.loadLabel(packageManager).toString() }
        appPackageOpened = null
        return when (val match = LabelMatcher.find(labels, name)) {
            LabelMatcher.Match.None -> ActionResult.Failed("\"$name\" নামে app পাইনি")
            LabelMatcher.Match.Ambiguous -> ActionResult.Failed("\"$name\" নামে একাধিক app, পুরো নাম বলুন")
            is LabelMatcher.Match.Found -> {
                val info = apps[match.index].activityInfo
                val intent = Intent(launcher)
                    .setClassName(info.packageName, info.name)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                appPackageOpened = info.packageName
                runCatching { startActivity(intent) }.fold(
                    { ActionResult.Done("${labels[match.index]} খুলছি") },
                    { ActionResult.Failed("${labels[match.index]} খোলা গেল না") },
                )
            }
        }
    }

    private var appPackageOpened: String? = null

    private class Screen(val root: AccessibilityNodeInfo, val nodes: List<AccessibilityNodeInfo>)

    /** The app window in front of the user, never our own floating button. */
    private fun frontRoot(): AccessibilityNodeInfo? {
        val candidates = windows.filter {
            it.type == AccessibilityWindowInfo.TYPE_APPLICATION || it.type == AccessibilityWindowInfo.TYPE_SYSTEM
        }
        val window = candidates.firstOrNull { it.isFocused }
            ?: candidates.filter { it.type == AccessibilityWindowInfo.TYPE_APPLICATION }.maxByOrNull { it.layer }
        return window?.root ?: rootInActiveWindow
    }

    private fun readScreen(): Screen? {
        val root = frontRoot() ?: return null
        val nodes = ArrayList<AccessibilityNodeInfo>()
        val queue = ArrayDeque(listOf(root))
        while (queue.isNotEmpty() && nodes.size < 3000) {
            val node = queue.removeFirst()
            nodes += node
            for (i in 0 until node.childCount) node.getChild(i)?.let(queue::addLast)
        }
        return Screen(root, nodes)
    }

    private fun labelsOf(node: AccessibilityNodeInfo) =
        listOfNotNull(node.text?.toString(), node.contentDescription?.toString()).filter { it.isNotBlank() }

    private fun itemsOn(screen: Screen): List<ScreenItem> = screen.nodes.flatMap { node ->
        if (!node.isVisibleToUser) emptyList()
        else listOf(ScreenItem("", node.isPassword)) + labelsOf(node).map { ScreenItem(it) }
    }

    /** Returns the screen only if voice actions are allowed on it. */
    private fun guarded(action: (Screen) -> ActionResult): ActionResult {
        val screen = readScreen() ?: return ActionResult.Failed("Screen পড়া যাচ্ছে না")
        val refusal = ScreenGuard.refusal(screen.root.packageName?.toString().orEmpty(), itemsOn(screen))
        return if (refusal != null) ActionResult.Refused(refusal) else action(screen)
    }

    private fun tap(command: PhoneCommand.Tap, confirmedLabel: String?): ActionResult = guarded { screen ->
        val targets = screen.nodes.filter { it.isVisibleToUser }
            .flatMap { node -> labelsOf(node).map { it to node } }
        when (val match = LabelMatcher.find(targets.map { it.first }, command.label)) {
            LabelMatcher.Match.None -> ActionResult.Failed("Screen-এ \"${command.label}\" পাইনি")
            LabelMatcher.Match.Ambiguous -> ActionResult.Failed("\"${command.label}\" একাধিক জায়গায়, পুরো লেখাটা বলুন")
            is LabelMatcher.Match.Found -> {
                val (label, node) = targets[match.index]
                val button = generateSequence(node) { it.parent }.firstOrNull { it.isClickable } ?: node
                // Judge everything written on the button, not only the word that was spoken.
                val written = (textInside(button) + label).distinct().joinToString(" ")
                when {
                    ScreenGuard.needsConfirmation(written) && confirmedLabel != label -> {
                        pending = command to label
                        overlay?.askConfirm()
                        ActionResult.Confirm(label)
                    }
                    button.performAction(AccessibilityNodeInfo.ACTION_CLICK) -> ActionResult.Done("\"$label\" চাপলাম")
                    else -> ActionResult.Failed("\"$label\" চাপা গেল না")
                }
            }
        }
    }

    private fun textInside(node: AccessibilityNodeInfo, depth: Int = 0): List<String> {
        if (depth > 4) return emptyList()
        return labelsOf(node) + (0 until node.childCount).flatMap { i ->
            node.getChild(i)?.let { textInside(it, depth + 1) }.orEmpty()
        }
    }

    private fun type(text: String): ActionResult = guarded { screen ->
        val field = screen.root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)?.takeIf { it.isEditable }
            ?: screen.nodes.filter { it.isEditable && it.isVisibleToUser }.singleOrNull()
        if (field == null) return@guarded ActionResult.Failed("আগে যে box-এ লিখবেন সেটিতে tap করুন")
        val value = Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text) }
        if (field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, value)) ActionResult.Done("লিখলাম (পাঠাইনি)")
        else ActionResult.Failed("এখানে লেখা গেল না")
    }

    private fun scroll(down: Boolean): ActionResult = guarded {
        if (swipe(down)) ActionResult.Done(if (down) "নিচে গেলাম" else "উপরে গেলাম")
        else ActionResult.Failed("Scroll করা গেল না")
    }

    private fun swipe(down: Boolean, xFraction: Float = 0.5f, callback: GestureResultCallback? = null): Boolean {
        // A swipe in the middle of the screen works in lists, pages and video feeds alike.
        val metrics = resources.displayMetrics
        val x = metrics.widthPixels * xFraction
        val low = metrics.heightPixels * 0.72f
        val high = metrics.heightPixels * 0.30f
        val path = Path().apply {
            moveTo(x, if (down) low else high)
            lineTo(x, if (down) high else low)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 300))
            .build()
        return dispatchGesture(gesture, callback, null)
    }
}
