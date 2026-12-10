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
    var tab by remember { mutableStateOf("Studio") }
    var previewType by remember { mutableStateOf("Social post") }
    var harmony by remember { mutableStateOf("Analogous") }
    var hexInput by remember { mutableStateOf(PaletteRepository.setting(context, "last_hex").ifBlank { "#7C5CFC" }) }
    var override by remember { mutableStateOf<List<String>?>(null) }
    var saved by remember { mutableStateOf(PaletteRepository.load(context)) }
    var simulation by remember { mutableStateOf("Normal vision") }
    var format by remember { mutableStateOf("CSS") }
    var extracted by remember { mutableStateOf<List<String>>(emptyList()) }
    var editIndex by remember { mutableIntStateOf(-1) }
    var editHex by remember { mutableStateOf("#7C5CFC") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            extracted = extractImagePalette(context, uri)
            if (extracted.isNotEmpty()) { override = extracted; hexInput = extracted.first(); tab = "Studio" }
        }
    }
    val base = ColorEngine.parseHex(hexInput) ?: Color(0xFF7C5CFC)
    val hexes = override ?: ColorEngine.palette(base, harmony).map(ColorEngine::hex)
    val colors = hexes.map { ColorEngine.parseHex(it) ?: Color.Gray }
    val scheme = if (dark) darkColorScheme(primary = Color(0xFFC5B7FF), secondary = Color(0xFF83D9CE), background = Color(0xFF11111A), surface = Color(0xFF1D1C29), surfaceVariant = Color(0xFF302D40))
        else lightColorScheme(primary = Color(0xFF6849C6), secondary = Color(0xFF287F79), background = Color(0xFFF5F2F8), surface = Color.White, surfaceVariant = Color(0xFFECE6F4))
    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    listOf("Studio", "Examples", "Extract", "Library", "Tools").forEach { item ->
                        NavigationBarItem(selected = tab == item, onClick = { tab = item },
                            icon = { Text(when(item) { "Studio" -> "◈"; "Examples" -> "▣"; "Extract" -> "◉"; "Library" -> "▤"; else -> "✳" }, fontSize = 19.sp) },
                            label = { Text(item, fontSize = 10.sp) })
                    }
                }
            }
        ) { insets ->
            Column(Modifier.fillMaxSize().padding(insets)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("CHROMATICA  /  COLOR STUDIO", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.ExtraBold)
                        Text(when(tab) { "Studio" -> "Build your palette."; "Examples" -> "See it in context."; "Extract" -> "Find your colors."; "Library" -> "Your collections."; else -> "Design with confidence." }, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    }
                    TextButton(onClick = { dark = !dark; PaletteRepository.setting(context, "dark", dark.toString()) }) { Text(if(dark) "Dark" else "Light") }
                }
                when(tab) {
                    "Studio" -> Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
                        Text("YOUR COLOR SYSTEM", fontSize = 10.sp, letterSpacing = 1.7.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(20.dp))) {
                            colors.forEachIndexed { i, c -> Box(Modifier.weight(1f).fillMaxHeight().background(c).clickable { editIndex = i; editHex = hexes[i] }, contentAlignment = Alignment.BottomCenter) {
                                Text(hexes[i], modifier = Modifier.padding(bottom = 7.dp), color = if(ColorEngine.contrastRatio(c, Color.Black) > ColorEngine.contrastRatio(c, Color.White)) Color.Black else Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            } }
                        }
                        Card(shape = RoundedCornerShape(23.dp)) {
                            Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Palette editor", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                Text("Tap a swatch to edit it. Every example updates live.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                colors.forEachIndexed { i, c ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(c).clickable { editIndex = i; editHex = hexes[i] })
                                        Column(Modifier.weight(1f).padding(start = 11.dp)) { Text("Color " + (i+1), fontWeight = FontWeight.SemiBold, fontSize = 13.sp); Text(hexes[i], fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                        TextButton(onClick = { editIndex = i; editHex = hexes[i] }) { Text("Edit") }
                                    }
                                }
                                OutlinedTextField(value = hexInput, onValueChange = { v ->
                                    val clean = v.uppercase().filter { it in "0123456789ABCDEF#" }.take(7)
                                    hexInput = if(clean.isNotEmpty() && !clean.startsWith("#")) "#"+clean else clean
                                    override = null
                                    PaletteRepository.setting(context, "last_hex", hexInput)
                                }, label = { Text("Starting HEX color") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Text("COLOR HARMONY", fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    ColorEngine.harmonies.forEach { h -> FilterChip(selected = harmony == h, onClick = { harmony = h; override = null }, label = { Text(h, fontSize = 11.sp) }) }
                                }
                                Button(onClick = { val hsv=FloatArray(3); android.graphics.Color.colorToHSV(base.toArgb(),hsv); hsv[0]=(hsv[0]+Random.nextInt(25,335))%360f; hexInput=ColorEngine.hex(Color(android.graphics.Color.HSVToColor(hsv))); override=null }, modifier = Modifier.fillMaxWidth()) { Text("Generate new palette  ↗") }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) { Text("LIVE EXAMPLE", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold); Text("Your palette, applied.", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                            TextButton(onClick = { tab = "Examples" }) { Text("All examples →") }
                        }
                        ExamplePreview(previewType, colors)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            listOf("Social post","Website","Business card","Mobile app","Poster","Brand board").forEach { FilterChip(selected=previewType==it,onClick={previewType=it},label={Text(it,fontSize=10.sp)}) }
                        }
                        Button(onClick={saved=(listOf(hexes)+saved).take(50);PaletteRepository.save(context,saved)},modifier=Modifier.fillMaxWidth()) { Text("Save palette") }
                        Spacer(Modifier.height(8.dp))
                    }
                    "Examples" -> Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                        Text("Pick a canvas. Your current palette is applied instantly to every example.", fontSize=13.sp, color=MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            listOf("Social post","Website","Business card","Mobile app","Poster","Brand board").forEach { FilterChip(selected=previewType==it,onClick={previewType=it},label={Text(it,fontSize=10.sp)}) }
                        }
                        ExamplePreview(previewType, colors)
                        listOf("Social post","Website","Business card","Mobile app","Poster","Brand board").filter { it!=previewType }.forEach { kind ->
                            Text(kind, fontWeight=FontWeight.Bold)
                            ExamplePreview(kind,colors)
                        }
                    }
                    "Extract" -> Column(Modifier.weight(1f).padding(18.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) {
                        Text("Extract a color system from any photo.")
                        Button(onClick={picker.launch("image/*")},modifier=Modifier.fillMaxWidth()){Text("Choose photo")}
                        if(extracted.isNotEmpty()) {
                            Row(Modifier.fillMaxWidth().height(75.dp).clip(RoundedCornerShape(15.dp))) { extracted.forEach { Box(Modifier.weight(1f).fillMaxHeight().background(ColorEngine.parseHex(it)?:Color.Gray)) } }
                            Button(onClick={override=extracted;hexInput=extracted.first();tab="Studio"},modifier=Modifier.fillMaxWidth()){Text("Edit extracted palette")}
                        }
                    }
                    "Library" -> Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
                        Text("Saved palettes are stored on this device.", color=MaterialTheme.colorScheme.onSurfaceVariant)
                        saved.forEachIndexed { i, p -> Card(shape=RoundedCornerShape(18.dp)) {
                            Column(Modifier.fillMaxWidth().padding(13.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment=Alignment.CenterVertically){Text("Palette "+(saved.size-i),modifier=Modifier.weight(1f),fontWeight=FontWeight.Bold);TextButton(onClick={saved=saved.filterIndexed{j,_->j!=i};PaletteRepository.save(context,saved)}){Text("Delete")};TextButton(onClick={override=p;hexInput=p.first();tab="Studio"}){Text("Open")}}
                                Row(Modifier.fillMaxWidth().height(42.dp).clip(RoundedCornerShape(9.dp))){p.forEach{Box(Modifier.weight(1f).fillMaxHeight().background(ColorEngine.parseHex(it)?:Color.Gray))}}
                            }
                        } }
                    }
                    else -> ToolsScreen(colors=hexes,parsed=colors,simulation=simulation,onSimulation={simulation=it},format=format,onFormat={format=it},clipboard=clipboard,context=context,picker=picker,extracted=extracted,onColors={override=it;hexInput=it.first();tab="Studio"})
                }
            }
        }
    }
    if(editIndex>=0) AlertDialog(onDismissRequest={editIndex=-1},title={Text("Edit color "+(editIndex+1))},
        text={Column(verticalArrangement=Arrangement.spacedBy(10.dp)){Box(Modifier.fillMaxWidth().height(60.dp).clip(RoundedCornerShape(12.dp)).background(ColorEngine.parseHex(editHex)?:Color.Gray));OutlinedTextField(value=editHex,onValueChange={editHex=it.uppercase().filter{c->c in "0123456789ABCDEF#"}.take(7)},label={Text("HEX")},singleLine=true)}},
        confirmButton={TextButton(onClick={if(ColorEngine.parseHex(editHex)!=null){override=hexes.mapIndexed{i,h->if(i==editIndex)editHex else h};if(editIndex==0)hexInput=editHex};editIndex=-1}){Text("Apply")}},
        dismissButton={TextButton(onClick={editIndex=-1}){Text("Cancel")}})
}

