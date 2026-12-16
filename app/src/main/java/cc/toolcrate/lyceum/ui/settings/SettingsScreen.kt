package cc.toolcrate.lyceum.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.roundToInt
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import cc.toolcrate.lyceum.stagira.StagiraContract
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cc.toolcrate.lyceum.ui.components.Gap
import cc.toolcrate.lyceum.ui.components.Hairline
import cc.toolcrate.lyceum.ui.components.LyceumTopBar
import cc.toolcrate.lyceum.ui.components.PageColumn
import cc.toolcrate.lyceum.ui.components.PaperChip
import cc.toolcrate.lyceum.ui.components.SectionLabel
import cc.toolcrate.lyceum.ui.theme.LyceumTheme
import cc.toolcrate.lyceum.ui.theme.ThemeMode
import cc.toolcrate.lyceum.ui.theme.Accent
import cc.toolcrate.lyceum.ui.theme.Meta
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import cc.toolcrate.lyceum.data.settings.LockAfter

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenPrompts: () -> Unit,
    onOpenAbout: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
    backup: @Composable () -> Unit = { BackupSection() },
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val message by viewModel.message.collectAsStateWithLifecycle()
    message?.let { text ->
        AlertDialog(
            onDismissRequest = viewModel::clearMessage,
            text = { Text(text, style = MaterialTheme.typography.bodyLarge) },
            confirmButton = { TextButton(onClick = viewModel::clearMessage) { Text("OK") } },
            containerColor = LyceumTheme.paper.card,
        )
    }
    Column(Modifier.fillMaxSize()) {
        LyceumTopBar("Settings", onBack = onBack)
        PageColumn {
            // The same sections, in the same order, as every ToolCrate app (docs/family-look.md).
            SectionLabel("Appearance")
            Gap(12)
            // Until you choose, the app follows the phone: show whichever it is drawing.
            val shownTheme = when (settings.theme) {
                ThemeMode.System -> if (LyceumTheme.paper.isDark) ThemeMode.Dark else ThemeMode.Light
                else -> settings.theme
            }
            ChoiceLine("Theme", ThemeMode.choices, shownTheme, { it.label }, viewModel::setTheme)
            Gap(16)
            AccentLine(settings.accent, LyceumTheme.paper.isDark, viewModel::setAccent)
            Gap(8)
            SettingSwitch(
                "Cover on opening",
                "Open on Lyceum's cover for a moment. Tap it to go straight in.",
                settings.coverAtStart,
                viewModel::setCoverAtStart,
            )
            Gap(8)
            WidgetTransparency(settings.widgetTransparency, shownTheme == ThemeMode.Dark, viewModel::setWidgetTransparency)
            Gap(20)
            Hairline()
            Gap(12)
            SectionLabel("Journal")
            SettingRow("Prompts", "Edit, reorder or switch off the daily prompts.", onClick = onOpenPrompts)
            if (remember { StagiraContract.canPick(context) }) {
                SettingSwitch(
                    "Stagira goals",
                    "Link a page to one of your Stagira goals. Only the goal's name and id are kept with the page.",
                    settings.stagiraLinkEnabled,
                    viewModel::setStagiraLink,
                )
            }
            Hairline()
            Gap(12)
            SectionLabel("Reminders")
            ReminderSection(settings) { on, time -> viewModel.setReminder(on, time) }
            Hairline()
            Gap(12)
            SectionLabel("Privacy")
            LockSection(
                settings,
                onEnable = viewModel::enableLock,
                onDisable = viewModel::disableLock,
                onBiometric = viewModel::setBiometric,
                launch = viewModel::launch,
            )
            if (settings.lockEnabled) {
                Gap(4)
                ChoiceLine("Lock after", LockAfter.entries, settings.lockAfter, { it.label }, viewModel::setLockAfter)
                Gap(8)
            }
            SettingSwitch(
                "Hide in recent apps",
                if (settings.lockEnabled) "On while the app lock is on."
                else "Blank the app in the app switcher and block screenshots.",
                settings.secureWindow,
                viewModel::setHideInRecents,
                enabled = !settings.lockEnabled,
            )
            if (settings.lockEnabled) {
                SettingSwitch(
                    "Hide the widget while locked",
                    "The widget says only \u201CLocked\u201D. Otherwise it shows today's prompt.",
                    settings.hideWidgetWhenLocked,
                    viewModel::setHideWidgetWhenLocked,
                )
            }
            Text(
                "No ads, no accounts. Everything stays on your phone, unless you export it or turn on a backup " +
                    "to your own Google Drive, encrypted with your passphrase.",
                style = MaterialTheme.typography.bodyMedium,
                color = LyceumTheme.paper.muted,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            Hairline()
            Gap(12)
            SectionLabel("Your data")
            DataSection(
                onBeforePicker = viewModel::expectReturn, onExport = viewModel::export,
                onExportText = viewModel::exportText, onImport = viewModel::import,
            )
            Gap(8)
            Text("Backup to Google Drive", style = MaterialTheme.typography.titleMedium, color = LyceumTheme.paper.ink)
            Gap(8)
            backup()
            Hairline()
            Gap(12)
            SectionLabel("About")
            SettingRow("About Lyceum", "Version, privacy, licences, and the other ToolCrate apps.", onClick = onOpenAbout)
            Gap(40)
        }
    }
}

