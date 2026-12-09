package com.tanjir.prayertimesbd

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.*
import kotlinx.coroutines.delay

private val Teal = Color(0xFF004D52)
private val DeepTeal = Color(0xFF00464B)
private val Orange = Color(0xFFFF922E)
private val Panel = Color(0xFF1D2A2D)
private val Muted = Color(0xFFAAB7BA)
private val White = Color(0xFFF7FAFA)

data class District(val name: String, val lat: Double, val lon: Double)
data class Prayer(val name: String, val start: LocalTime, val end: LocalTime, val asrHanafi: LocalTime? = null)
// One stretch of the day for the countdown ring. running=true means a waqt is in
// progress (count down to its end); running=false is the gap after sunrise
// (count down to the next waqt's start).
data class RingSegment(val name: String, val start: LocalDateTime, val end: LocalDateTime, val running: Boolean)

val districts = listOf(
    District("ঢাকা",23.8103,90.4125), District("গাজীপুর",24.0023,90.4264), District("নারায়ণগঞ্জ",23.6238,90.5000),
    District("নরসিংদী",23.9229,90.7177), District("মুন্সীগঞ্জ",23.5422,90.5305), District("মানিকগঞ্জ",23.8644,90.0047),
    District("টাঙ্গাইল",24.2513,89.9167), District("কিশোরগঞ্জ",24.4260,90.9821), District("ফরিদপুর",23.6071,89.8429),
    District("রাজবাড়ী",23.7574,89.6445), District("গোপালগঞ্জ",23.0051,89.8266), District("মাদারীপুর",23.1641,90.1897),
    District("শরীয়তপুর",23.2423,90.4348), District("চট্টগ্রাম",22.3569,91.7832), District("কক্সবাজার",21.4272,92.0058),
    District("কুমিল্লা",23.4607,91.1809), District("ব্রাহ্মণবাড়িয়া",23.9608,91.1115), District("চাঁদপুর",23.2333,90.6667),
    District("ফেনী",23.0159,91.3976), District("লক্ষ্মীপুর",22.9447,90.8282), District("নোয়াখালী",22.8696,91.0995),
    District("রাঙ্গামাটি",22.7324,92.2985), District("খাগড়াছড়ি",23.1193,91.9847), District("বান্দরবান",22.1953,92.2184),
    District("সিলেট",24.8949,91.8687), District("মৌলভীবাজার",24.4829,91.7774), District("হবিগঞ্জ",24.3745,91.4155), District("সুনামগঞ্জ",25.0658,91.3950),
    District("রাজশাহী",24.3745,88.6042), District("নাটোর",24.4206,89.0000), District("নওগাঁ",24.7936,88.9318),
    District("চাঁপাইনবাবগঞ্জ",24.5965,88.2775), District("পাবনা",24.0064,89.2372), District("সিরাজগঞ্জ",24.4534,89.7007),
    District("বগুড়া",24.8465,89.3770), District("জয়পুরহাট",25.0968,89.0227), District("রংপুর",25.7439,89.2752),
    District("দিনাজপুর",25.6279,88.6332), District("ঠাকুরগাঁও",26.0337,88.4617), District("পঞ্চগড়",26.3411,88.5542),
    District("নীলফামারী",25.9310,88.8560), District("লালমনিরহাট",25.9923,89.2847), District("কুড়িগ্রাম",25.8054,89.6362),
    District("গাইবান্ধা",25.3288,89.5281), District("ঢাকুরিয়া",25.8000,89.0000), District("খুলনা",22.8456,89.5403),
    District("বাগেরহাট",22.6516,89.7859), District("সাতক্ষীরা",22.7185,89.0705), District("যশোর",23.1664,89.2081),
    District("নড়াইল",23.1725,89.5127), District("মাগুরা",23.4873,89.4199), District("ঝিনাইদহ",23.5448,89.1539),
    District("কুষ্টিয়া",23.9013,89.1205), District("চুয়াডাঙ্গা",23.6402,88.8418), District("মেহেরপুর",23.7622,88.6318),
    District("বরিশাল",22.7010,90.3535), District("ভোলা",22.6859,90.6482), District("পটুয়াখালী",22.3596,90.3299),
    District("বরগুনা",22.1590,90.1250), District("ঝালকাঠি",22.6406,90.1987), District("পিরোজপুর",22.5841,89.9720),
    District("ময়মনসিংহ",24.7471,90.4203), District("জামালপুর",24.9375,89.9378), District("শেরপুর",25.0205,90.0153), District("নেত্রকোনা",24.8700,90.7278)
)

