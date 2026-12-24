package com.minimalclock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import kotlin.math.roundToInt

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
                    onColorChange = {
                        saveSettings(settings.copy(backgroundColor = it))
                    }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Clock outline", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Add a contrasting contour around the time",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.outlineEnabled,
                        onCheckedChange = {
                            saveSettings(settings.copy(outlineEnabled = it))
                        }
                    )
                }
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Background opacity", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "${settings.backgroundOpacity}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Slider(
                        value = settings.backgroundOpacity.toFloat(),
                        onValueChange = {
                            saveSettings(
                                settings.copy(
                                    backgroundOpacity =
                                        ClockSettings.normalizeBackgroundOpacity(it.roundToInt())
                                )
                            )
                        },
                        valueRange = ClockSettings.MIN_BACKGROUND_OPACITY.toFloat()..
                            ClockSettings.MAX_BACKGROUND_OPACITY.toFloat(),
                        steps = 99
                    )
                }
            }

            SettingsSection(title = "Typography") {
                SettingDropdown(
                    title = "Font family",
                    selected = fontLabel(settings.fontFamily),
                    options = listOf(
                        "Sans serif",
                        "Serif",
                        "Monospace",
                        "Condensed sans serif",
                        "Black sans serif",
                        "Casual",
                        "Cursive"
                    ),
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

            SettingsSection(title = "Date") {
                SettingDropdown(
                    title = "Language",
                    selected = dateLanguageLabel(settings.dateLanguage),
                    options = listOf("English", "Hungarian"),
                    onSelect = { saveSettings(settings.copy(dateLanguage = dateLanguageValue(it))) }
                )
                SettingDropdown(
                    title = "Date format",
                    selected = dateFormatLabel(settings.dateFormat),
                    options = listOf("Compact", "Full", "Numeric"),
                    onSelect = { saveSettings(settings.copy(dateFormat = dateFormatValue(it))) }
                )
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Date and weekday size", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "${settings.dateTextSize} sp",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Slider(
                        value = settings.dateTextSize.toFloat(),
                        onValueChange = {
                            saveSettings(
                                settings.copy(dateTextSize = ClockSettings.normalizeDateTextSize(it.roundToInt()))
                            )
                        },
                        valueRange = ClockSettings.MIN_DATE_TEXT_SIZE_SP.toFloat()..
                            ClockSettings.MAX_DATE_TEXT_SIZE_SP.toFloat(),
                        steps = 5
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
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1_000L)
        }
    }
    val background = ClockSettings.composeColor(settings.backgroundColor)
        .copy(alpha = settings.backgroundOpacity / 100f)
    val radius = settings.cornerRadius.dp
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        shape = RoundedCornerShape(radius),
        colors = CardDefaults.cardColors(containerColor = background),
        border = if (settings.backgroundOpacity == ClockSettings.MIN_BACKGROUND_OPACITY) {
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
            val heightFit = maxHeight.value * 0.68f
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                val time = now.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
                val timeSize = minOf(widthFit, heightFit)
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (settings.outlineEnabled) {
                        Text(
                            text = time,
                            color = ClockSettings.composeColor(
                                ClockSettings.outlineColor(settings.textColor)
                            ),
                            fontFamily = ClockSettings.composeFontFamily(settings.fontFamily),
                            fontWeight = ClockSettings.composeFontWeight(settings.fontWeight),
                            fontSize = (timeSize * OUTLINE_TEXT_SIZE_FACTOR).sp,
                            maxLines = 1,
                            softWrap = false,
                            textAlign = TextAlign.Center
                        )
                    }
                    Text(
                        text = time,
                        color = ClockSettings.composeColor(settings.textColor),
                        fontFamily = ClockSettings.composeFontFamily(settings.fontFamily),
                        fontWeight = ClockSettings.composeFontWeight(settings.fontWeight),
                        fontSize = timeSize.sp,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text(
                    text = ClockSettings.formatDate(settings, now.toLocalDate()),
                    color = ClockSettings.composeColor(settings.textColor),
                    fontSize = settings.dateTextSize.sp,
                    maxLines = 1,
                    softWrap = false,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private const val OUTLINE_TEXT_SIZE_FACTOR = 1.08f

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
    var showCustomPicker by remember { mutableStateOf(false) }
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
        TextButton(onClick = { showCustomPicker = true }) {
            Box(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color(color))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            )
            Text("Custom color")
        }
    }
    if (showCustomPicker) {
        ColorPickerDialog(
            initialColor = color,
            onDismiss = { showCustomPicker = false },
            onColorSelected = {
                onColorChange(it)
                showCustomPicker = false
            }
        )
    }
}

