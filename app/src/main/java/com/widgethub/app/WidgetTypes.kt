package com.widgethub.app

import android.appwidget.AppWidgetProvider
import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** What a widget shows. Real widgets fill this in with real data later. */
class Content(val title: String, val sub: String, val footer: String = "")

/**
 * One entry per widget type that shows up in the home screen widget picker.
 * To add a real widget later: add a provider class + xml/widget_*_info.xml +
 * a <receiver> in the manifest, then add a WidgetType here.
 */
class WidgetType(
    val key: String,
    val label: String,
    val size: String,
    val desc: String,
    val provider: Class<out AppWidgetProvider>,
    val defW: Int,
    val defH: Int,
    val build: (Context, Int) -> Content
)

object WidgetTypes {
    val all: List<WidgetType> = listOf(
        WidgetType("small", "Small", "2x2", "Compact tile", SmallProvider::class.java, 110, 110) { _, _ ->
            placeholder("Small")
        },
        WidgetType("wide", "Wide", "4x2", "Wide bar", WideProvider::class.java, 250, 110) { _, _ ->
            placeholder("Wide")
        },
        WidgetType("big", "Big", "4x4", "Large panel", BigProvider::class.java, 250, 250) { _, _ ->
            placeholder("Big")
        }
    )

    fun byClass(className: String): WidgetType? = all.firstOrNull { it.provider.name == className }

    private fun placeholder(label: String): Content {
        val t = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        return Content(label, "Placeholder widget.\nReal content comes later.", "Updated $t")
    }
}
