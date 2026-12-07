package cc.toolcrate.lyceum.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontFamily
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import cc.toolcrate.lyceum.MainActivity
import cc.toolcrate.lyceum.data.repo.EntryRepository
import cc.toolcrate.lyceum.data.repo.PromptRepository
import cc.toolcrate.lyceum.data.settings.SettingsStore
import cc.toolcrate.lyceum.stagira.StagiraContract
import cc.toolcrate.lyceum.ui.theme.PaperDark
import cc.toolcrate.lyceum.ui.theme.PaperLight
import cc.toolcrate.lyceum.ui.theme.ThemeMode
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import java.time.Clock
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import androidx.glance.color.ColorProvider as DayNight

/**
 * Today's prompt on the home screen; a tap opens today's page. Drawn the family way
 * (docs/family-look.md): the theme's page colour as see-through as Settings says, the name on the first line, plain
 * words, nothing that counts days. With the lock on and "Hide the widget while locked" set, it
 * says only "Locked".
 */
class TodayWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Single

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Deps {
        fun settings(): SettingsStore
        fun prompts(): PromptRepository
        fun entries(): EntryRepository
        fun clock(): Clock
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val deps = EntryPointAccessors.fromApplication(context, Deps::class.java)
        val settings = deps.settings().current()
        val today = LocalDate.now(deps.clock())
        val hidden = settings.widgetHidden
        val prompt = if (hidden) null else deps.prompts().observeToday(today).first()
        val written = !hidden && deps.entries().hasEntry(today)
        val colours = WidgetColours.of(settings.widgetTransparency, settings.theme)
        val open = Intent(context, MainActivity::class.java)
            .setAction(StagiraContract.ACTION_NEW_ENTRY)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val date = today.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.getDefault()))
        provideContent {
            Column(
                GlanceModifier.fillMaxSize().background(colours.background).cornerRadius(24.dp).padding(16.dp)
                    .clickable(actionStartActivity(open))
                    .semantics { contentDescription = if (prompt == null) "Lyceum, locked" else "Lyceum, today's prompt: $prompt" },
                verticalAlignment = Alignment.Top,
            ) {
                Text("Lyceum", style = TextStyle(color = colours.accent, fontSize = 13.sp))
                Spacer(GlanceModifier.height(6.dp))
                if (prompt == null) {
                    Text("Locked", style = TextStyle(color = colours.ink, fontSize = 17.sp))
                } else {
                    Text(prompt, style = TextStyle(color = colours.ink, fontSize = 19.sp, fontFamily = FontFamily.Serif), maxLines = 4)
                    Spacer(GlanceModifier.height(8.dp))
                    Text(
                        if (written) "$date · written" else date,
                        style = TextStyle(color = colours.muted, fontSize = 13.sp),
                    )
                }
            }
        }
    }
}

/**
 * The widget's colours: the theme's page colour, made as see-through as the widget transparency
 * slider says, with ink text and Lyceum's accent for its name.
 */
internal class WidgetColours(
    val background: ColorProvider,
    val ink: ColorProvider,
    val muted: ColorProvider,
    val accent: ColorProvider,
) {
    companion object {
        fun of(transparencyPercent: Int, theme: ThemeMode): WidgetColours {
            val light = PaperLight
            val dark = PaperDark
            fun follow(l: Color, d: Color): ColorProvider = when (theme) {
                ThemeMode.System -> DayNight(day = l, night = d)
                ThemeMode.Light -> ColorProvider(l)
                ThemeMode.Dark -> ColorProvider(d)
            }
            val opacity = 1f - transparencyPercent.coerceIn(0, 100) / 100f
            return WidgetColours(
                background = follow(light.page.copy(alpha = opacity), dark.page.copy(alpha = opacity)),
                ink = follow(light.ink, dark.ink),
                muted = follow(light.muted, dark.muted),
                accent = follow(light.accent, dark.accent),
            )
        }
    }
}

class TodayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodayWidget()
}

/** Redraws the widget after something it shows has changed. */
@Singleton
class TodayWidgets @Inject constructor(@ApplicationContext private val context: Context) {
    suspend fun refresh() {
        runCatching { TodayWidget().updateAll(context) }
    }
}
