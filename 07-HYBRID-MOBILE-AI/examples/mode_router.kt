package com.veltara.hybrid
// Illustrative Kotlin pseudocode; adapt package and providers before building.
enum class Mode { ONLINE, OFFLINE, AUTO, HYBRID }
enum class Provider { GEMINI, LOCAL }
data class Availability(val network: Boolean, val localReady: Boolean)
data class Decision(val provider: Provider?, val reason: String)
fun choose(mode: Mode, a: Availability, privateTask: Boolean): Decision = when (mode) {
    Mode.ONLINE -> Decision(if (a.network) Provider.GEMINI else null, "Online requested")
    Mode.OFFLINE -> Decision(if (a.localReady) Provider.LOCAL else null, "Offline requested")
    Mode.AUTO, Mode.HYBRID -> when {
        privateTask && a.localReady -> Decision(Provider.LOCAL, "Private task")
        a.network -> Decision(Provider.GEMINI, "Network available; cloud consent required")
        a.localReady -> Decision(Provider.LOCAL, "Offline fallback")
        else -> Decision(null, "No provider available")
    }
}
// Caller must check consent before sending data, handle timeouts and show active provider.