private fun normalize(x: Double): Double = ((x % 360.0) + 360.0) % 360.0
private fun sunPosition(day: Int): Pair<Double, Double> {
    val g = 2 * Math.PI / 365.0 * (day - 1)
    val decl = 0.006918 - 0.399912*cos(g) + 0.070257*sin(g) - 0.006758*cos(2*g) + 0.000907*sin(2*g) - 0.002697*cos(3*g) + 0.00148*sin(3*g)
    val eq = 229.18 * (0.000075 + 0.001868*cos(g) - 0.032077*sin(g) - 0.014615*cos(2*g) - 0.040849*sin(2*g))
    return decl to eq
}
private fun hourAngle(lat: Double, decl: Double, altitude: Double): Double {
    val c = (sin(Math.toRadians(altitude)) - sin(Math.toRadians(lat))*sin(decl)) / (cos(Math.toRadians(lat))*cos(decl))
    return Math.toDegrees(acos(c.coerceIn(-1.0, 1.0)))
}
private fun timeFromMinutes(m: Double): LocalTime {
    val rounded = (m.roundToInt() % 1440 + 1440) % 1440
    return LocalTime.of(rounded / 60, rounded % 60)
}
fun calculate(d: District, date: LocalDate): List<Prayer> {
    val (decl, eq) = sunPosition(date.dayOfYear)
    val tz = 6.0
    val noon = 720.0 - 4.0*d.lon + 60.0*tz - eq
    val sunrise = noon - 4.0*hourAngle(d.lat, decl, -0.833)
    val sunset = noon + 4.0*hourAngle(d.lat, decl, -0.833)
    val fajr = noon - 4.0*hourAngle(d.lat, decl, -18.0)
    val isha = noon + 4.0*hourAngle(d.lat, decl, -17.0)
    val latDecl = abs(Math.toRadians(d.lat) - decl)
    val asrSalafiAngle = Math.toDegrees(atan(1.0 / (1.0 + tan(latDecl))))
    val asrHanafiAngle = Math.toDegrees(atan(1.0 / (2.0 + tan(latDecl))))
    val asr = noon + 4.0*hourAngle(d.lat, decl, asrSalafiAngle)
    val asrHanafi = noon + 4.0*hourAngle(d.lat, decl, asrHanafiAngle)
    val dhuhr = noon + 3.0
    return listOf(
        Prayer("ফজর", timeFromMinutes(fajr), timeFromMinutes(sunrise)),
        Prayer("যুহর", timeFromMinutes(dhuhr), timeFromMinutes(asr)),
        Prayer("আসর", timeFromMinutes(asr), timeFromMinutes(sunset), timeFromMinutes(asrHanafi)),
        Prayer("মাগরিব", timeFromMinutes(sunset), timeFromMinutes(isha)),
        Prayer("ইশা", timeFromMinutes(isha), timeFromMinutes(fajr + 1440.0))
    )
}
private fun bnDigits(s: String): String = s.map { if (it in '0'..'9') ('০'.code + it.code - '0'.code).toChar() else it }.joinToString("")
private fun fmt(t: LocalTime): String = bnDigits(t.format(DateTimeFormatter.ofPattern("HH:mm", Locale.US)))

