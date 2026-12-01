package com.haracalendar

import androidx.compose.ui.window.ComposeUIViewController
import com.haracalendar.platform.buildIosDependencies

fun MainViewController() = ComposeUIViewController {
    HaraCalendarRoot(deps = buildIosDependencies())
}
