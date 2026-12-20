package com.example.patheesate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

private val Cream = Color(0xFFF5EFE4)
private val Brown = Color(0xFF704A2C)
private val Dark = Color(0xFF382719)
private val Gold = Color(0xFFC18B43)
private val Soft = Color(0xFFE7D8C2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PatheeApp() }
    }
}

@Composable
fun PatheeApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("pathee", 0) }
    var beadCount by remember { mutableIntStateOf(prefs.getInt("beadCount", 108)) }
    var progress by remember { mutableIntStateOf(prefs.getInt("progress", 0)) }
    var rounds by remember { mutableIntStateOf(prefs.getInt("rounds", 0)) }
    var mode by remember { mutableStateOf("both") }
    var showSettings by remember { mutableStateOf(false) }

    fun save() {
        prefs.edit().putInt("beadCount", beadCount).putInt("progress", progress)
            .putInt("rounds", rounds).apply()
    }
    fun tick() {
        progress++
        if (progress >= beadCount) { progress = 0; rounds++ }
        save()
    }
    fun reset() { progress = 0; rounds = 0; save() }

    MaterialTheme(colorScheme = lightColorScheme(
        primary = Brown, secondary = Gold, background = Cream, surface = Color.White
    )) {
        Surface(Modifier.fillMaxSize(), color = Cream) {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("ပတီးစိတ်", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Dark)
                        Text("သတိ • သဒ္ဓါ • စိတ်တည်ငြိမ်မှု", fontSize = 12.sp, color = Brown)
                    }
                    TextButton(onClick = { showSettings = true }) { Text("⚙ ပြင်ဆင်ရန်") }
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ModeChip("ပတီးပုံစံ", mode == "beads") { mode = "beads" }
                    ModeChip("ကောင်တာ", mode == "counter") { mode = "counter" }
                    ModeChip("နှစ်မျိုးလုံး", mode == "both") { mode = "both" }
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Stat("ပတီးစေ့", "$beadCount လုံး")
                    Stat("ယခုအကြိမ်", "${progress + 1} / $beadCount")
                    Stat("ပြီးခဲ့သောပတ်", "$rounds ပတ်")
                }
                Spacer(Modifier.height(10.dp))
                if (mode != "counter") {
                    Text("ပတီးစေ့တစ်လုံးကို နှိပ်ပြီး စိတ်ပါ", color = Brown, fontSize = 13.sp)
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        MalaRing(beadCount, progress, onTap = { tick() })
                    }
                } else {
                    Spacer(Modifier.weight(1f))
                    CounterPanel(progress, beadCount, rounds, onTap = { tick() })
                    Spacer(Modifier.weight(1f))
                }
                if (mode == "both") {
                    Spacer(Modifier.height(8.dp))
                    Text("အမြန်ရေတွက်ရန်", color = Brown, fontSize = 12.sp)
                    CounterPanel(progress, beadCount, rounds, compact = true, onTap = { tick() })
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { if (progress > 0) { progress--; save() } },
                        modifier = Modifier.weight(1f)) { Text("နောက်ပြန်") }
                    Button(onClick = { reset() }, modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Brown)) { Text("အစမှပြန်စ") }
                }
                Spacer(Modifier.height(4.dp))
                Text("ပတီးခေါင်းကို ကျော်မနင်းဘဲ မိမိဓလေ့အတိုင်း အသုံးပြုနိုင်သည်။",
                    fontSize = 10.sp, color = Brown)
            }
        }
    }

    if (showSettings) {
        AlertDialog(
            onDismissRequest = { showSettings = false },
            title = { Text("ပတီးအရေအတွက် ရွေးချယ်ရန်") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(27, 54, 108).forEach { n ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = beadCount == n, onClick = {
                                beadCount = n; progress = 0; rounds = 0; save()
                            })
                            Text("$n လုံး")
                        }
                    }
                    Text("“အားလုံး” ဆိုသည်မှာ ၂၇၊ ၅၄၊ ၁၀၈ လုံးထဲမှ ရွေးချယ်အသုံးပြုနိုင်ခြင်း ဖြစ်သည်။",
                        fontSize = 12.sp, color = Brown)
                }
            },
            confirmButton = { TextButton(onClick = { showSettings = false }) { Text("ပြီးပါပြီ") } }
        )
    }
}

