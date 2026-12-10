package com.chromatica.studio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.os.Bundle

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ChromaticaApp() }
    }
}

@Composable
private fun ChromaticaApp() {
    var dark by remember { mutableStateOf(false) }
    var hexInput by remember { mutableStateOf("#7C5CFC") }
    var harmony by remember { mutableStateOf("Analogous") }
    val clipboard = LocalClipboardManager.current
    val base = ColorEngine.parseHex(hexInput) ?: Color(0xFF7C5CFC)
    val palette = ColorEngine.palette(base, harmony)
    val ink = ColorEngine.contrastText(base)
    val scheme = if (dark) darkColorScheme(
        primary = Color(0xFFB9A8FF),
        secondary = Color(0xFF8DD8CE),
        background = Color(0xFF11121A),
        surface = Color(0xFF1B1C27)
    ) else lightColorScheme(
        primary = Color(0xFF6650D8),
        secondary = Color(0xFF247F78),
        background = Color(0xFFF7F6FC),
        surface = Color.White
    )

    MaterialTheme(colorScheme = scheme) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("CHROMATICA", fontSize = 12.sp, letterSpacing = 3.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text("Color, with intention.", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    }
                    FilterChip(selected = dark, onClick = { dark = !dark }, label = { Text(if (dark) "Dark" else "Light") })
                }

                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Your starting color", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            BoxSwatch(color = base, size = 58)
                            OutlinedTextField(
                                value = hexInput,
                                onValueChange = { value -> hexInput = value.uppercase().let { if (it.startsWith("#")) it else "#$it" } },
                                label = { Text("HEX color") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text("Try a 6-digit HEX value, for example #7C5CFC.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Color harmony", fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ColorEngine.harmonies.forEach { item ->
                            FilterChip(selected = harmony == item, onClick = { harmony = item }, label = { Text(item) })
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Generated palette", fontWeight = FontWeight.Bold, fontSize = 19.sp, modifier = Modifier.weight(1f))
                        Text("${palette.size} colors", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                        palette.forEach { color ->
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                BoxSwatch(color = color, size = 48)
                                Spacer(Modifier.height(6.dp))
                                Text(ColorEngine.hex(color), fontSize = 9.sp, fontWeight = FontWeight.Medium)
                                Text("Copy", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.clickable { clipboard.setText(AnnotatedString(ColorEngine.hex(color))) }.padding(3.dp))
                            }
                        }
                    }
                }

                Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = base)) {
                    Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("LIVE COLOR PREVIEW", color = ink.copy(alpha = 0.72f), fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                        Text("Make it memorable.", color = ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        Text("A balanced palette is the foundation of a clear visual identity.", color = ink.copy(alpha = 0.86f), fontSize = 14.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(50), color = ink) {
                                Text("Explore palette", color = base, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Text("Preview card", color = ink.copy(alpha = 0.8f), fontSize = 12.sp)
                        }
                    }
                }

                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Accessibility check", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BoxSwatch(color = base, size = 38)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Recommended text: ${if (ink == Color.White) "White" else "Black"}", fontWeight = FontWeight.SemiBold)
                                Text("Contrast ratio: ${"%.2f".format(ColorEngine.contrastRatio(base, ink))}:1", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                            }
                            Text(if (ColorEngine.contrastRatio(base, ink) >= 4.5) "PASS" else "CHECK", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                Button(onClick = { clipboard.setText(AnnotatedString(palette.joinToString(", ") { ColorEngine.hex(it) })) }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text("Copy complete palette")
                }
                Text("MILESTONE 1  •  OFFLINE COLOR STUDIO", modifier = Modifier.align(Alignment.CenterHorizontally), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, letterSpacing = 1.2.sp)
            }
        }
    }
}

@Composable
private fun BoxSwatch(color: Color, size: Int) {
    Surface(
        modifier = Modifier.size(size.dp).clip(RoundedCornerShape(15.dp)).border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f), RoundedCornerShape(15.dp)),
        color = color,
        shape = RoundedCornerShape(15.dp)
    ) {}
}
