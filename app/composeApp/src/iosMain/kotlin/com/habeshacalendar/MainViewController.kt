package com.habeshacalendar

import androidx.compose.ui.window.ComposeUIViewController
import com.habeshacalendar.platform.buildIosDependencies

fun MainViewController() = ComposeUIViewController {
    HabeshaCalendarRoot(deps = buildIosDependencies())
}
