package com.diamond.feature.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.glance.color.ColorProvider

class DiamondClockWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            Column(
                modifier = GlanceModifier.fillMaxSize().padding(8.dp).background(ColorProvider(android.graphics.Color.parseColor("#1C1C1E"))),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Diamond", style = TextStyle(color = ColorProvider(android.graphics.Color.WHITE), fontSize = 12.sp, fontWeight = FontWeight.Medium))
                Text("12:45", style = TextStyle(color = ColorProvider(android.graphics.Color.WHITE), fontSize = 28.sp, fontWeight = FontWeight.Bold))
                Text("Mon, Dec 4", style = TextStyle(color = ColorProvider(android.graphics.Color.GRAY), fontSize = 11.sp))
            }
        }
    }
}

class DiamondClockWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DiamondClockWidget()
}