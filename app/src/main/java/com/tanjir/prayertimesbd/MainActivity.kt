package com.tanjir.prayertimesbd

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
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
import java.util.Locale
import kotlin.math.*
import kotlinx.coroutines.delay

// Mockup palette: deep emerald, gold and amber on dark teal-green.
// WAQT palette: Deep Teal #064A47, Dark Teal #032E32, Emerald #087A70,
// Turquoise #18C9A5, Gold #F4B83F, Warm Ivory #F7E8B3.
// Background stops from backgrounds/waqt-gradient.svg.
private val BgBrush = Brush.verticalGradient(0f to Color(0xFF075F59), 0.55f to Color(0xFF064A47), 1f to Color(0xFF032E32))
private val Card = Color(0xFF064A47)
private val Pill = Color(0xFF064A47)
private val Panel = Color(0xFF064A47)
private val Orange = Color(0xFFF4B83F)
private val Gold = Color(0xFFF4B83F)
private val Muted = Color(0xFFB9C8C4)
private val White = Color(0xFFF7FAFA)
private val Track = Color(0xFF45645A).copy(alpha = 0.45f)
private val ActiveBrush = Brush.horizontalGradient(listOf(Color(0xFF087A70), Color(0xFF064A47)))

// Noto Sans Bengali, bundled in res/font (uploaded by the owner via GitHub web).
private val BengaliFont = FontFamily(
    Font(R.font.noto_sans_bengali_regular, FontWeight.Normal),
    Font(R.font.noto_sans_bengali_medium, FontWeight.Medium),
    Font(R.font.noto_sans_bengali_semibold, FontWeight.SemiBold),
    Font(R.font.noto_sans_bengali_bold, FontWeight.Bold)
)

private fun appTypography(): Typography {
    val base = Typography()
    fun TextStyle.b() = copy(fontFamily = BengaliFont)
    return Typography(
        displayLarge = base.displayLarge.b(), displayMedium = base.displayMedium.b(), displaySmall = base.displaySmall.b(),
        headlineLarge = base.headlineLarge.b(), headlineMedium = base.headlineMedium.b(), headlineSmall = base.headlineSmall.b(),
        titleLarge = base.titleLarge.b(), titleMedium = base.titleMedium.b(), titleSmall = base.titleSmall.b(),
        bodyLarge = base.bodyLarge.b(), bodyMedium = base.bodyMedium.b(), bodySmall = base.bodySmall.b(),
        labelLarge = base.labelLarge.b(), labelMedium = base.labelMedium.b(), labelSmall = base.labelSmall.b()
    )
}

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
        Prayer("যুহর", timeFromMinutes(dhuhr), timeFromMinutes(asrHanafi)),
        Prayer("আসর", timeFromMinutes(asrHanafi), timeFromMinutes(sunset)),
        Prayer("মাগরিব", timeFromMinutes(sunset), timeFromMinutes(isha)),
        Prayer("ইশা", timeFromMinutes(isha), timeFromMinutes(fajr + 1440.0))
    )
}
private fun bnDigits(s: String): String = s.map { if (it in '0'..'9') ('০'.code + it.code - '0'.code).toChar() else it }.joinToString("")
// 12-hour clock with AM/PM, Bengali digits.
private fun fmt(t: LocalTime): String {
    val suffix = if (t.hour < 12) "AM" else "PM"
    val h12 = if (t.hour % 12 == 0) 12 else t.hour % 12
    return bnDigits("$h12:${"%02d".format(t.minute)}") + " " + suffix
}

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

private fun phaseIcon(name: String): Int = when (name) {
    "যুহর" -> R.drawable.waqt_dhuhr
    "আসর" -> R.drawable.waqt_asr
    "মাগরিব" -> R.drawable.waqt_maghrib
    "ইশা" -> R.drawable.waqt_isha
    else -> R.drawable.waqt_fajr
}

@Composable
private fun BellToggle(on: Boolean, size: androidx.compose.ui.unit.Dp = 36.dp, onClick: () -> Unit) {
    Box(
        Modifier.size(size).clip(CircleShape)
            .background(if (on) Orange else Color.Transparent)
            .then(if (on) Modifier else Modifier.border(1.2.dp, White.copy(alpha = 0.35f), CircleShape))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(R.drawable.waqt_bell), null, tint = if (on) White else Muted, modifier = Modifier.size(size * 0.52f))
    }
}

