package com.minimalclock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                ClockSettingsScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClockSettingsScreen() {
    val context = LocalContext.current
    var settings by remember { mutableStateOf(ClockSettings.load(context)) }
    val saveSettings: (ClockSettings) -> Unit = { updated ->
        settings = updated
        ClockSettings.save(context, updated)
        ClockWidgetProvider.refreshAll(context)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("MinimalClock", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Home screen widget",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            ClockPreview(settings)

            SettingsSection(title = "Appearance") {
                ColorPicker(
                    title = "Text color",
                    color = settings.textColor,
                    onColorChange = { saveSettings(settings.copy(textColor = it)) }
                )
                Spacer(Modifier.height(18.dp))
                ColorPicker(
                    title = "Background color",
                    color = settings.backgroundColor,
                    onColorChange = { saveSettings(settings.copy(backgroundColor = it)) }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Transparent background", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Let your wallpaper show through",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.transparentBackground,
                        onCheckedChange = {
                            saveSettings(settings.copy(transparentBackground = it))
                        }
                    )
                }
            }

            SettingsSection(title = "Typography") {
                SettingDropdown(
                    title = "Font family",
                    selected = fontLabel(settings.fontFamily),
                    options = listOf("Sans serif", "Serif", "Monospace"),
                    onSelect = { saveSettings(settings.copy(fontFamily = fontValue(it))) }
                )
                SettingDropdown(
                    title = "Font weight",
                    selected = weightLabel(settings.fontWeight),
                    options = listOf("Light", "Regular", "Medium", "Bold"),
                    onSelect = { saveSettings(settings.copy(fontWeight = weightValue(it))) }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Auto size", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Fit the time to the widget bounds",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.autoSize,
                        onCheckedChange = { saveSettings(settings.copy(autoSize = it)) }
                    )
                }
            }

            SettingsSection(title = "Corners") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Corner radius", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "${settings.cornerRadius} dp",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Slider(
                    value = settings.cornerRadius.toFloat(),
                    onValueChange = { saveSettings(settings.copy(cornerRadius = it.toInt())) },
                    valueRange = 0f..32f,
                    steps = 31
                )
            }

            Text(
                "Add the resizable 4 × 2 MinimalClock widget from your launcher’s widget picker.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
    }
}

@Composable
private fun ClockPreview(settings: ClockSettings) {
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalTime.now()
            delay(1_000L)
        }
    }
    val background = if (settings.transparentBackground) {
        Color.Transparent
    } else {
        ClockSettings.composeColor(settings.backgroundColor)
    }
    val radius = settings.cornerRadius.dp
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        shape = RoundedCornerShape(radius),
        colors = CardDefaults.cardColors(containerColor = background),
        border = if (settings.transparentBackground) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        } else {
            null
        }
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val widthFit = maxWidth.value / 3.2f
            val heightFit = maxHeight.value * 0.78f
            Text(
                text = now.format(DateTimeFormatter.ofPattern("HH:mm")),
                color = ClockSettings.composeColor(settings.textColor),
                fontFamily = ClockSettings.composeFontFamily(settings.fontFamily),
                fontWeight = ClockSettings.composeFontWeight(settings.fontWeight),
                fontSize = minOf(widthFit, heightFit).sp,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun ColorPicker(title: String, color: Int, onColorChange: (Int) -> Unit) {
    var hex by remember(color) {
        mutableStateOf(String.format("#%06X", 0xFFFFFF and color))
    }
    val palette = listOf(
        0xFFFFFFFF.toInt(), 0xFF111827.toInt(), 0xFF64748B.toInt(), 0xFFEF4444.toInt(),
        0xFFF97316.toInt(), 0xFFFACC15.toInt(), 0xFF22C55E.toInt(), 0xFF06B6D4.toInt(),
        0xFF3B82F6.toInt(), 0xFF8B5CF6.toInt(), 0xFFEC4899.toInt()
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            palette.forEach { swatch ->
                val selected = color == swatch
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(swatch))
                        .clickable { onColorChange(swatch) }
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        )
                )
            }
        }
        OutlinedTextField(
            value = hex,
            onValueChange = { input ->
                val normalized = input.uppercase().filter { it == '#' || it in '0'..'9' || it in 'A'..'F' }
                hex = normalized.take(7)
                if (hex.matches(Regex("#[0-9A-F]{6}"))) {
                    onColorChange(android.graphics.Color.parseColor(hex))
                }
            },
            label = { Text("Hex color") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SettingDropdown(
    title: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(selected, style = MaterialTheme.typography.bodyLarge)
                TextButton(onClick = { expanded = true }) { Text("Change") }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onSelect(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

private fun fontLabel(value: String): String = when (value) {
    ClockSettings.FONT_SERIF -> "Serif"
    ClockSettings.FONT_MONO -> "Monospace"
    else -> "Sans serif"
}

private fun fontValue(label: String): String = when (label) {
    "Serif" -> ClockSettings.FONT_SERIF
    "Monospace" -> ClockSettings.FONT_MONO
    else -> ClockSettings.FONT_SANS
}

private fun weightLabel(value: String): String = when (value) {
    ClockSettings.WEIGHT_REGULAR -> "Regular"
    ClockSettings.WEIGHT_MEDIUM -> "Medium"
    ClockSettings.WEIGHT_BOLD -> "Bold"
    else -> "Light"
}

private fun weightValue(label: String): String = when (label) {
    "Regular" -> ClockSettings.WEIGHT_REGULAR
    "Medium" -> ClockSettings.WEIGHT_MEDIUM
    "Bold" -> ClockSettings.WEIGHT_BOLD
    else -> ClockSettings.WEIGHT_LIGHT
}
