package com.example.picapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.atan2
import kotlin.math.PI
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private val Green     = Color(0xFF2EAA5B)
private val GreenL    = Color(0xFFE8F9EF)
private val Navy      = Color(0xFF1A1A2E)
private val Muted     = Color(0xFF9AA5B4)
private val BgColor   = Color(0xFFF0F4F8)
private val RoadGray  = Color(0xFFDDE3EE)
private val RoadEdge  = Color(0xFFCDD5E0)
private val GridColor = Color(0xFFDDE5F0)
private val GreenDash = Color(0xFF2EAA5B)

// ─── Slide data ───────────────────────────────────────────
private data class SlideData(
    val step: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val isLeft: Boolean,
    val detailContent: @Composable () -> Unit
)

private val slides = listOf(
    SlideData(
        step = "STEP 1", title = "What is PicApp?",
        subtitle = "Share rides to concerts, sports, and festivals you love.",
        emoji = "✨", isLeft = false,
        detailContent = {
            // Grøn hero box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(brush = Brush.verticalGradient(listOf(Color(0xFF2EAA5B), Color(0xFF4ADE80))))
                    .padding(24.dp)
            ) {
                Column {
                    Text("CONCERTS - SPORTS - FESTIVALS",
                        color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Share rides to events you love",
                        color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("PicApp connects drivers and passengers going to the same event so you save money, meet people, and help the planet.",
                        color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp, lineHeight = 20.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            DetailFeatureRow("📅", "Event-based rides", "Find or offer rides to concerts, sports matches, and festivals near you")
            DetailFeatureRow("👥", "Connect with people", "Meet others who share your passion for the same events")
            DetailFeatureRow("🌿", "Save money & the planet", "Split fuel costs and reduce your carbon footprint every trip")
        }
    ),
    SlideData(
        step = "STEP 2", title = "How it works",
        subtitle = "Post or search a trip, get matched, and confirm the ride.",
        emoji = "🔀", isLeft = true,
        detailContent = {
            DetailStep(1, "Post or search a trip", "Enter your event and route. Drivers post and passengers search.")
            DetailStep(2, "PicApp matches you", "The system matches you with people going the same way.")
            DetailStep(3, "Confirm and go", "Agree on the digital terms, confirm the ride, and head out.")
        }
    ),
    SlideData(
        step = "STEP 3", title = "Safety and trust",
        subtitle = "ID checks, digital agreements, reviews, and support.",
        emoji = "🛡️", isLeft = false,
        detailContent = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(GreenL)
                    .padding(20.dp)
            ) {
                Column {
                    Text("Ride with confidence", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Navy)
                    Spacer(Modifier.height(6.dp))
                    Text("Every person on PicApp goes through the safety process before they can share a ride.",
                        fontSize = 14.sp, color = Muted, lineHeight = 20.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            DetailFeatureRow("🪪", "ID-verified users", "All drivers and passengers verify their identity before joining PicApp")
            DetailFeatureRow("📄", "Digital agreements", "Every ride has a clear digital agreement signed by both parties")
            DetailFeatureRow("⭐", "Mutual reviews", "Both driver and passenger rate each other after every trip")
            DetailFeatureRow("📞", "24/7 Support", "Our team is always available if something goes wrong on your ride")
        }
    ),
    SlideData(
        step = "STEP 4", title = "Pricing",
        subtitle = "See the full price up front with secure in-app payment.",
        emoji = "💰", isLeft = true,
        detailContent = {
            Text("No hidden fees. You always see the full cost before confirming a ride.",
                fontSize = 14.sp, color = Muted, lineHeight = 20.sp)
            Spacer(Modifier.height(16.dp))
            // Priseksempel
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("EXAMPLE: CONCERT IN STOCKHOLM",
                        fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Muted, letterSpacing = 1.sp)
                    Spacer(Modifier.height(12.dp))
                    PriceRow("Driver sets price", "80 SEK")
                    Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFE4EBF3))
                    PriceRow("PicApp service fee", "10 SEK")
                    Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFE4EBF3))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("You pay", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Navy)
                        Text("90 SEK", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Green)
                    }
                }
            }
        }
    ),
    SlideData(
        step = "STEP 5", title = "Your role",
        subtitle = "Choose whether you drive, ride, or do both.",
        emoji = "⚙️", isLeft = false,
        detailContent = {
            RoleCard("🚗", "I am a Driver", "I will offer rides and earn money for fuel.")
            Spacer(Modifier.height(10.dp))
            RoleCard("🧍", "I am a Passenger", "I am looking for affordable rides to events.")
            Spacer(Modifier.height(10.dp))
            RoleCard("🔄", "I am both", "I sometimes drive, sometimes ride as a passenger.")
        }
    ),
    SlideData(
        step = "FINISH", title = "Ready to ride",
        subtitle = "Everything is in place to start exploring PicApp.",
        emoji = "✅", isLeft = true,
        detailContent = {
            Text("Final recap before you start using the app.", fontSize = 14.sp, color = Muted)
            Spacer(Modifier.height(16.dp))
            DetailFeatureRow("🎟️", "Travel to the events you care about", "Find rides to concerts, sports matches, and festivals with people heading the same way.")
            DetailFeatureRow("💰", "Book with full pricing transparency", "See the complete price before you confirm and pay securely in-app.")
            DetailFeatureRow("🛡️", "Ride safely with verified users", "All users are ID-verified and both sides review each other after every trip.")
        }
    ),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var showHome by remember { mutableStateOf(false) }
                if (showHome) HomeScreen()
                else OnboardingScreen(onFinish = { showHome = true })
            }
        }
    }
}