@Composable
private fun CountdownRing(progress: Float, segName: String, running: Boolean, remaining: String) {
    Box(Modifier.size(236.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 17.dp.toPx()
            val inset = stroke / 2 + 7.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)
            drawArc(color = Track, startAngle = -90f, sweepAngle = 360f, useCenter = false,
                topLeft = topLeft, size = arcSize, style = Stroke(width = stroke))
            drawArc(color = Orange.copy(alpha = 0.18f), startAngle = -90f, sweepAngle = 360f * progress, useCenter = false,
                topLeft = topLeft, size = arcSize, style = Stroke(width = stroke + 12.dp.toPx(), cap = StrokeCap.Round))
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(Color(0xFFF4A02E), Color(0xFFFFC34A), Color(0xFFE88A26), Color(0xFFF4A02E)),
                    center = Offset(size.width / 2, size.height / 2)
                ),
                startAngle = -90f, sweepAngle = 360f * progress, useCenter = false,
                topLeft = topLeft, size = arcSize, style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(Modifier.padding(bottom = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(segName, fontSize = 34.sp, color = Color(0xFFF7E8B3), fontWeight = FontWeight.Bold)
            Text(if (running) "শেষ হতে বাকি" else "শুরু হতে বাকি", fontSize = 15.sp, color = White.copy(alpha = 0.75f))
            Text(bnDigits(remaining), fontSize = 37.sp, color = White, fontWeight = FontWeight.Bold)
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Match the reference: immersive top edge, with Android gesture navigation visible.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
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

    MaterialTheme(
        colorScheme = darkColorScheme(primary = Orange, background = Color(0xFF032E32), surface = Panel, onPrimary = White, onBackground = White, onSurface = White),
        typography = appTypography()
    ) {
        Box(Modifier.fillMaxSize().background(BgBrush)) {
            Image(
                painterResource(R.drawable.waqt_pattern), null,
                Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alpha = 0.055f
            )
            Column(
                Modifier.fillMaxSize()
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF0B897B).copy(alpha = 0.38f), Color.Transparent),
                                center = Offset(size.width / 2f, size.height * 0.29f),
                                radius = size.width * 0.72f
                            ),
                            radius = size.width * 0.72f,
                            center = Offset(size.width / 2f, size.height * 0.29f)
                        )
                        drawCircle(
                            color = Gold.copy(alpha = 0.24f), radius = size.width * 0.55f,
                            center = Offset(0f, size.height * 1.02f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        drawCircle(
                            color = Gold.copy(alpha = 0.24f), radius = size.width * 0.55f,
                            center = Offset(size.width, size.height * 1.02f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                    .padding(top = 12.dp, bottom = 5.dp)
            ) {
                // Header, countdown and location form one controlled-height hero section.
                Box(Modifier.fillMaxWidth().weight(1.12f)) {
                    Image(
                        painterResource(R.drawable.waqt_mosque_silhouette), null,
                        Modifier.fillMaxWidth().height(142.dp).align(Alignment.BottomCenter),
                        contentScale = ContentScale.FillWidth, alpha = 0.72f
                    )
                    Image(
                        painterResource(R.drawable.waqt_lantern), null,
                        Modifier.align(Alignment.TopStart).padding(start = 9.dp, top = 72.dp)
                            .height(86.dp).aspectRatio(180f / 320f),
                        alpha = 0.92f
                    )
                    Image(
                        painterResource(R.drawable.waqt_lantern), null,
                        Modifier.align(Alignment.TopEnd).padding(end = 9.dp, top = 72.dp)
                            .height(86.dp).aspectRatio(180f / 320f),
                        alpha = 0.92f
                    )
                    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                        Row(
                            Modifier.fillMaxWidth().height(58.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.size(42.dp).clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        viewMonth = java.time.YearMonth.from(date)
                                        calendarOpen = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(painterResource(R.drawable.waqt_calendar), null,
                                    tint = White, modifier = Modifier.size(28.dp))
                            }
                            Column(Modifier.weight(1f).padding(start = 9.dp)) {
                                Text(hijriText(date), fontSize = 19.sp, color = White,
                                    fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                                Text(gregorianText(date), fontSize = 16.sp,
                                    color = White.copy(alpha = 0.88f), maxLines = 1, softWrap = false)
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
                            }) {
                                Icon(painterResource(R.drawable.waqt_share), null,
                                    tint = White, modifier = Modifier.size(27.dp))
                            }
                            IconButton(onClick = { alarmsOpen = true }) {
                                Icon(painterResource(R.drawable.waqt_bell), null,
                                    tint = White, modifier = Modifier.size(27.dp))
                            }
                        }
                        Box(
                            Modifier.fillMaxWidth().weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            CountdownRing(progress, seg.name, seg.running, remaining)
                        }
                        Row(
                            Modifier.fillMaxWidth().height(58.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Pill.copy(alpha = 0.72f))
                                .border(1.dp, White.copy(alpha = 0.16f), RoundedCornerShape(50))
                                .padding(horizontal = 15.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.weight(0.92f)) {
                                Row(
                                    Modifier.fillMaxWidth().clickable { picker = true },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(painterResource(R.drawable.waqt_map_pin), null, Modifier.size(25.dp))
                                    Text(selected.name, color = White, fontSize = 17.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(start = 6.dp),
                                        maxLines = 1, softWrap = false)
                                    Text("⌄", color = White, fontSize = 19.sp,
                                        modifier = Modifier.padding(start = 5.dp))
                                }
                                DropdownMenu(
                                    expanded = picker, onDismissRequest = { picker = false },
                                    modifier = Modifier.heightIn(max = 440.dp).background(Panel)
                                ) {
                                    districts.sortedBy { it.name }.forEach { d ->
                                        DropdownMenuItem(
                                            text = { Text(d.name, color = White) },
                                            onClick = { selected = d; picker = false }
                                        )
                                    }
                                }
                            }
                            Box(Modifier.width(1.dp).height(40.dp).background(White.copy(alpha = 0.24f)))
                            Column(Modifier.weight(1.08f).padding(start = 12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(painterResource(R.drawable.waqt_sunrise), null, Modifier.size(19.dp))
                                    Text("সূর্যোদয়: ${fmt(prayers[0].end)}", fontSize = 14.sp,
                                        color = White, modifier = Modifier.padding(start = 6.dp),
                                        maxLines = 1, softWrap = false)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    Image(painterResource(R.drawable.waqt_maghrib), null, Modifier.size(19.dp))
                                    Text("সূর্যাস্ত: ${fmt(prayers[3].start)}", fontSize = 14.sp,
                                        color = White, modifier = Modifier.padding(start = 6.dp),
                                        maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }

                // Compact five-row panel. Each row receives the same available height.
                Column(
                    Modifier.weight(1.02f).fillMaxWidth()
                        .padding(horizontal = 8.dp).padding(top = 10.dp)
                        .clip(RoundedCornerShape(27.dp))
                        .background(Card.copy(alpha = 0.78f))
                        .border(1.dp, White.copy(alpha = 0.13f), RoundedCornerShape(27.dp))
                ) {
                    Column(Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 7.dp)) {
                        prayers.forEachIndexed { index, p ->
                            val active = p.name == activeName
                            Row(
                                Modifier.fillMaxWidth().weight(1f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .then(if (active) Modifier.background(ActiveBrush) else Modifier)
                                    .clickable { toggleAlarm(p) }
                                    .padding(start = 12.dp, end = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(painterResource(phaseIcon(p.name)), null, Modifier.size(34.dp))
                                Text(
                                    p.name, Modifier.weight(1f).padding(start = 12.dp),
                                    fontSize = 20.sp, maxLines = 1, softWrap = false,
                                    color = if (active) White else White.copy(alpha = 0.94f),
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                )
                                Text(
                                    "${fmt(p.start)} – ${fmt(p.end)}",
                                    modifier = Modifier.width(137.dp), fontSize = 15.sp,
                                    maxLines = 1, softWrap = false, textAlign = TextAlign.End,
                                    color = if (active) White else White.copy(alpha = 0.92f)
                                )
                                Spacer(Modifier.width(9.dp))
                                BellToggle(on = p.name in alarms, size = 36.dp) { toggleAlarm(p) }
                            }
                            if (index < prayers.lastIndex) {
                                HorizontalDivider(
                                    color = White.copy(alpha = 0.09f), thickness = 1.dp,
                                    modifier = Modifier.padding(start = 17.dp, end = 16.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom pill sits above, not underneath, the Android gesture indicator.
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                        .padding(top = 10.dp, bottom = 3.dp).navigationBarsPadding()
                        .height(56.dp).clip(RoundedCornerShape(50))
                        .background(Pill.copy(alpha = 0.78f))
                        .border(1.dp, White.copy(alpha = 0.16f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        Modifier.weight(1f).fillMaxHeight().clickable { alarmsOpen = true },
                        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(painterResource(R.drawable.waqt_alarm), null, tint = White, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(9.dp))
                        Text("অ্যালার্ম", color = White, fontSize = 18.sp)
                    }
                    Box(Modifier.width(1.dp).height(34.dp).background(White.copy(alpha = 0.22f)))
                    Row(
                        Modifier.weight(1f).fillMaxHeight().clickable {
                            viewMonth = java.time.YearMonth.from(date)
                            calendarOpen = true
                        },
                        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(painterResource(R.drawable.waqt_calendar), null, tint = White, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(9.dp))
                        Text("ক্যালেন্ডার", color = White, fontSize = 18.sp)
                    }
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
                                Modifier.fillMaxWidth().clickable { toggleAlarm(p) }.padding(vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(p.name, Modifier.weight(1f), color = White, fontSize = 19.sp)
                                Text(fmt(p.start), color = Muted, fontSize = 16.sp)
                                Spacer(Modifier.width(10.dp))
                                BellToggle(on = p.name in alarms, size = 36.dp) { toggleAlarm(p) }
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