/**
 * Accent: the five themes, each a small swatch beside its name (docs/family-look.md, "Accent themes").
 * Mono until you choose; the widget follows it.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccentLine(accent: Accent, dark: Boolean, onSelect: (Accent) -> Unit) {
    val paper = LyceumTheme.paper
    Text("Accent", style = MaterialTheme.typography.titleMedium, color = paper.ink)
    Text("For what you press or have chosen. Text stays black and white.", style = MaterialTheme.typography.bodyMedium, color = paper.muted)
    Gap(8)
    FlowRow(
        Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Accent.entries.forEach { a ->
            val on = a == accent
            val shape = MaterialTheme.shapes.extraSmall
            Row(
                Modifier
                    .heightIn(min = 48.dp)
                    .clip(shape)
                    .background(if (on) paper.accentSoft else paper.page)
                    .border(1.dp, paper.outline, shape)
                    .selectable(selected = on, role = Role.RadioButton, onClick = { onSelect(a) })
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(12.dp).background(a.accent(dark), shape))
                Spacer(Modifier.width(8.dp))
                Text(a.label, style = MaterialTheme.typography.labelLarge, color = paper.ink)
            }
        }
    }
}

/** A setting with a few named choices, shown as chips under its title. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> ChoiceLine(title: String, options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    Text(title, style = MaterialTheme.typography.titleMedium, color = LyceumTheme.paper.ink)
    Gap(8)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option -> PaperChip(label(option), option == selected, onClick = { onSelect(option) }) }
    }
}

@Composable
fun SettingRow(
    title: String,
    detail: String? = null,
    onClick: (() -> Unit)? = null,
    rowModifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null,
) {
    val paper = LyceumTheme.paper
    Row(
        Modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .then(rowModifier)
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = paper.ink)
            if (detail != null) Text(detail, style = MaterialTheme.typography.bodyMedium, color = paper.muted)
        }
        trailing?.invoke()
    }
}

@Composable
fun SettingSwitch(title: String, detail: String?, checked: Boolean, onChange: (Boolean) -> Unit, enabled: Boolean = true) {
    val paper = LyceumTheme.paper
    // One control for TalkBack: the whole row is the switch, read with its title and detail.
    SettingRow(
        title, detail,
        rowModifier = Modifier.toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange),
    ) {
        Switch(
            checked = checked, onCheckedChange = null, enabled = enabled,
            colors = SwitchDefaults.colors(checkedTrackColor = paper.accent, checkedThumbColor = paper.page),
        )
    }
}

/**
 * The family's one widget option (docs/family-look.md): how see-through the widget's background
 * is, 0 to 100 percent in steps of 10, with a small preview over a stand-in for the wallpaper.
 */
@Composable
fun WidgetTransparency(percent: Int, dark: Boolean, onChange: (Int) -> Unit) {
    val paper = LyceumTheme.paper
    var value by remember(percent) { mutableFloatStateOf(percent.toFloat()) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Widget transparency", style = MaterialTheme.typography.titleMedium, color = paper.ink, modifier = Modifier.weight(1f))
        Text("${value.roundToInt()} %", style = Meta, color = paper.muted)
    }
    Gap(4)
    Slider(
        value = value,
        onValueChange = { value = it },
        onValueChangeFinished = { onChange(value.roundToInt()) },
        valueRange = 0f..100f,
        steps = 9,
        colors = SliderDefaults.colors(
            thumbColor = paper.accent,
            activeTrackColor = paper.accent,
            inactiveTrackColor = paper.off,
            activeTickColor = paper.page.copy(alpha = 0.6f),
            inactiveTickColor = paper.muted.copy(alpha = 0.5f),
        ),
        modifier = Modifier.semantics { contentDescription = "Widget transparency" },
    )
    Gap(8)
    // A stand-in for a wallpaper: a plain mid grey, so the transparency shows (no gradients).
    val wallpaper = if (dark) Color(0xFF3A3A3A) else Color(0xFFA8A8A8)
    Box(
        Modifier.fillMaxWidth().height(96.dp).clip(MaterialTheme.shapes.large)
            .background(wallpaper).padding(14.dp),
    ) {
        Column(
            Modifier.fillMaxSize().clip(MaterialTheme.shapes.large)
                .background(paper.page.copy(alpha = 1f - value / 100f)).padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Text("Lyceum", style = MaterialTheme.typography.labelMedium, color = paper.ink)
            Gap(2)
            Text("What did you notice today?", style = MaterialTheme.typography.bodyMedium, color = paper.ink, maxLines = 1)
        }
    }
}