@Composable
private fun ColorPickerDialog(
    initialColor: Int,
    onDismiss: () -> Unit,
    onColorSelected: (Int) -> Unit
) {
    var selectedColor by remember(initialColor) { mutableIntStateOf(initialColor) }
    var hex by remember(initialColor) {
        mutableStateOf(String.format("#%06X", 0xFFFFFF and initialColor))
    }
    val initialHsv = remember(initialColor) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(initialColor, it) }
    }
    var hue by remember(initialColor) { mutableStateOf(initialHsv[0]) }
    var saturation by remember(initialColor) { mutableStateOf(initialHsv[1]) }
    var brightness by remember(initialColor) { mutableStateOf(initialHsv[2]) }
    var paletteSize by remember { mutableStateOf(Size.Zero) }
    var hueSliderSize by remember { mutableStateOf(Size.Zero) }

    fun updateSelectedColor(h: Float, s: Float, v: Float) {
        hue = h
        saturation = s
        brightness = v
        selectedColor = android.graphics.Color.HSVToColor(floatArrayOf(h, s, v))
        hex = String.format("#%06X", 0xFFFFFF and selectedColor)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose custom color") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(selectedColor))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                    )
                    Text(hex, style = MaterialTheme.typography.titleMedium)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .onSizeChanged { paletteSize = Size(it.width.toFloat(), it.height.toFloat()) }
                        .pointerInput(hue) {
                            detectDragGestures(
                                onDragStart = { position ->
                                    if (paletteSize.width > 0f && paletteSize.height > 0f) {
                                        val s = (position.x / paletteSize.width).coerceIn(0f, 1f)
                                        val v = (1f - position.y / paletteSize.height).coerceIn(0f, 1f)
                                        updateSelectedColor(hue, s, v)
                                    }
                                },
                                onDrag = { change, _ ->
                                    if (paletteSize.width > 0f && paletteSize.height > 0f) {
                                        change.consume()
                                        val s = (change.position.x / paletteSize.width).coerceIn(0f, 1f)
                                        val v = (1f - change.position.y / paletteSize.height).coerceIn(0f, 1f)
                                        updateSelectedColor(hue, s, v)
                                    }
                                }
                            )
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(Color.hsv(hue, 1f, 1f))
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.White, Color.Transparent)
                            )
                        )
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black)
                            )
                        )
                        val thumb = Offset(
                            x = saturation * size.width,
                            y = (1f - brightness) * size.height
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 9.dp.toPx(),
                            center = thumb,
                            style = Stroke(width = 3.dp.toPx())
                        )
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.6f),
                            radius = 10.dp.toPx(),
                            center = thumb,
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .onSizeChanged { hueSliderSize = Size(it.width.toFloat(), it.height.toFloat()) }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { position ->
                                    if (hueSliderSize.width > 0f) {
                                        val h = (position.x / hueSliderSize.width).coerceIn(0f, 1f) * 360f
                                        updateSelectedColor(h, saturation, brightness)
                                    }
                                },
                                onDrag = { change, _ ->
                                    if (hueSliderSize.width > 0f) {
                                        change.consume()
                                        val h = (change.position.x / hueSliderSize.width).coerceIn(0f, 1f) * 360f
                                        updateSelectedColor(h, saturation, brightness)
                                    }
                                }
                            )
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Red,
                                    Color.Yellow,
                                    Color.Green,
                                    Color.Cyan,
                                    Color.Blue,
                                    Color.Magenta,
                                    Color.Red
                                )
                            ),
                            cornerRadius = CornerRadius(size.height / 2f)
                        )
                        val thumbX = hue / 360f * size.width
                        drawCircle(
                            color = Color.White,
                            radius = 7.dp.toPx(),
                            center = Offset(thumbX, size.height / 2f),
                            style = Stroke(width = 3.dp.toPx())
                        )
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.7f),
                            radius = 8.dp.toPx(),
                            center = Offset(thumbX, size.height / 2f),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }
                OutlinedTextField(
                    value = hex,
                    onValueChange = { input ->
                        val normalized = input.uppercase()
                            .filter { it == '#' || it in '0'..'9' || it in 'A'..'F' }
                            .take(7)
                        hex = normalized
                        if (normalized.matches(Regex("#[0-9A-F]{6}"))) {
                            val color = android.graphics.Color.rgb(
                                normalized.substring(1, 3).toInt(16),
                                normalized.substring(3, 5).toInt(16),
                                normalized.substring(5, 7).toInt(16)
                            )
                            val hsv = FloatArray(3)
                            android.graphics.Color.colorToHSV(color, hsv)
                            selectedColor = color
                            hue = hsv[0]
                            saturation = hsv[1]
                            brightness = hsv[2]
                        }
                    },
                    label = { Text("Hex color") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (hex.matches(Regex("#[0-9A-F]{6}"))) onColorSelected(selectedColor)
                },
                enabled = hex.matches(Regex("#[0-9A-F]{6}"))
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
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
    ClockSettings.FONT_CONDENSED -> "Condensed sans serif"
    ClockSettings.FONT_BLACK -> "Black sans serif"
    ClockSettings.FONT_CASUAL -> "Casual"
    ClockSettings.FONT_CURSIVE -> "Cursive"
    else -> "Sans serif"
}

private fun fontValue(label: String): String = when (label) {
    "Serif" -> ClockSettings.FONT_SERIF
    "Monospace" -> ClockSettings.FONT_MONO
    "Condensed sans serif" -> ClockSettings.FONT_CONDENSED
    "Black sans serif" -> ClockSettings.FONT_BLACK
    "Casual" -> ClockSettings.FONT_CASUAL
    "Cursive" -> ClockSettings.FONT_CURSIVE
    else -> ClockSettings.FONT_SANS
}

private fun dateLanguageLabel(value: String): String = when (value) {
    ClockSettings.DATE_LANGUAGE_HUNGARIAN -> "Hungarian"
    else -> "English"
}

private fun dateLanguageValue(label: String): String = when (label) {
    "Hungarian" -> ClockSettings.DATE_LANGUAGE_HUNGARIAN
    else -> ClockSettings.DATE_LANGUAGE_ENGLISH
}

private fun dateFormatLabel(value: String): String = when (value) {
    ClockSettings.DATE_FORMAT_FULL -> "Full"
    ClockSettings.DATE_FORMAT_NUMERIC -> "Numeric"
    else -> "Compact"
}

private fun dateFormatValue(label: String): String = when (label) {
    "Full" -> ClockSettings.DATE_FORMAT_FULL
    "Numeric" -> ClockSettings.DATE_FORMAT_NUMERIC
    else -> ClockSettings.DATE_FORMAT_COMPACT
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
