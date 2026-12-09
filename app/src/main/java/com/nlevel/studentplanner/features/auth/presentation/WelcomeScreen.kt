
package com.nlevel.studentplanner.features.auth.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SoftPeach = Color(0xFFFAD6A5)
private val WarmGold = Color(0xFFDAA06D)
private val White = Color(0xFFFFFFFF)
private val DarkBrown = Color(0xFF493626)

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Brand
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(WarmGold),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "N",
                    color = White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Column(modifier = Modifier.padding(start = 11.dp)) {
                Text(
                    "NLEVEL",
                    color = DarkBrown,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )
                Text(
                    "STUDENT PLANNER",
                    color = DarkBrown.copy(alpha = 0.65f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        // Custom graphic hero
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(365.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(WarmGold)
        ) {
            Box(
                modifier = Modifier
                    .size(205.dp)
                    .offset(x = 205.dp, y = (-75).dp)
                    .background(White.copy(alpha = 0.22f), CircleShape)
            )

            Box(
                modifier = Modifier
                    .size(150.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 55.dp, y = 95.dp)
                    .border(1.dp, White.copy(alpha = 0.45f), CircleShape)
            )

            Box(
                modifier = Modifier
                    .size(95.dp)
                    .align(Alignment.BottomStart)
                    .offset(x = (-35).dp, y = 25.dp)
                    .background(SoftPeach, CircleShape)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(25.dp)
            ) {
                Text(
                    "YOUR NEXT CHAPTER",
                    color = DarkBrown.copy(alpha = 0.7f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    "THINK BIG.\nPLAN SMART.\nGO BEYOND.",
                    color = DarkBrown,
                    fontSize = 31.sp,
                    lineHeight = 39.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.7).sp
                )
            }

            // Floating planner illustration
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
                    .rotate(-4f)
                    .width(245.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(White)
                    .padding(17.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "MY DAILY PLAN",
                            color = DarkBrown,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )

                        Box(
                            modifier = Modifier
                                .size(25.dp)
                                .clip(CircleShape)
                                .background(WarmGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "N",
                                color = White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(13.dp))

                    PlannerGraphicRow("08:00", "Lectures", true)
                    Spacer(modifier = Modifier.height(10.dp))
                    PlannerGraphicRow("10:00", "Study session", true)
                    Spacer(modifier = Modifier.height(10.dp))
                    PlannerGraphicRow("02:00", "Personal goals", false)
                }
            }
        }

        Spacer(modifier = Modifier.height(27.dp))

        Text(
            "YOUR FUTURE ISN'T\nA MATTER OF CHANCE.",
            color = DarkBrown,
            fontSize = 25.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            letterSpacing = (-0.4).sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            "It's a matter of planning. Organize your student life, stay focused on your goals, and make every day count.",
            color = DarkBrown.copy(alpha = 0.78f),
            fontSize = 14.sp,
            lineHeight = 23.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(25.dp))

        Button(
            onClick = onGetStarted,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(17.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = WarmGold,
                contentColor = White
            )
        ) {
            Text(
                "Get Started  →",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(17.dp))

        Text(
            "YOUR JOURNEY. YOUR GOALS. YOUR NEXT LEVEL.",
            color = DarkBrown.copy(alpha = 0.70f),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun PlannerGraphicRow(
    time: String,
    activity: String,
    completed: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(17.dp)
                .clip(CircleShape)
                .background(if (completed) WarmGold else White)
                .border(1.dp, WarmGold, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (completed) {
                Text(
                    "✓",
                    color = White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            time,
            color = DarkBrown.copy(alpha = 0.65f),
            fontSize = 10.sp,
            modifier = Modifier.padding(start = 9.dp)
        )

        Text(
            activity,
            color = DarkBrown,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 10.dp)
        )
    }
}