@Composable
private fun ExamplePreview(kind: String, colors: List<Color>) {
    val a=colors.getOrElse(0){Color(0xFF6650D8)}
    val b=colors.getOrElse(1){Color(0xFF9278C9)}
    val c=colors.getOrElse(2){Color(0xFFD2A9C5)}
    val d=colors.getOrElse(3){Color(0xFFE8C8C8)}
    val e=colors.getOrElse(4){Color(0xFFF3E4D7)}
    val ink=if(ColorEngine.contrastRatio(a,Color.Black)>ColorEngine.contrastRatio(a,Color.White)) Color.Black else Color.White
    Card(shape=RoundedCornerShape(23.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically){Text(kind.uppercase(),modifier=Modifier.weight(1f),fontSize=10.sp,letterSpacing=1.5.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurfaceVariant);Text("LIVE PREVIEW",fontSize=9.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.primary)}
            when(kind) {
                "Social post" -> Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Brush.linearGradient(listOf(a,b,c))).padding(22.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Text("THE NEW COLLECTION",color=ink.copy(alpha=.8f),fontSize=9.sp,letterSpacing=2.sp)
                    Text("Make room\\nfor beautiful.",color=ink,fontSize=30.sp,lineHeight=32.sp,fontWeight=FontWeight.Black)
                    Text("A little color changes everything.",color=ink,fontSize=11.sp)
                    Box(Modifier.align(Alignment.End).clip(CircleShape).background(e).padding(horizontal=14.dp,vertical=8.dp)){Text("DISCOVER",color=a,fontSize=9.sp,fontWeight=FontWeight.Bold)}
                }
                "Website" -> Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(e).padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(20.dp).clip(RoundedCornerShape(6.dp)).background(a));Text("  studio north",modifier=Modifier.weight(1f),color=a,fontWeight=FontWeight.Bold);Text("MENU",color=a,fontSize=9.sp)}
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(a,b))).padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text("DESIGN THAT FEELS LIKE YOU",color=ink,fontSize=8.sp);Text("Ideas into\\nidentity.",color=ink,fontSize=27.sp,lineHeight=28.sp,fontWeight=FontWeight.Black);Text("Thoughtful visuals for ambitious brands.",color=ink,fontSize=10.sp);Text("Explore work  ↗",color=a,fontWeight=FontWeight.Bold)}
                    Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf(b,c,d).forEach{Box(Modifier.weight(1f).height(30.dp).clip(RoundedCornerShape(6.dp)).background(it))}}
                }
                "Business card" -> Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.fillMaxWidth().aspectRatio(1.65f).clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(a,b))).padding(19.dp)){Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.SpaceBetween){Text("CHROMA",color=ink,fontWeight=FontWeight.Black,letterSpacing=3.sp);Column{Text("Alex Morgan",color=ink,fontSize=22.sp,fontWeight=FontWeight.Bold);Text("CREATIVE DIRECTOR  ·  hello@studio.design",color=ink,fontSize=9.sp)}}}
                    Box(Modifier.fillMaxWidth().aspectRatio(1.65f).clip(RoundedCornerShape(16.dp)).background(e).padding(19.dp)){Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.SpaceBetween){Text("C / S",color=a,fontSize=24.sp,fontWeight=FontWeight.Black);Text("Ideas made visible.",color=a,fontSize=20.sp,fontWeight=FontWeight.Bold);Text("BRAND STRATEGY  •  VISUAL DESIGN",color=a,fontSize=8.sp)}}
                }
                "Mobile app" -> Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(e).padding(12.dp),horizontalArrangement=Arrangement.Center) {
                    Column(Modifier.widthIn(max=245.dp).clip(RoundedCornerShape(22.dp)).background(a).padding(14.dp),verticalArrangement=Arrangement.spacedBy(11.dp)){Text("◈  your brand",color=ink,fontWeight=FontWeight.Bold);Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(b).padding(14.dp)){Text("GOOD MORNING",color=ink,fontSize=8.sp);Text("Find your\\nnext favorite.",color=ink,fontSize=23.sp,lineHeight=24.sp,fontWeight=FontWeight.Black)};Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf(c,d,e).forEach{Box(Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(8.dp)).background(it))}};Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp)).background(e).padding(11.dp)){Text("Explore collection →",color=a,fontWeight=FontWeight.Bold,fontSize=10.sp)}}
                }
                "Poster" -> Box(Modifier.fillMaxWidth().aspectRatio(.82f).clip(RoundedCornerShape(16.dp)).background(a).padding(22.dp)){Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.SpaceBetween){Text("A NEW PERSPECTIVE",color=ink,fontSize=9.sp,letterSpacing=2.sp);Column{Text("COLOR\\nOUTSIDE\\nthe lines.",color=ink,fontSize=38.sp,lineHeight=39.sp,fontWeight=FontWeight.Black);Box(Modifier.fillMaxWidth().height(8.dp).background(Brush.horizontalGradient(listOf(b,c,d,e))))};Text("CREATIVE WEEK  /  2026",color=ink,fontSize=9.sp)}}
                else -> Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(e).padding(15.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){Text("BRAND IDENTITY SYSTEM",color=a,fontSize=9.sp,letterSpacing=2.sp,fontWeight=FontWeight.Bold);Row(Modifier.fillMaxWidth().height(66.dp).clip(RoundedCornerShape(8.dp))){colors.forEach{Box(Modifier.weight(1f).fillMaxHeight().background(it))}};Text("Aa  Chromatica Studio",color=a,fontSize=24.sp,fontWeight=FontWeight.Black);Text("A considered palette for a memorable identity.",color=a,fontSize=11.sp);Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){listOf("Aa","◈","✳").forEachIndexed{i,label->Box(Modifier.size(48.dp).clip(RoundedCornerShape(9.dp)).background(colors[(i+1)%colors.size]),contentAlignment=Alignment.Center){Text(label,color=if(ColorEngine.contrastRatio(colors[(i+1)%colors.size],Color.Black)>4.5)Color.Black else Color.White,fontSize=19.sp,fontWeight=FontWeight.Bold)}}}}
            }
        }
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
