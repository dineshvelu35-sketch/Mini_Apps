// pure-kotlin: no Android imports; compiled and tested in the sandbox (tools/sandbox/run_jvm_tests.sh).
package com.rasijyothi.app.ui.navigation

/**
 * Bottom-navigation destinations, in display order.
 * [milestone] names the milestone that delivers the real screen; null means the screen is
 * already real in this build.
 */
enum class TopLevelRoute(val route: String, val milestone: String?) {
    HOME("home", null),
    HOROSCOPE("horoscope", "M4"),
    PANCHANGAM("panchangam", "M2"),
    JATHAGAM("jathagam", "M5"),
    MORE("more", null);

    companion object {
        val START: TopLevelRoute = HOME
    }
}
