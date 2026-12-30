package com.veltara.app.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.*
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.veltara.app.AppViewModel
import com.veltara.core.BrowserPolicy
import com.veltara.core.LinkDecision
import org.json.JSONTokener

private const val PAGE_LIMIT = 8000

private data class PageText(val title: String, val url: String, val text: String)

/**
 * A browser the user drives. AI never clicks, types or navigates here; it can only receive
 * the visible text of one page after the user approves that specific send.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserScreen(model: AppViewModel) {
    var view by remember { mutableStateOf<WebView?>(null) }
    var address by remember { mutableStateOf(model.browserUrl) }
    var title by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var panel by remember { mutableIntStateOf(0) } // 0 = closed, 1 = AI task, 2 = sources
    var paused by remember { mutableStateOf(false) }
    var external by remember { mutableStateOf<String?>(null) }
    var approval by remember { mutableStateOf<PageText?>(null) }
    var noting by remember { mutableStateOf(false) }

    fun open(input: String) {
        val url = BrowserPolicy.normalize(input)
        if (url == null) error = "এই ধরনের ঠিকানা খোলা যায় না (শুধু HTTPS)"
        else {
            error = null
            view?.loadUrl(url)
        }
    }

    BackHandler(enabled = canGoBack) { view?.goBack() }

    Column(Modifier.fillMaxSize().testTag("screen-BROWSER")) {
        Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(enabled = canGoBack, onClick = { view?.goBack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "আগের পেজ") }
            OutlinedTextField(
                address, { address = it },
                placeholder = { Text("ঠিকানা বা search") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { open(address) }),
                modifier = Modifier.weight(1f).testTag("address"),
            )
            IconButton(onClick = { view?.reload() }) { Icon(Icons.Filled.Refresh, "Reload") }
        }
        Row(Modifier.padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            FilterChip(panel == 1, { panel = if (panel == 1) 0 else 1 }, { Text("AI task") })
            FilterChip(panel == 2, { panel = if (panel == 2) 0 else 2 }, { Text("Sources ${model.data.sources.size}") })
            Muted(if (loading) "Loading…" else "নিয়ন্ত্রণ: আপনার হাতে", Modifier.weight(1f))
        }
        Row(Modifier.padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = {
                paused = !paused
                if (paused) model.stopPage()
                model.log(if (paused) "Browser AI paused" else "Browser AI resumed")
            }) { Text(if (paused) "Resume AI" else "Pause AI") }
            OutlinedButton(onClick = {
                model.stopPage(clearAnswer = true)
                view?.stopLoading()
                view?.loadUrl("about:blank")
                view?.clearHistory()
                address = ""
                title = ""
                model.browserUrl = ""
                canGoBack = false
                panel = 0
                model.log("Browser session stopped")
            }) { Text("Stop") }
            OutlinedButton(onClick = {
                model.stopPage()
                paused = true
                panel = 0
                model.log("User took control of browser")
            }) { Text("Take Control") }
        }
        error?.let { Text(it, color = Amber, modifier = Modifier.padding(horizontal = 12.dp)) }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())

        AndroidView(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.setGeolocationEnabled(false)
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                            val url = request.url.toString()
                            return when (BrowserPolicy.decide(url)) {
                                LinkDecision.ALLOW -> false
                                LinkDecision.ASK_EXTERNAL -> {
                                    if (request.isForMainFrame && request.hasGesture()) external = url
                                    true
                                }
                                LinkDecision.BLOCK -> {
                                    error = "Block করা হলো: ${url.take(80)}"
                                    true
                                }
                            }
                        }

                        override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                            loading = true
                            if (url != "about:blank") {
                                address = url
                                model.browserUrl = url
                            }
                        }

                        override fun onPageFinished(view: WebView, url: String) {
                            loading = false
                            title = view.title.orEmpty()
                            // The blank page loaded by Stop must not lead back into the ended session.
                            if (url == "about:blank") view.clearHistory()
                            else model.log("Visited: ${Uri.parse(url).host}")
                            canGoBack = view.canGoBack()
                        }

                        override fun onReceivedError(view: WebView, request: WebResourceRequest, failure: WebResourceError) {
                            if (request.isForMainFrame) error = "পেজ খোলা যায়নি: ${failure.description}"
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onPermissionRequest(request: PermissionRequest) = request.deny()
                    }
                    setDownloadListener { _, _, _, _, _ -> error = "এই version-এ download বন্ধ" }
                    restoreState(model.browserState)
                    view = this
                }
            },
            onRelease = {
                it.saveState(model.browserState)
                it.destroy()
                view = null
            },
        )

        if (panel != 0) {
            Surface(color = SurfaceColor, modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp)) {
                if (panel == 1) {
                    Column(Modifier.verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Heading(if (model.pageBusy) "সারাংশ তৈরি হচ্ছে" else if (paused) "AI pause করা" else "AI অপেক্ষায়")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                enabled = !paused && !model.pageBusy && !loading && model.providerReady && model.browserUrl.isNotBlank(),
                                onClick = {
                                    val web = view ?: return@Button
                                    val url = web.url ?: return@Button
                                    web.evaluateJavascript("document.body ? document.body.innerText : ''") { json ->
                                        val text = runCatching { JSONTokener(json).nextValue() as String }.getOrDefault("").trim()
                                        if (text.isEmpty()) error = "পেজে পড়ার মতো লেখা পাওয়া যায়নি"
                                        else approval = PageText(web.title.orEmpty(), url, text.take(PAGE_LIMIT))
                                    }
                                },
                            ) { Text("এই পেজের সারাংশ") }
                            if (model.pageBusy) OutlinedButton(onClick = { model.stopPage() }) { Text("থামান") }
                        }
                        if (!model.providerReady) Muted("এর জন্য Settings-এ AI provider দরকার।")
                        if (model.pageAnswer.isNotBlank()) Text(model.pageAnswer)
                        Muted("সাম্প্রতিক কাজ")
                        for (entry in model.data.activity.takeLast(5).reversed()) Muted("${formatTime(entry.timestamp)}  ${entry.message}")
                    }
                } else {
                    LazyColumn(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            Button(enabled = model.browserUrl.isNotBlank(), onClick = { noting = true }) { Text("এই পেজ save করুন") }
                        }
                        items(model.data.sources, key = { it.id }) { source ->
                            Panel(onClick = { open(source.url) }) {
                                Text(source.title)
                                Muted(source.url)
                                if (source.note.isNotBlank()) Text(source.note)
                                TextButton(onClick = { model.deleteSource(source.id) }) { Text("মুছুন", color = Red) }
                            }
                        }
                    }
                }
            }
        }
    }

    approval?.let { page ->
        ConfirmDialog(
            "পেজের লেখা AI provider-কে পাঠাবেন?",
            "${page.url}\n\n${page.text.length} অক্ষর পাঠানো হবে ${model.data.settings.baseUrl}-এ। পেজে ব্যক্তিগত তথ্য থাকলে পাঠাবেন না।",
            "পাঠান",
            onConfirm = { model.askAboutPage(page.title, page.url, page.text) },
            onDismiss = { approval = null },
        )
    }
    external?.let { url ->
        val context = view?.context
        ConfirmDialog(
            "অন্য app খুলবেন?", url.take(200), "খুলুন",
            onConfirm = {
                runCatching { context?.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                    .onFailure { error = "এটি খোলার মতো app নেই" }
                model.log("Opened external link with approval")
            },
            onDismiss = { external = null },
        )
    }
    if (noting) {
        InputDialog("Source note", "কেন দরকারি?", { note -> model.saveSource(model.browserUrl, title, note) }) { noting = false }
    }
}
