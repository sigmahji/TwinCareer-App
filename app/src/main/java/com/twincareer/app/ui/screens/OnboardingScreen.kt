package com.twincareer.app.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twincareer.app.ui.theme.BrandBlue400
import com.twincareer.app.ui.theme.BrandEmerald500
import com.twincareer.app.ui.theme.BrandIndigo500
import com.twincareer.app.ui.theme.BrandSlate900
import com.twincareer.app.ui.theme.BrandTeal400
import com.twincareer.app.ui.theme.BrandTeal600
import com.twincareer.app.ui.theme.BrandTeal700
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private data class OnboardingPage(
    val kicker: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val highlightPill: String,
)

private val onboardingPages = listOf(
    OnboardingPage(
        kicker = "AI DIGITAL TWIN",
        title = "Turn Your Transcript Into an Industry Twin",
        subtitle = "Upload any academic PDF or load our FAST-NUCES / NUST profile to build a structured skill graph verified from your courses and GPA.",
        icon = Icons.Rounded.Fingerprint,
        highlightPill = "PDF Parsing • Skill Graph • GPA Verified",
    ),
    OnboardingPage(
        kicker = "PAKISTAN TECH RADAR",
        title = "Benchmark Against Live Local Roles",
        subtitle = "Scan entry-level engineering roles in Islamabad, Lahore & Rawalpindi with transparent PKR bands, radial match scores, and exact skill deltas.",
        icon = Icons.Rounded.Radar,
        highlightPill = "Islamabad • Lahore • Rawalpindi",
    ),
    OnboardingPage(
        kicker = "7-DAY MICRO-SPRINTS",
        title = "Close Skill Gaps & Export X-Y-Z Resumes",
        subtitle = "Check off daily sprint deliverables to boost your Match % live, export Google X-Y-Z ATS resumes, and drill with a 90s AI interview coach.",
        icon = Icons.Rounded.RocketLaunch,
        highlightPill = "57% → 86% Boost • X-Y-Z CV • Mock Drill",
    ),
)

