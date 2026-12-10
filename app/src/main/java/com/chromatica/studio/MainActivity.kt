package com.chromatica.studio

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.LinearGradient
import android.graphics.Shader
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ChromaticaApp() }
    }
}

private val presets = listOf(
    "Velvet dusk" to listOf("#25143B","#56345F","#986080","#D18A91","#F0C5A6"),
    "Glass ocean" to listOf("#062B45","#087E8B","#24A6A1","#8BD7C7","#D9F2E6"),
    "Solar flare" to listOf("#542344","#A13E55","#E56B50","#F6A65B","#FFE0A3"),
    "Moss & clay" to listOf("#283D32","#536B4D","#A0A878","#D1B58A","#E8D9C5"),
    "Soft focus" to listOf("#6F7897","#A7A9C7","#D0BBD5","#E8C8C8","#F3E4D7"),
    "After hours" to listOf("#111827","#273449","#46566D","#8B6F91","#D49A9C"),
    "Citrus club" to listOf("#244F3C","#6C9B45","#D6C84A","#F3A53B","#E85D3F"),
    "Rosewater" to listOf("#774C60","#B77B83","#D9A6A1","#F0C9B8","#F7E7D5"),
    "Nordic air" to listOf("#30465C","#66869A","#A7C1C5","#D4E0D8","#F1EEE5"),
    "Electric bloom" to listOf("#27165E","#5636B5","#A34DE0","#F05A9D","#FFB65C"),
    "Desert modern" to listOf("#4A3027","#91664B","#C99A6B","#E4C7A0","#F2E7D2"),
    "Midnight ink" to listOf("#0D1321","#1D2D44","#3E5C76","#748CAB","#F0EBD8"),
    "Peach studio" to listOf("#713F3A","#B86F62","#E69A7A","#F3C1A1","#FAE6D0"),
    "Botanical" to listOf("#173F35","#2E6B57","#6B9B76","#B5CDA8","#E5E8CF"),
    "Candy glass" to listOf("#5E548E","#9F86C0","#BE95C4","#E0B1CB","#FBE4D8"),
    "Monochrome" to listOf("#17191F","#454A54","#858B96","#C5C8CE","#F1F2F4"),
    "Blue hour" to listOf("#14213D","#315A80","#5C91B5","#A7C7D9","#E5EEF2"),
    "Papaya" to listOf("#653B32","#B6533C","#E98248","#F4B65E","#F9E2A7"),
    "Lilac haze" to listOf("#49416D","#766A9E","#A99BC8","#D0C2DE","#F0E9F2"),
    "Forest floor" to listOf("#26352B","#4C6045","#87936A","#B9AD83","#DED1B3"),
    "Signal" to listOf("#172554","#2563EB","#06B6D4","#FACC15","#F97316"),
    "Cocoa cream" to listOf("#49352C","#80624E","#B18A6B","#D8BFA2","#F2E6D6"),
    "Poolside" to listOf("#075985","#0E7490","#22A6A1","#8ED8C8","#F0F9E8"),
    "Cherry soda" to listOf("#54152B","#922B4C","#D64F68","#F28B83","#FFD1A8"),
    "Stone & sage" to listOf("#454B45","#788477","#AEB7A5","#D6D8C9","#F1EEE4"),
    "Golden hour" to listOf("#49352B","#96613E","#D08A48","#F0B85C","#F8DFA0"),
    "Iris" to listOf("#34305E","#615C9B","#8987C7","#B9B6DF","#E7E4F2"),
    "Terracotta" to listOf("#5B3028","#914B39","#C87555","#E4A27D","#F1D1B5"),
    "Arctic pop" to listOf("#16324F","#326789","#5DA9A0","#A8DADC","#F1FAEE"),
    "Night market" to listOf("#211A35","#4A2C59","#8A3D69","#D45D58","#F4A259")
)

