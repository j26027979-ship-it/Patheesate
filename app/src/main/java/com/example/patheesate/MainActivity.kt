
package com.example.patheesate

import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

private val Brown = Color(0xFF79502F)
private val DarkBrown = Color(0xFF422918)
private val Gold = Color(0xFFD5A64A)
private val Cream = Color(0xFFFFF4DF)
private val White = Color(0xFFFFFFFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PatheeApp()
        }
    }
}

@Composable
fun PatheeApp() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("pathee_data", Context.MODE_PRIVATE)
    }

    var total by remember {
        mutableIntStateOf(prefs.getInt("total", 0))
    }
    var target by remember {
        mutableIntStateOf(prefs.getInt("target", 108))
    }
    var goal by remember {
        mutableIntStateOf(prefs.getInt("goal", 108))
    }
    var dailyJson by remember {
        mutableStateOf(prefs.getString("daily", "{}") ?: "{}")
    }
    var customText by remember {
        mutableStateOf(prefs.getString("custom", "ဗုဒ္ဓံ သရဏံ ဂစ္ဆာမိ") ?: "")
    }
    var sound by remember {
        mutableStateOf(prefs.getBoolean("sound", false))
    }
    var vibration by remember {
        mutableStateOf(prefs.getBoolean("vibration", true))
    }
    var dark by remember {
        mutableStateOf(prefs.getBoolean("dark", false))
    }

    val today = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    val todayCount = remember(dailyJson) {
        try {
            JSONObject(dailyJson).optInt(today, 0)
        } catch (e: Exception) {
            0
        }
    }

    var timerMinutes by remember { mutableIntStateOf(10) }
    var remaining by remember { mutableIntStateOf(600) }
    var timerRunning by remember { mutableStateOf(false) }

    val current = total % target
    val rounds = total / target
    val progress = (todayCount.toFloat() / goal)
        .coerceIn(0f, 1f)

    fun saveData() {
        prefs.edit()
            .putInt("total", total)
            .putInt("target", target)
            .putInt("goal", goal)
            .putString("daily", dailyJson)
            .putString("custom", customText)
            .putBoolean("sound", sound)
            .putBoolean("vibration", vibration)
            .putBoolean("dark", dark)
            .apply()
    }

    fun addBead() {
        total++

        val data = try {
            JSONObject(dailyJson)
        } catch (e: Exception) {
            JSONObject()
        }

        data.put(today, data.optInt(today, 0) + 1)
        dailyJson = data.toString()

        saveData()

        if (sound) {
            try {
                ToneGenerator(
                    AudioManager.STREAM_NOTIFICATION, 60
                ).apply {
                    startTone(ToneGenerator.TONE_PROP_BEEP, 80)
                    release()
                }
            } catch (_: Exception) {}
        }

        if (vibration) {
            try {
                val vibrator = context.getSystemService(
                    Vibrator::class.java
                )
                if (vibrator != null && vibrator.hasVibrator()) {
                    if (Build.VERSION.SDK_INT >= 26) {
                        vibrator.vibrate(
                            VibrationEffect.createOneShot(
                                35,
                                VibrationEffect.DEFAULT_AMPLITUDE
                            )
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(35)
                    }
                }
            } catch (_: Exception) {}
        }
    }

    val backupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                val backup = JSONObject().apply {
                    put("total", total)
                    put("target", target)
                    put("goal", goal)
                    put("daily", dailyJson)
                    put("custom", customText)
                    put("sound", sound)
                    put("vibration", vibration)
                    put("dark", dark)
                }

                context.contentResolver.openOutputStream(uri)?.use {
                    it.write(backup.toString(2).toByteArray())
                }
            } catch (_: Exception) {}
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val content = context.contentResolver
                    .openInputStream(uri)?.bufferedReader()
                    ?.use { it.readText() } ?: ""

                val backup = JSONObject(content)

                total = backup.optInt("total", 0)
                target = backup.optInt("target", 108)
                    .coerceIn(1, 108)
                goal = backup.optInt("goal", 108)
                    .coerceAtLeast(1)
                dailyJson = backup.optString("daily", "{}")
                customText = backup.optString("custom", "")
                sound = backup.optBoolean("sound", false)
                vibration = backup.optBoolean("vibration", true)
                dark = backup.optBoolean("dark", false)

                saveData()
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(timerRunning, remaining) {
        if (timerRunning) {
            if (remaining > 0) {
                delay(1000)
                remaining--
            } else {
                timerRunning = false
            }
        }
    }

    val bg = if (dark) DarkBrown else Cream
    val textColor = if (dark) Cream else DarkBrown
    val cardColor = if (dark) Color(0xFF593C29) else White

    MaterialTheme(
        colorScheme = if (dark) darkColorScheme(
            primary = Gold,
            background = DarkBrown,
            surface = cardColor
        ) else lightColorScheme(
            primary = Brown,
            background = Cream,
            surface = White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(12.dp))

            Text(
                "🙏 ပတီးစိတ်",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Gold
            )

            Text(
                "ရိုးရာ ဗုဒ္ဓဘာသာ ပုတီးစိတ် App",
                color = textColor
            )

            Spacer(Modifier.height(22.dp))

            // Bead selection
            SectionTitle("ပုတီးအရေအတွက်", textColor)

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(27, 54, 108).forEach { n ->
                    Button(
                        onClick = {
                            target = n
                            saveData()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                if (target == n) Brown else Gold,
                            contentColor = White
                        )
                    ) {
                        Text("$n စေ့")
                    }
                }
            }

            Spacer(Modifier.height(15.dp))

            // Bead circle
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { addBead() }
                        .padding(10.dp)
                ) {
                    val center = Offset(
                        size.width / 2,
                        size.height / 2
                    )
                    val radius = size.minDimension * 0.39f
                    val beadRadius =
                        (size.minDimension * 0.018f)
                            .coerceIn(4f, 9f)

                    repeat(target) { index ->
                        val angle = -Math.PI / 2 +
                            (2 * Math.PI * index / target)

                        val x = center.x +
                            radius * cos(angle).toFloat()
                        val y = center.y +
                            radius * sin(angle).toFloat()

                        drawCircle(
                            color = DarkBrown.copy(alpha = 0.2f),
                            radius = beadRadius + 2f,
                            center = Offset(x + 1f, y + 2f)
                        )

                        drawCircle(
                            color = if (index < current) Gold else Brown,
                            radius = beadRadius,
                            center = Offset(x, y)
                        )

                        drawCircle(
                            color = Color.White.copy(alpha = 0.35f),
                            radius = beadRadius * 0.25f,
                            center = Offset(
                                x - beadRadius * 0.25f,
                                y - beadRadius * 0.25f
                            )
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "$current",
                        fontSize = 48.sp,
                        color = textColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text("/ $target", color = textColor)
                    Text("ပုတီးစေ့", color = textColor)
                }
            }

            Text(
                "စုစုပေါင်း : $total စေ့",
                color = textColor,
                fontSize = 18.sp
            )
            Text(
                "ပြီးစီးသောအပတ် : $rounds",
                color = Gold,
                fontSize = 18.sp
            )

            Button(
                onClick = { addBead() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Brown
                ),
                shape = RoundedCornerShape(15.dp)
            ) {
                Text("ပုတီးတစ်စေ့ စိတ်မယ်", fontSize = 20.sp)
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    total = 0
                    saveData()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("စုစုပေါင်း ရေတွက်မှု ပြန်စမယ်")
            }

            Spacer(Modifier.height(24.dp))

            // Daily goal
            SectionTitle("📅 နေ့စဉ်ပန်းတိုင်", textColor)

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = cardColor
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "ယနေ့ $todayCount / $goal စေ့",
                        color = textColor,
                        fontSize = 18.sp
                    )

                    Spacer(Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = Gold
                    )

                    Spacer(Modifier.height(12.dp))

                    Text("နေ့စဉ်ပန်းတိုင် ရွေးပါ", color = textColor)

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(27, 54, 108, 216, 500).forEach { n ->
                            TextButton(
                                onClick = {
                                    goal = n
                                    saveData()
                                }
                            ) {
                                Text(
                                    "$n",
                                    color = if (goal == n) Gold else Brown
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Timer
            SectionTitle("⏱ ပတီးစိတ် Timer", textColor)

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = cardColor
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val minutes = remaining / 60
                    val seconds = remaining % 60

                    Text(
                        String.format(
                            Locale.US,
                            "%02d:%02d",
                            minutes,
                            seconds
                        ),
                        fontSize = 42.sp,
                        color = Gold,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5, 10, 15, 30).forEach { m ->
                            OutlinedButton(
                                onClick = {
                                    timerMinutes = m
                                    remaining = m * 60
                                    timerRunning = false
                                }
                            ) {
                                Text("${m}မိနစ်")
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (remaining == 0) {
                                    remaining = timerMinutes * 60
                                }
                                timerRunning = !timerRunning
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Brown
                            )
                        ) {
                            Text(
                                if (timerRunning) "ခဏရပ်မယ်"
                                else "စတင်မယ်"
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                timerRunning = false
                                remaining = timerMinutes * 60
                            }
                        ) {
                            Text("ပြန်စမယ်")
                        }
                    }

                    if (remaining == 0) {
                        Text(
                            "🙏 သတ်မှတ်ချိန် ပြည့်ပါပြီ",
                            color = Gold
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Custom prayer text
            SectionTitle("📖 ပတီးစိတ်စာသား", textColor)

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = cardColor
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = customText,
                        onValueChange = {
                            customText = it
                            saveData()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("ကိုယ်ပိုင်စာသား") },
                        minLines = 3
                    )

                    Text(
                        "မိမိနှစ်သက်ရာ ဘုရားဂုဏ်တော်၊ မေတ္တာပို့စာသားများ ထည့်နိုင်သည်။",
                        color = textColor,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Settings
            SectionTitle("⚙️ ဆက်တင်များ", textColor)

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = cardColor
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    SettingSwitch(
                        "အသံဖွင့်မယ်",
                        sound,
                        { sound = it; saveData() }
                    )

                    Divider()

                    SettingSwitch(
                        "Vibration ဖွင့်မယ်",
                        vibration,
                        { vibration = it; saveData() }
                    )

                    Divider()

                    SettingSwitch(
                        "Dark Mode",
                        dark,
                        { dark = it; saveData() }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Backup and restore
            SectionTitle("💾 Backup / Restore", textColor)

            Button(
                onClick = {
                    backupLauncher.launch("pathee_backup.json")
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Brown
                )
            ) {
                Text("Backup သိမ်းမယ်")
            }

            OutlinedButton(
                onClick = {
                    restoreLauncher.launch(arrayOf("application/json"))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Backup ပြန်ယူမယ်")
            }

            Spacer(Modifier.height(25.dp))

            Text(
                "တရားပွားများခြင်းဖြင့် စိတ်ချမ်းသာပါစေ 🙏",
                color = Gold,
                fontSize = 17.sp
            )

            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
fun SectionTitle(title: String, color: Color) {
    Text(
        title,
        fontSize = 19.sp,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    )
}

@Composable
fun SettingSwitch(
    title: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            modifier = Modifier.weight(1f),
            fontSize = 16.sp
        )
        Switch(
            checked = checked,
            onCheckedChange = onChange
        )
    }
}