@Composable
fun ModeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(20.dp),
        color = if (selected) Brown else Soft) {
        Text(label, Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
            color = if (selected) Color.White else Dark, fontSize = 12.sp)
    }
}

@Composable
fun Stat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Dark, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(label, color = Brown, fontSize = 11.sp)
    }
}

@Composable
fun MalaRing(count: Int, progress: Int, onTap: () -> Unit) {
    BoxWithConstraints(
        Modifier.fillMaxWidth().aspectRatio(1f).padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = size.minDimension * 0.365f
            // Soft cord behind the beads.
            drawCircle(
                color = Color(0xFFB89A75),
                radius = radius,
                center = Offset(cx, cy),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.2.dp.toPx())
            )
            for (i in 0 until count) {
                val angle = (Math.PI * 2.0 * i / count) - Math.PI / 2.0
                val x = cx + radius * kotlin.math.cos(angle).toFloat()
                val y = cy + radius * kotlin.math.sin(angle).toFloat()
                val active = i < progress
                val r = if (count > 54) 6.0.dp.toPx() else if (count > 27) 7.5.dp.toPx() else 9.dp.toPx()
                val wood = if (active) Color(0xFFD7A65C) else Color(0xFF89552F)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFE9C994), wood, Color(0xFF4C2D1B)),
                        center = Offset(x - r * 0.28f, y - r * 0.32f),
                        radius = r * 1.65f
                    ),
                    radius = r,
                    center = Offset(x, y)
                )
                drawCircle(
                    color = Color(0x55804A25),
                    radius = r * 0.18f,
                    center = Offset(x + r * 0.25f, y + r * 0.18f)
                )
            }
            // Larger guru bead and a simple tassel.
            val gx = cx
            val gy = cy - radius - 18.dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFF0D6A5), Color(0xFF986034), Color(0xFF4A2B19)),
                    center = Offset(gx - 4.dp.toPx(), gy - 5.dp.toPx()),
                    radius = 20.dp.toPx()
                ),
                radius = 13.dp.toPx(),
                center = Offset(gx, gy)
            )
            drawLine(Color(0xFF8B603C), Offset(gx, gy + 13.dp.toPx()),
                Offset(gx, gy + 35.dp.toPx()), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            for (j in -3..3) {
                drawLine(
                    color = Color(0xFF9A7652),
                    start = Offset(gx, gy + 31.dp.toPx()),
                    end = Offset(gx + j * 3.2f.dp.toPx(), gy + 55.dp.toPx() + kotlin.math.abs(j) * 1.5f.dp.toPx()),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("ပတီးစိတ်ရန်", color = Brown, fontSize = 14.sp)
            Text("$progress", color = Dark, fontSize = 36.sp, fontWeight = FontWeight.Bold)
            Text(" / $count", color = Brown, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onTap,
                colors = ButtonDefaults.buttonColors(containerColor = Brown)
            ) { Text("တစ်လုံးစိတ်မယ်") }
        }
    }
}

@Composable
fun CounterPanel(progress: Int, count: Int, rounds: Int, compact: Boolean = false, onTap: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(if (compact) 10.dp else 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text("လက်ရှိရေတွက်မှု", color = Brown, fontSize = 12.sp)
            Text("$progress", fontSize = if (compact) 28.sp else 54.sp,
                fontWeight = FontWeight.Bold, color = Dark)
            Text("ပတီးစေ့  $count လုံး  •  ပြီးပတ် $rounds ပတ်",
                color = Brown, fontSize = 11.sp)
            Button(onClick = onTap, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Brown)) {
                Text("＋  တစ်လုံးတိုးမယ်")
            }
        }
    }
}