@Composable
private fun ChromaticaApp() {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var dark by remember { mutableStateOf(PaletteRepository.setting(context, "dark") == "true") }
    var hexInput by remember { mutableStateOf(PaletteRepository.setting(context, "last_hex").ifBlank { "#7C5CFC" }) }
    var harmony by remember { mutableStateOf("Analogous") }
    var tab by remember { mutableStateOf("Studio") }
    var angle by remember { mutableFloatStateOf(135f) }
    var gradientType by remember { mutableStateOf("Linear") }
    var textScale by remember { mutableFloatStateOf(1f) }
    var activePreset by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(PaletteRepository.load(context)) }
    var extracted by remember { mutableStateOf<List<String>>(emptyList()) }
    var exportFormat by remember { mutableStateOf("CSS") }
    var simulation by remember { mutableStateOf("Normal vision") }
    var locked by remember { mutableStateOf(setOf<Int>()) }
    var editIndex by remember { mutableIntStateOf(-1) }
    var editHex by remember { mutableStateOf("#FFFFFF") }
    var paletteOverride by remember { mutableStateOf<List<String>?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            extracted = extractImagePalette(context, uri)
            if (extracted.isNotEmpty()) {
                hexInput = extracted.first()
                paletteOverride = extracted
                activePreset = "Image"
            }
        }
    }
    val base = ColorEngine.parseHex(hexInput) ?: Color(0xFF7C5CFC)
    val generated = ColorEngine.palette(base, harmony)
    val palette = (paletteOverride ?: generated.map(ColorEngine::hex)).mapIndexed { i, h ->
        ColorEngine.parseHex(h) ?: generated[i]
    }
    val scheme = if (dark) darkColorScheme(
        primary = Color(0xFFC1B5FF), secondary = Color(0xFF83D9CE),
        background = Color(0xFF10121A), surface = Color(0xFF1B1E29),
        surfaceVariant = Color(0xFF292D3A)
    ) else lightColorScheme(
        primary = Color(0xFF6650D8), secondary = Color(0xFF247F78),
        background = Color(0xFFF6F5FA), surface = Color.White,
        surfaceVariant = Color(0xFFECEAF4)
    )

    MaterialTheme(colorScheme = scheme) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("CHROMATICA  /  COLOR STUDIO", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                        Text("Color, with intention.", fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    }
                    FilterChip(selected = dark, onClick = {
                        dark = !dark
                        PaletteRepository.setting(context, "dark", dark.toString())
                    }, label = { Text(if (dark) "Dark" else "Light") })
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Studio", "Extract", "Accessibility", "Saved", "Export").forEach {
                        FilterChip(selected = tab == it, onClick = { tab = it }, label = { Text(it) })
                    }
                }

                when (tab) {
                    "Studio" -> {
                        SectionCard("01  /  Starting color", "Enter a HEX value or select a swatch.") {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Swatch(base, 58)
                                OutlinedTextField(
                                    value = hexInput,
                                    onValueChange = {
                                        val v = it.uppercase().filter { c -> c in "0123456789ABCDEF#" }.take(7)
                                        hexInput = if (v.isNotEmpty() && !v.startsWith("#")) "#$v" else v
                                        paletteOverride = null
                                        activePreset = ""
                                        PaletteRepository.setting(context, "last_hex", hexInput)
                                    },
                                    label = { Text("HEX color") }, singleLine = true, modifier = Modifier.weight(1f)
                                )
                            }
                            Text("Harmony", fontWeight = FontWeight.SemiBold)
                            FlowChips(ColorEngine.harmonies, harmony) { harmony = it; paletteOverride = null; activePreset = "" }
                            Text("Quick palettes", fontWeight = FontWeight.SemiBold)
                            FlowChips(presets.map { it.first }, activePreset) { name ->
                                val preset = presets.first { it.first == name }
                                paletteOverride = preset.second
                                hexInput = preset.second.first()
                                activePreset = name
                            }
                            Button(onClick = {
                                val previous = palette.map(ColorEngine::hex)
                                val shift = Random.nextInt(15, 346)
                                val hsv = FloatArray(3)
                                android.graphics.Color.colorToHSV(base.toArgb(), hsv)
                                hsv[0] = (hsv[0] + shift) % 360f
                                val nextBase = Color(android.graphics.Color.HSVToColor(hsv))
                                hexInput = ColorEngine.hex(nextBase)
                                val nextPalette = ColorEngine.palette(nextBase, harmony).mapIndexed { index, color ->
                                    if (index in locked) previous[index] else ColorEngine.hex(color)
                                }
                                paletteOverride = nextPalette
                                activePreset = ""
                            }, modifier = Modifier.fillMaxWidth()) { Text("Regenerate palette  ↻") }
                        }
                        SectionCard("02  /  Your palette", "Tap a color to make it the new starting point. Lock colors before regenerating.") {
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                                palette.forEachIndexed { i, c ->
                                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(Modifier.fillMaxWidth().height(74.dp).clip(RoundedCornerShape(13.dp)).background(c).clickable {
                                            hexInput = ColorEngine.hex(c); paletteOverride = null; activePreset = ""
                                        })
                                        Text(ColorEngine.hex(c), fontSize = 9.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { editIndex = i; editHex = ColorEngine.hex(c) })
                                        Text(if (i in locked) "🔒" else "Lock", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.clickable { locked = if (i in locked) locked - i else locked + i })
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { clipboard.setText(AnnotatedString(palette.joinToString("\n") { ColorEngine.hex(it) })) }, modifier = Modifier.weight(1f)) { Text("Copy HEX") }
                                OutlinedButton(onClick = { saved = (listOf(palette.map(ColorEngine::hex)) + saved).take(40); PaletteRepository.save(context, saved) }, modifier = Modifier.weight(1f)) { Text("Save palette") }
                            }
                        }
                        SectionCard("03  /  Gradient playground", "Switch between linear and radial blends, tune the angle and preview your colors.") {
                            FlowChips(listOf("Linear", "Radial"), gradientType) { gradientType = it }
                            val gradientBrush = if (gradientType == "Radial") Brush.radialGradient(palette) else Brush.linearGradient(palette, start = androidx.compose.ui.geometry.Offset.Zero, end = androidx.compose.ui.geometry.Offset(900f * kotlin.math.cos(Math.toRadians(angle.toDouble())).toFloat(), 900f * kotlin.math.sin(Math.toRadians(angle.toDouble())).toFloat()))
                            Box(Modifier.fillMaxWidth().height(155.dp).clip(RoundedCornerShape(20.dp)).background(gradientBrush))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Angle", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                Text("${angle.roundToInt()}°")
                            }
                            Slider(value = angle, onValueChange = { angle = it }, valueRange = 0f..360f)
                            Text("Preview template", fontWeight = FontWeight.SemiBold)
                            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Brush.linearGradient(palette)).padding(22.dp)) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("YOUR NEXT IDEA", color = ColorEngine.contrastText(palette[2]).copy(alpha = .8f), fontSize = 10.sp, letterSpacing = 2.sp)
                                    Text("Make it memorable.", color = ColorEngine.contrastText(palette[2]), fontSize = (25 * textScale).sp, fontWeight = FontWeight.Bold)
                                    Text("A visual identity begins with a thoughtful palette.", color = ColorEngine.contrastText(palette[2]), fontSize = (13 * textScale).sp)
                                }
                            }
                            Text("Typography scale  ·  ${textScale.roundToInt()}00%", fontSize = 12.sp)
                            Slider(value = textScale, onValueChange = { textScale = it }, valueRange = .8f..1.4f)
                        }
                    }
                    "Extract" -> {
                        SectionCard("Image color extraction", "Choose a photo. Chromatica samples its dominant colors locally on your device.") {
                            Button(onClick = { picker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text("Choose image") }
                            if (extracted.isNotEmpty()) {
                                Text("Dominant colors", fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    extracted.forEach { h -> Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Swatch(ColorEngine.parseHex(h) ?: Color.Gray, 46)
                                        Text(h, fontSize = 9.sp)
                                    } }
                                }
                                OutlinedButton(onClick = { hexInput = extracted.first(); paletteOverride = extracted; tab = "Studio" }, modifier = Modifier.fillMaxWidth()) { Text("Use extracted palette") }
                            } else Text("No image selected yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    "Accessibility" -> {
                        SectionCard("Contrast checker", "WCAG contrast guidance for normal and large text.") {
                            val blackRatio = ColorEngine.contrastRatio(base, Color.Black)
                            val whiteRatio = ColorEngine.contrastRatio(base, Color.White)
                            val best = if (blackRatio >= whiteRatio) Color.Black else Color.White
                            Text("Best text: ${if (best == Color.Black) "Black" else "White"}", fontWeight = FontWeight.Bold)
                            Text("Contrast ratio: ${"%.2f".format(ColorEngine.contrastRatio(base, best))}:1")
                            Text(if (ColorEngine.contrastRatio(base, best) >= 4.5) "AA normal text: PASS" else "AA normal text: FAIL")
                            Text(if (ColorEngine.contrastRatio(base, best) >= 3.0) "AA large text: PASS" else "AA large text: FAIL")
                        }
                        SectionCard("Color-vision simulation", "Preview how each palette color may appear under common color-vision deficiencies.") {
                            FlowChips(listOf("Normal vision", "Protanopia", "Deuteranopia", "Tritanopia"), simulation) { simulation = it }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                palette.forEach { c ->
                                    val shown = if (simulation == "Normal vision") c else ColorEngine.simulate(c, simulation)
                                    Box(Modifier.weight(1f).height(75.dp).clip(RoundedCornerShape(12.dp)).background(shown))
                                }
                            }
                            Text("Simulation is an approximation, not a clinical diagnostic.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    "Saved" -> {
                        SectionCard("Your saved palettes", "Stored locally on this device. No account required.") {
                            if (saved.isEmpty()) Text("No saved palettes yet.")
                            saved.forEachIndexed { index, colors ->
                                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Palette ${saved.size - index}", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                        TextButton(onClick = { saved = saved.filterIndexed { i, _ -> i != index }; PaletteRepository.save(context, saved) }) { Text("Delete") }
                                        TextButton(onClick = { paletteOverride = colors; hexInput = colors.firstOrNull() ?: "#7C5CFC"; tab = "Studio" }) { Text("Open") }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        colors.forEach { h -> Box(Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(8.dp)).background(ColorEngine.parseHex(h) ?: Color.Gray)) }
                                    }
                                }
                                HorizontalDivider()
                            }
                        }
                    }
                    "Export" -> {
                        SectionCard("Export your work", "Copy or share color values and gradient code.") {
                            FlowChips(listOf("HEX", "RGB", "HSL", "CSS", "JSON", "SVG"), exportFormat) { exportFormat = it }
                            val output = ColorEngine.export(palette, exportFormat, angle.roundToInt())
                            OutlinedTextField(value = output, onValueChange = {}, readOnly = true, modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp, max = 230.dp))
                            Button(onClick = { clipboard.setText(AnnotatedString(output)) }, modifier = Modifier.fillMaxWidth()) { Text("Copy $exportFormat") }
                            OutlinedButton(onClick = { shareText(context, output, "Chromatica $exportFormat export") }, modifier = Modifier.fillMaxWidth()) { Text("Share $exportFormat") }
                            OutlinedButton(onClick = { sharePng(context, palette, angle.roundToInt()) }, modifier = Modifier.fillMaxWidth()) { Text("Export gradient PNG") }
                        }
                    }
                }
                Text("CHROMATICA  •  OFFLINE-FIRST COLOR WORKSPACE", modifier = Modifier.align(Alignment.CenterHorizontally), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, letterSpacing = 1.sp)
            }
        }
    }
    if (editIndex >= 0) {
        val index = editIndex
        AlertDialog(
            onDismissRequest = { editIndex = -1 },
            title = { Text("Edit color " + (index + 1)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.fillMaxWidth().height(58.dp).clip(RoundedCornerShape(12.dp)).background(ColorEngine.parseHex(editHex) ?: Color.Gray))
                    OutlinedTextField(value = editHex, onValueChange = { editHex = it.uppercase().filter { ch -> ch in "0123456789ABCDEF#" }.take(7) }, label = { Text("HEX color") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val parsedColor = ColorEngine.parseHex(editHex)
                    if (parsedColor != null) {
                        paletteOverride = palette.mapIndexed { i, color -> if (i == index) ColorEngine.hex(parsedColor) else ColorEngine.hex(color) }
                    }
                    editIndex = -1
                }) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { editIndex = -1 }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ToolsScreen(
    colors: List<String>,
    parsed: List<Color>,
    simulation: String,
    onSimulation: (String) -> Unit,
    format: String,
    onFormat: (String) -> Unit,
    clipboard: androidx.compose.ui.platform.ClipboardManager,
    context: Context,
    picker: androidx.activity.compose.ManagedActivityResultLauncher<String, Uri?>,
    extracted: List<String>,
    onColors: (List<String>) -> Unit
) {
    val base = parsed.firstOrNull() ?: Color(0xFF7C5CFC)
    val blackRatio = ColorEngine.contrastRatio(base, Color.Black)
    val whiteRatio = ColorEngine.contrastRatio(base, Color.White)
    val best = if (blackRatio >= whiteRatio) Color.Black else Color.White
    val export = ColorEngine.export(parsed, format, 135)
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Color tools", fontSize = 28.sp, fontWeight = FontWeight.Black)
            Text("Check, extract, simulate and export your color systems.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Card(shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Accessibility checker", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(66.dp).clip(RoundedCornerShape(14.dp)).background(base), contentAlignment = Alignment.Center) {
                            Text("Aa", color = best, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Best readable text: " + if (best == Color.Black) "Black" else "White", fontWeight = FontWeight.SemiBold)
                            Text("Contrast " + "%.2f".format(if (best == Color.Black) blackRatio else whiteRatio) + ":1", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    listOf("AA normal text" to 4.5, "AA large text" to 3.0, "AAA normal text" to 7.0).forEach { (label, target) ->
                        val ratio = if (best == Color.Black) blackRatio else whiteRatio
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(if (ratio >= target) Icons.Rounded.CheckCircle else Icons.Rounded.Warning, null, tint = if (ratio >= target) Color(0xFF23966D) else MaterialTheme.colorScheme.error)
                            Text(label, modifier = Modifier.weight(1f))
                            Text(if (ratio >= target) "PASS" else "FAIL", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Color vision preview", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf("Normal vision", "Protanopia", "Deuteranopia", "Tritanopia").forEach {
                            FilterChip(selected = simulation == it, onClick = { onSimulation(it) }, label = { Text(it, fontSize = 11.sp) })
                        }
                    }
                    Row(Modifier.fillMaxWidth().height(72.dp).clip(RoundedCornerShape(14.dp))) {
                        parsed.forEach { color ->
                            val shown = if (simulation == "Normal vision") color else ColorEngine.simulate(color, simulation)
                            Box(Modifier.weight(1f).fillMaxHeight().background(shown))
                        }
                    }
                    Text("Simulation is an approximation intended for design review.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Extract colors from a photo", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Choose an image and build a palette from its dominant tones. Processing happens on-device.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = { picker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Rounded.ImageSearch, null); Text("Choose image") }
                    if (extracted.isNotEmpty()) {
                        Row(Modifier.fillMaxWidth().height(55.dp).clip(RoundedCornerShape(12.dp))) { extracted.forEach { Box(Modifier.weight(1f).fillMaxHeight().background(ColorEngine.parseHex(it) ?: Color.Gray)) } }
                        Button(onClick = { onColors(extracted) }, modifier = Modifier.fillMaxWidth()) { Text("Use extracted palette") }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Developer export", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf("HEX", "RGB", "HSL", "CSS", "JSON", "SVG").forEach { FilterChip(selected = format == it, onClick = { onFormat(it) }, label = { Text(it) }) }
                    }
                    OutlinedTextField(value = export, onValueChange = {}, readOnly = true, modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp, max = 220.dp))
                    Button(onClick = { clipboard.setText(AnnotatedString(export)) }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Rounded.ContentCopy, null); Text("Copy $format") }
                    OutlinedButton(onClick = { shareText(context, export, "Chromatica $format export") }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Rounded.Share, null); Text("Share export") }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            content()
        }
    }
}

@Composable
private fun FlowChips(items: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.chunked(3).forEach { group ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                group.forEach { item -> FilterChip(selected = selected == item, onClick = { onSelect(item) }, label = { Text(item, fontSize = 11.sp) }) }
            }
        }
    }
}