@Composable
private fun OnboardingScreen(onFinish: () -> Unit = {}) {
    var currentIndex by remember { mutableIntStateOf(0) }
    var showDetail  by remember { mutableStateOf(false) }
    val slide = slides[currentIndex]

    val stripeOffset = 0f

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
    ) {
        val screenW = this.maxWidth
        val screenH = this.maxHeight

        // Shared stop positions — road and car both use these exact values
        val rxDp = screenW * 0.75f - 52.dp
        val lxDp = screenW * 0.25f
        val stopXsDp = slides.map { if (it.isLeft) lxDp else rxDp }
        val stopYsDp = slides.mapIndexed { i, _ ->
            screenH * (0.65f - i.toFloat() * 0.50f / (slides.size - 1)) + 100.dp
        }

        // Single float drives the car along the bezier path (0.0 = slide 0, 1.0 = slide 1, …)
        val carT by animateFloatAsState(
            targetValue   = currentIndex.toFloat(),
            animationSpec = tween(900, easing = FastOutSlowInEasing),
            label         = "carT"
        )

        // Evaluate the same cubic bezier the road uses for this segment
        val segIdx = carT.toInt().coerceIn(0, slides.size - 2)
        val segT   = (carT - segIdx).coerceIn(0f, 1f)
        val p0x = stopXsDp[segIdx].value;      val p3x = stopXsDp[segIdx + 1].value
        val p0y = stopYsDp[segIdx].value;      val p3y = stopYsDp[segIdx + 1].value
        val dyVal = p0y - p3y
        fun bez(t: Float, a: Float, b: Float, c: Float, d: Float): Float {
            val u = 1f - t; return u*u*u*a + 3f*u*u*t*b + 3f*u*t*t*c + t*t*t*d
        }
        val carXDp = Dp(bez(segT, p0x, p0x,              p3x,              p3x))
        val carYDp = Dp(bez(segT, p0y, p0y - dyVal*0.72f, p3y + dyVal*0.72f, p3y))

        val containerOffsetState = animateDpAsState(
            targetValue   = screenH * (0.65f - currentIndex.toFloat() * 0.50f / (slides.size - 1)) - ((slides.size - 1 - currentIndex) * 300).dp,
            animationSpec = tween(900, easing = FastOutSlowInEasing),
            label         = "containerOffset"
        )

        // Vej
        Box(modifier = Modifier.fillMaxSize().drawBehind {
            val w  = size.width
            val h  = size.height
            val rw = w * 0.10f

            val gc = GridColor.copy(alpha = 0.5f)
            var gx = 0f; while (gx <= w) { drawLine(gc, Offset(gx,0f), Offset(gx,h), 1f); gx += 55f }
            var gy = 0f; while (gy <= h) { drawLine(gc, Offset(0f,gy), Offset(w,gy), 1f); gy += 55f }

            val rx = rxDp.toPx()
            val lx = lxDp.toPx()
            val stopXs = stopXsDp.map { it.toPx() }
            val stopYs = stopYsDp.map { it.toPx() }

            val roadPath = Path().apply {
                val gapY = if (stopYs.size > 1) stopYs[0] - stopYs[1] else h * 0.10f

                // Virtual points beyond the screen — opposite x to keep the S-curve going
                val bottomX = if (stopXs[0] == rx) lx else rx
                val bottomY = stopYs[0] + gapY          // below screen
                val topX    = if (stopXs.last() == rx) lx else rx
                val topY    = stopYs.last() - gapY      // above screen

                // Enter with a curve (not a straight line) from below the screen
                moveTo(bottomX, bottomY)
                cubicTo(bottomX, bottomY - gapY * 0.72f,  stopXs[0], stopYs[0] + gapY * 0.72f,  stopXs[0], stopYs[0])

                // Curves between each stop
                for (i in 1 until stopXs.size) {
                    val px = stopXs[i - 1]; val py = stopYs[i - 1]
                    val nx = stopXs[i];     val ny = stopYs[i]
                    val dy = py - ny
                    cubicTo(px, py - dy * 0.72f,  nx, ny + dy * 0.72f,  nx, ny)
                }

                // Exit with a curve (not a straight line) off the top of the screen
                cubicTo(stopXs.last(), stopYs.last() - gapY * 0.72f,  topX, topY + gapY * 0.72f,  topX, topY)
            }

            drawPath(roadPath, RoadEdge, style = Stroke(width = rw + 6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(roadPath, RoadGray, style = Stroke(width = rw,      cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(roadPath, GreenDash, style = Stroke(
                width = 9f, cap = StrokeCap.Round, join = StrokeJoin.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(36f, 22f), 0f)
            ))
        })

        // Compute car heading from path tangent (finite-difference on the shared bezier)
        fun evalBezAt(tGlobal: Float): Pair<Float, Float> {
            val si = tGlobal.toInt().coerceIn(0, slides.size - 2)
            val st = (tGlobal - si).coerceIn(0f, 1f)
            val px0 = stopXsDp[si].value;     val px3 = stopXsDp[si + 1].value
            val py0 = stopYsDp[si].value;     val py3 = stopYsDp[si + 1].value
            val dy  = py0 - py3
            return Pair(bez(st, px0, px0, px3, px3),
                        bez(st, py0, py0 - dy*0.72f, py3 + dy*0.72f, py3))
        }
        val rotDt = 0.04f
        val (rx1, ry1) = evalBezAt((carT - rotDt).coerceAtLeast(0f))
        val (rx2, ry2) = evalBezAt((carT + rotDt).coerceAtMost((slides.size - 1).toFloat()))
        val carAngle = (atan2((ry2 - ry1).toDouble(), (rx2 - rx1).toDouble()) * (180.0 / PI) + 90.0).toFloat()

        Canvas(modifier = Modifier.fillMaxSize()) {
            val cxPx = carXDp.toPx()
            val cyPx = carYDp.toPx()
            val carW = 28.dp.toPx()
            val carH = 50.dp.toPx()
            withTransform({ rotate(carAngle, pivot = Offset(cxPx, cyPx)) }) {
                // Drop shadow
                drawRoundRect(
                    color        = Color.Black.copy(alpha = 0.14f),
                    topLeft      = Offset(cxPx - carW/2f + 3f, cyPx - carH/2f + 5f),
                    size         = Size(carW, carH),
                    cornerRadius = CornerRadius(carW * 0.22f)
                )
                // Body
                drawRoundRect(
                    color        = Color(0xFF2EAA5B),
                    topLeft      = Offset(cxPx - carW/2f, cyPx - carH/2f),
                    size         = Size(carW, carH),
                    cornerRadius = CornerRadius(carW * 0.22f)
                )
                // Front windshield
                drawRoundRect(
                    color        = Color(0xFF194D30).copy(alpha = 0.70f),
                    topLeft      = Offset(cxPx - carW*0.30f, cyPx - carH*0.40f),
                    size         = Size(carW*0.60f, carH*0.15f),
                    cornerRadius = CornerRadius(carW * 0.07f)
                )
                // Roof
                drawRoundRect(
                    color        = Color(0xFF194D30),
                    topLeft      = Offset(cxPx - carW*0.30f, cyPx - carH*0.21f),
                    size         = Size(carW*0.60f, carH*0.30f),
                    cornerRadius = CornerRadius(carW * 0.07f)
                )
                // Rear windshield
                drawRoundRect(
                    color        = Color(0xFF194D30).copy(alpha = 0.55f),
                    topLeft      = Offset(cxPx - carW*0.30f, cyPx + carH*0.11f),
                    size         = Size(carW*0.60f, carH*0.12f),
                    cornerRadius = CornerRadius(carW * 0.05f)
                )
                // Tail lights
                val tlW = carW * 0.20f
                val tlH = carH * 0.065f
                val tlY = cyPx + carH * 0.37f
                drawRoundRect(
                    color        = Color(0xFFEF4444),
                    topLeft      = Offset(cxPx - carW/2f + carW*0.05f, tlY),
                    size         = Size(tlW, tlH),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
                drawRoundRect(
                    color        = Color(0xFFEF4444),
                    topLeft      = Offset(cxPx + carW/2f - carW*0.05f - tlW, tlY),
                    size         = Size(tlW, tlH),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
            }
        }

        // Kortene: slide 0 er NEDERST, slide 5 er ØVERST
        // Verden scroller opad når index stiger
        Box(modifier = Modifier.fillMaxSize().offset { IntOffset(0, containerOffsetState.value.roundToPx()) }) {
            slides.forEachIndexed { i, s ->
                val cardTop = ((slides.size - 1 - i) * 300).dp
                StepCard(
                    slide     = s,
                    isActive  = i == currentIndex,
                    onDetails = { showDetail = true },
                    modifier  = Modifier
                        .absoluteOffset(
                            x = if (s.isLeft) 2.dp else screenW * 0.66f,
                            y = cardTop
                        )
                        .width(screenW * 0.34f)
                )
            }
        }

        // Skip
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 16.dp, end = 16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .clickable(remember { MutableInteractionSource() }, null) { onFinish() }
                .padding(horizontal = 18.dp, vertical = 9.dp)
        ) {
            Text("Skip", color = Muted, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }

        // Dots
        Row(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 88.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            slides.forEachIndexed { i, _ ->
                val active = i == currentIndex
                val done   = i < currentIndex
                val dw by animateDpAsState(if (active) 28.dp else 8.dp, tween(300), label = "dot")
                Box(Modifier.height(8.dp).width(dw).clip(RoundedCornerShape(4.dp))
                    .background(if (active || done) Green else Color(0xFFCDD5E0)))
            }
        }

        // Continue knap
        Button(
            onClick = { if (currentIndex < slides.size - 1) currentIndex++ else onFinish() },
            modifier = Modifier.align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
                .fillMaxWidth().height(56.dp),
            shape  = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Green)
        ) {
            Text(
                text = if (currentIndex == slides.size - 1) "Start using app" else "Continue  ›",
                fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White
            )
        }
    }

    // Details dialog
    if (showDetail) {
        DetailsDialog(
            slide    = slide,
            index    = currentIndex,
            total    = slides.size,
            onClose  = { showDetail = false },
            onPrev   = { if (currentIndex > 0) { currentIndex--; showDetail = true } else showDetail = false },
            onNext   = { if (currentIndex < slides.size - 1) { currentIndex++; showDetail = true } else { showDetail = false; onFinish() } }
        )
    }
}

@Composable
private fun DetailsDialog(
    slide   : SlideData,
    index   : Int,
    total   : Int,
    onClose : () -> Unit,
    onPrev  : () -> Unit,
    onNext  : () -> Unit
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f))
                .clickable(remember { MutableInteractionSource() }, null) { onClose() },
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .fillMaxHeight(0.48f)
                    .clickable(remember { MutableInteractionSource() }, null) {},
                shape  = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(Green)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(slide.step, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                    color = Color.White, letterSpacing = 0.8.sp)
                            }
                            Text("Map stop ${index + 1} of $total", fontSize = 13.sp, color = Muted)
                        }
                        Box(
                            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFFF0F4FA))
                                .clickable(remember { MutableInteractionSource() }, null) { onClose() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("✕", fontSize = 14.sp, color = Muted)
                        }
                    }

                    // Title + subtitle
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text(slide.title, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Navy)
                        Spacer(Modifier.height(6.dp))
                        Text(slide.subtitle, fontSize = 15.sp, color = Muted, lineHeight = 22.sp)
                        Spacer(Modifier.height(8.dp))
                        // Progress bar
                        Box(modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFFE4EBF3))) {
                            Box(modifier = Modifier.fillMaxWidth((index + 1).toFloat() / total).height(4.dp)
                                .clip(RoundedCornerShape(2.dp)).background(Green))
                        }
                        Text("Onboarding step ${index + 1} of ${total - 1}", fontSize = 12.sp, color = Muted,
                            modifier = Modifier.padding(top = 4.dp))
                    }

                    Spacer(Modifier.height(16.dp))

                    // Scroll bart indhold
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                    ) {
                        slide.detailContent()
                        Spacer(Modifier.height(16.dp))
                    }

                    // Bund knapper
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (index > 0) {
                            OutlinedButton(
                                onClick = onPrev,
                                modifier = Modifier.weight(1f).height(50.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Navy)
                            ) {
                                Text("‹  Previous", fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            OutlinedButton(
                                onClick = onClose,
                                modifier = Modifier.weight(1f).height(50.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Navy)
                            ) {
                                Text("✕  Close", fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Button(
                            onClick  = onNext,
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape  = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Green)
                        ) {
                            Text(
                                if (index == slides.size - 1) "Start using app" else "Next stop  ›",
                                fontWeight = FontWeight.Bold, color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─── Hjælper composables ──────────────────────────────────
@Composable
private fun DetailFeatureRow(emoji: String, title: String, desc: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        shape    = RoundedCornerShape(14.dp),
        colors   = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
    ) {
        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top) {
            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(GreenL),
                contentAlignment = Alignment.Center) {
                Text(emoji, fontSize = 18.sp)
            }
            Column {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Navy)
                Spacer(Modifier.height(2.dp))
                Text(desc, fontSize = 13.sp, color = Muted, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
private fun DetailStep(num: Int, title: String, desc: String) {
    Row(modifier = Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(28.dp).clip(RoundedCornerShape(14.dp)).background(Green),
                contentAlignment = Alignment.Center) {
                Text("$num", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            if (num < 3) Box(modifier = Modifier.width(2.dp).height(32.dp).background(GreenL))
        }
        Column(modifier = Modifier.padding(top = 4.dp)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Navy)
            Spacer(Modifier.height(3.dp))
            Text(desc, fontSize = 13.sp, color = Muted, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun RoleCard(emoji: String, title: String, desc: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(14.dp),
        colors   = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
    ) {
        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(GreenL),
                contentAlignment = Alignment.Center) {
                Text(emoji, fontSize = 20.sp)
            }
            Column {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Navy)
                Text(desc, fontSize = 13.sp, color = Muted, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
private fun PriceRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 14.sp, color = Muted)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Navy)
    }
}

@Composable
private fun StepCard(
    slide    : SlideData,
    modifier : Modifier = Modifier,
    isActive : Boolean,
    onDetails: () -> Unit
) {
    val alpha = if (isActive) 1f else 0.55f
    Card(
        modifier  = modifier,
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = if (isActive) 1f else 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 10.dp else 2.dp),
        border    = if (isActive) androidx.compose.foundation.BorderStroke(2.dp, Green) else null
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (isActive) GreenL else Color(0xFFF0F4FA)),
                    contentAlignment = Alignment.Center) {
                    Text(slide.emoji, fontSize = 20.sp)
                }
                Text(slide.step, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    color = if (isActive) Green else Muted, letterSpacing = 0.8.sp)
            }
            Spacer(Modifier.height(10.dp))
            Text(slide.title, fontSize = if (isActive) 17.sp else 14.sp,
                fontWeight = FontWeight.Bold, color = Navy.copy(alpha = alpha),
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text(slide.subtitle, fontSize = 13.sp, color = Muted.copy(alpha = alpha),
                lineHeight = 18.sp, maxLines = if (isActive) 3 else 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()) {
                if (isActive) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Green)
                            .clickable(remember { MutableInteractionSource() }, null) { onDetails() }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text("ⓘ  Details", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                } else {
                    Text("ⓘ  Details", fontSize = 12.sp, color = Muted.copy(alpha = 0.7f))
                }

            }
        }
    }
}