@Composable
fun OnboardingScreen(
    onLaunchEmpty: () -> Unit,
    onQuickStartDemo: () -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()

    val infiniteTransition = rememberInfiniteTransition(label = "onboardingPulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseVal",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(BrandSlate900, Color(0xFF0E293C), Color(0xFF0A3E42))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar: Brand + Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BrandTeal600,
                        modifier = Modifier.size(34.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "TwinCareer",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                        )
                        Text(
                            text = "Workforce Launchpad",
                            color = BrandTeal400,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                TextButton(onClick = onLaunchEmpty) {
                    Text("Skip", color = Color.White.copy(alpha = 0.8f))
                }
            }

            Spacer(Modifier.height(12.dp))

            // Pager Showcase
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { pageIndex ->
                val page = onboardingPages[pageIndex]
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    // Illustrated Interactive Vector Showcase Canvas
                    Box(
                        modifier = Modifier.size(230.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val maxR = size.minDimension * 0.45f

                            // Concentric animated rings
                            drawCircle(
                                color = BrandTeal400.copy(alpha = 0.12f + 0.08f * pulse),
                                radius = maxR * (0.92f + 0.08f * pulse),
                                center = center,
                                style = Stroke(width = 2.dp.toPx()),
                            )
                            drawCircle(
                                color = BrandBlue400.copy(alpha = 0.18f),
                                radius = maxR * 0.7f,
                                center = center,
                                style = Stroke(width = 1.5.dp.toPx()),
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(BrandTeal600.copy(alpha = 0.45f), Color.Transparent),
                                    center = center,
                                    radius = maxR * 0.65f,
                                ),
                                radius = maxR * 0.65f,
                                center = center,
                            )

                            when (pageIndex) {
                                0 -> {
                                    // Orbiting skill nodes around Digital Twin
                                    val angles = listOf(0.4, 1.6, 2.8, 4.1, 5.3)
                                    angles.forEachIndexed { idx, baseAngle ->
                                        val ang = baseAngle + pulse * 0.25
                                        val r = if (idx % 2 == 0) maxR * 0.86f else maxR * 0.66f
                                        val pt = Offset(
                                            center.x + (cos(ang) * r).toFloat(),
                                            center.y + (sin(ang) * r).toFloat(),
                                        )
                                        drawLine(
                                            color = BrandTeal400.copy(alpha = 0.35f),
                                            start = center,
                                            end = pt,
                                            strokeWidth = 1.5.dp.toPx(),
                                        )
                                        drawCircle(
                                            color = if (idx % 2 == 0) BrandTeal400 else BrandEmerald500,
                                            radius = 6.dp.toPx(),
                                            center = pt,
                                        )
                                    }
                                }
                                1 -> {
                                    // Radar sweep & 3 Pakistani city pings (ISB, LHR, RWP)
                                    drawArc(
                                        brush = Brush.sweepGradient(
                                            listOf(Color.Transparent, BrandTeal400.copy(alpha = 0.45f))
                                        ),
                                        startAngle = -60f + pulse * 120f,
                                        sweepAngle = 70f,
                                        useCenter = true,
                                        topLeft = Offset(center.x - maxR * 0.85f, center.y - maxR * 0.85f),
                                        size = androidx.compose.ui.geometry.Size(maxR * 1.7f, maxR * 1.7f),
                                    )
                                    val pins = listOf(
                                        Offset(center.x - 42.dp.toPx(), center.y - 34.dp.toPx()),
                                        Offset(center.x + 48.dp.toPx(), center.y - 12.dp.toPx()),
                                        Offset(center.x - 12.dp.toPx(), center.y + 46.dp.toPx()),
                                    )
                                    pins.forEach { pt ->
                                        drawCircle(BrandEmerald500.copy(alpha = 0.28f), 12.dp.toPx(), pt)
                                        drawCircle(BrandEmerald500, 5.dp.toPx(), pt)
                                    }
                                }
                                else -> {
                                    // Rising career match trajectory curve (57% -> 86%)
                                    val path = Path().apply {
                                        moveTo(center.x - 68.dp.toPx(), center.y + 42.dp.toPx())
                                        lineTo(center.x - 22.dp.toPx(), center.y + 18.dp.toPx())
                                        lineTo(center.x + 20.dp.toPx(), center.y - 14.dp.toPx())
                                        lineTo(center.x + 66.dp.toPx(), center.y - 46.dp.toPx())
                                    }
                                    drawPath(
                                        path = path,
                                        brush = Brush.horizontalGradient(listOf(BrandIndigo500, BrandTeal400, BrandEmerald500)),
                                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round),
                                    )
                                    drawCircle(BrandEmerald500, 8.dp.toPx(), Offset(center.x + 66.dp.toPx(), center.y - 46.dp.toPx()))
                                }
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = BrandTeal700.copy(alpha = 0.92f),
                            border = BorderStroke(2.dp, BrandTeal400.copy(alpha = 0.65f)),
                            modifier = Modifier.size(78.dp),
                            shadowElevation = 10.dp,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = page.icon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(38.dp),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = BrandTeal400.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, BrandTeal400.copy(alpha = 0.4f)),
                    ) {
                        Text(
                            text = page.kicker,
                            color = BrandTeal400,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = page.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = page.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFCBD5E1),
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp,
                    )

                    Spacer(Modifier.height(18.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    ) {
                        Text(
                            text = page.highlightPill,
                            color = Color(0xFFE2E8F0),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            // Pager Indicator Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 16.dp),
            ) {
                repeat(onboardingPages.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (selected) 28.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (selected) BrandTeal400 else Color.White.copy(alpha = 0.28f))
                    )
                }
            }

            // Bottom Action CTAs
            Button(
                onClick = onQuickStartDemo,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = BrandSlate900,
                ),
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = BrandTeal700)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Quick-Start with Demo Student",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                )
            }

            Spacer(Modifier.height(10.dp))

            val isLast = pagerState.currentPage == onboardingPages.lastIndex
            OutlinedButton(
                onClick = {
                    if (isLast) {
                        onLaunchEmpty()
                    } else {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            ) {
                Text(if (isLast) "Enter TwinCareer Workspace" else "Next Feature")
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}