private fun bnWeekdayShort(d: LocalDate): String = when (d.dayOfWeek) {
    java.time.DayOfWeek.SATURDAY -> "শনি"
    java.time.DayOfWeek.SUNDAY -> "রবি"
    java.time.DayOfWeek.MONDAY -> "সোম"
    java.time.DayOfWeek.TUESDAY -> "মঙ্গল"
    java.time.DayOfWeek.WEDNESDAY -> "বুধ"
    java.time.DayOfWeek.THURSDAY -> "বৃহঃ"
    java.time.DayOfWeek.FRIDAY -> "শুক্র"
}
private val hijriMonths = listOf("মুহাররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি", "জমাদাল উলা", "জমাদাল আখিরা", "রজব", "শাবান", "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ")
private val bnMonths = listOf("জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন", "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর")
private fun hijriText(d: LocalDate): String {
    val h = HijrahDate.from(d)
    val day = h.get(ChronoField.DAY_OF_MONTH)
    val month = hijriMonths[h.get(ChronoField.MONTH_OF_YEAR) - 1]
    return "${bnWeekdayShort(d)}, ${bnDigits(day.toString())} $month"
}
private fun gregorianText(d: LocalDate): String =
    "${bnDigits(d.dayOfMonth.toString())} ${bnMonths[d.monthValue - 1]}, ${bnDigits(d.year.toString())}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Full screen: hide the status bar; a swipe from the top brings it back briefly.
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.statusBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        setContent { PrayerApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("prayer_prefs", Context.MODE_PRIVATE) }
    var selected by remember {
        mutableStateOf(
            districts.firstOrNull { it.name == prefs.getString("district", null) }
                ?: districts.first { it.name == "মানিকগঞ্জ" }
        )
    }
    var picker by remember { mutableStateOf(false) }
    var alarms by remember { mutableStateOf(prefs.getStringSet("alarms", emptySet()) ?: emptySet()) }
    var alarmsOpen by remember { mutableStateOf(false) }
    var calendarOpen by remember { mutableStateOf(false) }
    var viewMonth by remember { mutableStateOf(java.time.YearMonth.now()) }
    var followToday by remember { mutableStateOf(true) }
    val zone = remember { ZoneId.of("Asia/Dhaka") }
    var now by remember { mutableStateOf(LocalDateTime.now(zone)) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now(zone)
            delay(1000)
        }
    }
    var date by remember { mutableStateOf(LocalDate.now(zone)) }
    LaunchedEffect(now) { if (followToday) date = now.toLocalDate() }
    val prayers = remember(selected, date) { calculate(selected, date) }

    // The ring always follows TODAY, even when the list below shows another date.
    val today = now.toLocalDate()
    val todayPrayers = remember(selected, today) { calculate(selected, today) }
    val prevIsha = remember(selected, today) { calculate(selected, today.minusDays(1)).last() }
    val t = todayPrayers
    val segments = listOf(
        RingSegment(prevIsha.name, today.minusDays(1).atTime(prevIsha.start), today.atTime(t[0].start), true),
        RingSegment(t[0].name, today.atTime(t[0].start), today.atTime(t[0].end), true),
        // Gap between sunrise and Dhuhr: no waqt is running, count down to Dhuhr.
        RingSegment(t[1].name, today.atTime(t[0].end), today.atTime(t[1].start), false),
        RingSegment(t[1].name, today.atTime(t[1].start), today.atTime(t[1].end), true),
        RingSegment(t[2].name, today.atTime(t[2].start), today.atTime(t[2].end), true),
        RingSegment(t[3].name, today.atTime(t[3].start), today.atTime(t[3].end), true),
        RingSegment(t[4].name, today.atTime(t[4].start), today.plusDays(1).atTime(t[0].start), true)
    )
    val seg = segments.firstOrNull { !now.isBefore(it.start) && now.isBefore(it.end) } ?: segments.last()
    val totalSecs = Duration.between(seg.start, seg.end).seconds.coerceAtLeast(1)
    val leftSecs = Duration.between(now, seg.end).seconds.coerceIn(0, totalSecs)
    val remaining = "%02d:%02d:%02d".format(leftSecs / 3600, (leftSecs % 3600) / 60, leftSecs % 60)
    val progress = (1f - leftSecs.toFloat() / totalSecs.toFloat()).coerceIn(0.05f, 1f)
    val activeName = if (seg.running && date == today) seg.name else null

    // Remember the district and alarm choices, and keep the real alarms in step.
    LaunchedEffect(selected, alarms) {
        prefs.edit().putString("district", selected.name).putStringSet("alarms", alarms).apply()
        PrayerAlarmScheduler.rescheduleAll(context)
    }

    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    fun toggleAlarm(p: Prayer) {
        val turningOn = p.name !in alarms
        if (turningOn) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                notifPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val am = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
                if (!am.canScheduleExactAlarms()) {
                    context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                }
            }
        }
        alarms = if (turningOn) alarms + p.name else alarms - p.name
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Orange, background = Teal, surface = Panel, onPrimary = White, onBackground = White, onSurface = White)) {
        Column(Modifier.fillMaxSize().background(Teal).statusBarsPadding()) {
            Column(Modifier.weight(0.49f).fillMaxWidth().padding(horizontal = 18.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarMonth, null, tint = White, modifier = Modifier.size(34.dp).clickable { viewMonth = java.time.YearMonth.from(date); calendarOpen = true })
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(hijriText(date), fontSize = 22.sp, color = White)
                        Text(gregorianText(date), fontSize = 21.sp, color = White)
                    }
                    IconButton(onClick = {
                        val shareText = buildString {
                            appendLine("নামাজের সময় — ${selected.name}")
                            appendLine("${hijriText(date)} | ${gregorianText(date)}")
                            prayers.forEach { appendLine("${it.name}: ${fmt(it.start)}") }
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, null))
                    }) { Icon(Icons.Default.Share, null, tint = White, modifier = Modifier.size(30.dp)) }
                    IconButton(onClick = { alarmsOpen = true }) { Icon(Icons.Default.Notifications, null, tint = White, modifier = Modifier.size(30.dp)) }
                }
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(progress = { progress }, modifier = Modifier.size(250.dp), strokeWidth = 17.dp, color = Orange, trackColor = Color(0xFF315D58))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(seg.name, fontSize = 32.sp, color = White, fontWeight = FontWeight.Medium)
                        Text(if (seg.running) "শেষ হতে বাকি" else "শুরু হতে বাকি", fontSize = 20.sp, color = White)
                        Text(bnDigits(remaining), fontSize = 34.sp, color = White, fontWeight = FontWeight.SemiBold)
                    }
                }
                Row(Modifier.fillMaxWidth().padding(bottom = 18.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        Row(Modifier.clip(RoundedCornerShape(28.dp)).background(Color(0xFF17666A)).clickable { picker = true }.padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, null, tint = White)
                            Text(selected.name, color = White, fontSize = 18.sp, modifier = Modifier.padding(start = 6.dp))
                            Text("⌄", color = White, fontSize = 18.sp, modifier = Modifier.padding(start = 8.dp))
                        }
                        DropdownMenu(expanded = picker, onDismissRequest = { picker = false }, modifier = Modifier.heightIn(max = 440.dp).background(Panel)) {
                            districts.sortedBy { it.name }.forEach { d ->
                                DropdownMenuItem(text = { Text(d.name, color = White) }, onClick = { selected = d; picker = false })
                            }
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.clip(RoundedCornerShape(24.dp)).background(Color(0xFF17666A)).padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text("☀ সূর্যোদয়: ${fmt(prayers[0].end)}", fontSize = 15.sp, color = White)
                        Text("☼ সূর্যাস্ত: ${fmt(prayers[3].start)}", fontSize = 15.sp, color = White)
                    }
                }
            }
            Column(Modifier.weight(0.51f).fillMaxWidth().clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)).background(Panel)) {
                LazyColumn(Modifier.weight(1f)) {
                    items(prayers) { p ->
                        val active = p.name == activeName
                        Row(
                            Modifier.fillMaxWidth().background(if (active) Color(0xFF24433F) else Color.Transparent).clickable { toggleAlarm(p) }.padding(horizontal = 28.dp, vertical = 17.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(if (p.name == "ইশা") Icons.Default.NightsStay else Icons.Default.WbSunny, null, tint = if (active) White else Muted, modifier = Modifier.size(38.dp))
                            Text(p.name, modifier = Modifier.weight(1f).padding(start = 22.dp), fontSize = 25.sp, color = if (active) White else Muted)
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${fmt(p.start)} – ${fmt(p.end)}", fontSize = 20.sp, color = if (active) White else Muted)
                                if (p.asrHanafi != null) Text("হানাফী শুরু: ${fmt(p.asrHanafi)}", fontSize = 13.sp, color = Orange)
                                if (p.name in alarms) Text("অ্যালার্ম চালু", fontSize = 12.sp, color = Orange)
                            }
                            Spacer(Modifier.width(18.dp))
                            Box(Modifier.size(30.dp).clip(CircleShape).background(if (p.name in alarms) Orange else Color.Transparent).then(Modifier.padding(1.dp)).clip(CircleShape).background(if (p.name in alarms) Orange else Panel), contentAlignment = Alignment.Center) {
                                Text(if (p.name in alarms) "✓" else "○", color = if (p.name in alarms) White else Muted, fontSize = 22.sp)
                            }
                        }
                        HorizontalDivider(color = Color(0xFF263538), thickness = 1.dp)
                    }
                }
                Row(Modifier.fillMaxWidth().navigationBarsPadding().height(72.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                    TextButton(onClick = { alarmsOpen = true }) { Icon(Icons.Default.Notifications, null, tint = White); Spacer(Modifier.width(8.dp)); Text("অ্যালার্ম", color = White, fontSize = 18.sp) }
                    VerticalDivider(Modifier.height(36.dp), color = Muted)
                    TextButton(onClick = { viewMonth = java.time.YearMonth.from(date); calendarOpen = true }) { Icon(Icons.Default.CalendarMonth, null, tint = White); Spacer(Modifier.width(8.dp)); Text("ক্যালেন্ডার", color = White, fontSize = 18.sp) }
                }
            }
        }

        if (alarmsOpen) {
            AlertDialog(
                onDismissRequest = { alarmsOpen = false },
                containerColor = Panel,
                title = { Text("অ্যালার্ম", color = White) },
                text = {
                    Column {
                        Text("ওয়াক্ত শুরু হওয়ার সময় অ্যালার্ম বাজবে।", color = Muted, fontSize = 14.sp)
                        Spacer(Modifier.height(10.dp))
                        todayPrayers.forEach { p ->
                            Row(
                                Modifier.fillMaxWidth().clickable { toggleAlarm(p) }.padding(vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(p.name, Modifier.weight(1f), color = White, fontSize = 19.sp)
                                Text(fmt(p.start), color = Muted, fontSize = 17.sp)
                                Spacer(Modifier.width(14.dp))
                                Box(Modifier.size(30.dp).clip(CircleShape).background(if (p.name in alarms) Orange else Color.Transparent), contentAlignment = Alignment.Center) {
                                    Text(if (p.name in alarms) "✓" else "○", color = if (p.name in alarms) White else Muted, fontSize = 22.sp)
                                }
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { alarmsOpen = false }) { Text("বন্ধ করুন", color = Orange) } }
            )
        }

        if (calendarOpen) {
            Dialog(onDismissRequest = { calendarOpen = false }) {
                Surface(shape = RoundedCornerShape(24.dp), color = Panel) {
                    Column(Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${bnMonths[viewMonth.monthValue - 1]} ${bnDigits(viewMonth.year.toString())}", color = White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            IconButton(onClick = { viewMonth = viewMonth.minusMonths(1) }) { Text("‹", color = White, fontSize = 28.sp) }
                            IconButton(onClick = { viewMonth = viewMonth.plusMonths(1) }) { Text("›", color = White, fontSize = 28.sp) }
                        }
                        Row(Modifier.fillMaxWidth()) {
                            listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহ", "শুক্র", "শনি").forEach { d ->
                                Text(d, Modifier.weight(1f), color = Muted, fontSize = 13.sp, textAlign = TextAlign.Center)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        val firstDow = viewMonth.atDay(1).dayOfWeek.value % 7
                        val daysInMonth = viewMonth.lengthOfMonth()
                        val todayDate = LocalDate.now(zone)
                        for (week in 0 until 6) {
                            Row(Modifier.fillMaxWidth()) {
                                for (dow in 0 until 7) {
                                    val dayNum = week * 7 + dow - firstDow + 1
                                    Box(Modifier.weight(1f).aspectRatio(1f), contentAlignment = Alignment.Center) {
                                        if (dayNum in 1..daysInMonth) {
                                            val cellDate = viewMonth.atDay(dayNum)
                                            val isToday = cellDate == todayDate
                                            val isSel = cellDate == date
                                            Box(
                                                Modifier.size(42.dp).clip(CircleShape)
                                                    .background(if (isSel) Orange else Color.Transparent)
                                                    .clickable { date = cellDate; followToday = cellDate == todayDate; calendarOpen = false },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(
                                                        bnDigits(dayNum.toString()),
                                                        color = if (isSel) White else if (isToday) Orange else White,
                                                        fontSize = 15.sp,
                                                        fontWeight = if (isToday || isSel) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                    Text(
                                                        bnDigits(HijrahDate.from(cellDate).get(ChronoField.DAY_OF_MONTH).toString()),
                                                        color = if (isSel) White else Muted,
                                                        fontSize = 9.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            TextButton(onClick = { date = todayDate; followToday = true; calendarOpen = false }) { Text("আজ", color = Orange, fontSize = 16.sp) }
                            TextButton(onClick = { calendarOpen = false }) { Text("বন্ধ করুন", color = Muted, fontSize = 16.sp) }
                        }
                    }
                }
            }
        }
    }
}