@Composable
private fun Swatch(color: Color, size: Int) {
    Box(Modifier.size(size.dp).clip(RoundedCornerShape(15.dp)).background(color).border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .18f), RoundedCornerShape(15.dp)))
}

private fun extractImagePalette(context: Context, uri: Uri): List<String> {
    return try {
        val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return emptyList()
        val scaled = Bitmap.createScaledBitmap(bitmap, 48, 48, true)
        val counts = mutableMapOf<Int, Int>()
        for (y in 0 until scaled.height step 2) for (x in 0 until scaled.width step 2) {
            val pixel = scaled.getPixel(x, y)
            val r = (android.graphics.Color.red(pixel) / 32) * 32
            val g = (android.graphics.Color.green(pixel) / 32) * 32
            val b = (android.graphics.Color.blue(pixel) / 32) * 32
            val key = android.graphics.Color.rgb(r, g, b)
            counts[key] = (counts[key] ?: 0) + 1
        }
        counts.entries.sortedByDescending { it.value }.map { Color(it.key).let(ColorEngine::hex) }.distinct().take(5)
    } catch (_: Exception) { emptyList() }
}

private fun shareText(context: Context, text: String, subject: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share from Chromatica"))
}

private fun sharePng(context: Context, colors: List<Color>, angle: Int) {
    try {
        val bitmap = Bitmap.createBitmap(1200, 700, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val stops = colors.map { it.toArgb() }.toIntArray()
        val positions = colors.indices.map { it.toFloat() / (colors.size - 1).coerceAtLeast(1) }.toFloatArray()
        val radians = Math.toRadians(angle.toDouble())
        val cx = 600f
        val cy = 350f
        val dx = (kotlin.math.cos(radians) * 850).toFloat()
        val dy = (kotlin.math.sin(radians) * 850).toFloat()
        paint.shader = LinearGradient(cx - dx / 2, cy - dy / 2, cx + dx / 2, cy + dy / 2, stops, positions, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, 1200f, 700f, paint)
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "chromatica-gradient.png")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share gradient PNG"))
    } catch (_: Exception) { }
}
