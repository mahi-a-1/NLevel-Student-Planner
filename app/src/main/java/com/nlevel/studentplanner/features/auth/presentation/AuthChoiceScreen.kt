
package com.nlevel.studentplanner.features.auth.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
fun AuthChoiceScreen(
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftPeach)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Brand header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(WarmGold),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "N",
                    color = White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Column(
                modifier = Modifier.padding(start = 12.dp)
            ) {
                Text(
                    "NLEVEL",
                    color = DarkBrown,
                    fontSize = 20.sp,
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

            Spacer(modifier = Modifier.weight(1f))

            Text(
                "01 / 02",
                color = DarkBrown.copy(alpha = 0.65f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Hero section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(WarmGold)
        ) {
            // Decorative geometric shapes
            Box(
                modifier = Modifier
                    .size(175.dp)
                    .offset(x = 225.dp, y = (-65).dp)
                    .background(
                        White.copy(alpha = 0.20f),
                        CircleShape
                    )
            )

            Box(
                modifier = Modifier
                    .size(115.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = 35.dp, y = 35.dp)
                    .border(
                        1.5.dp,
                        White.copy(alpha = 0.55f),
                        CircleShape
                    )
            )

            Box(
                modifier = Modifier
                    .size(45.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = (-35).dp, y = 35.dp)
                    .background(
                        White.copy(alpha = 0.30f),
                        CircleShape
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(25.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "YOUR NEXT LEVEL",
                    color = DarkBrown.copy(alpha = 0.70f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(17.dp))

                Text(
                    "YOUR NEXT LEVEL\nSTARTS WITH ONE\nDECISION.",
                    color = DarkBrown,
                    fontSize = 27.sp,
                    lineHeight = 35.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                )

                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    "Dream it. Plan it. Become it.",
                    color = DarkBrown.copy(alpha = 0.80f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            "WELCOME TO NLEVEL",
            color = DarkBrown,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.8.sp
        )

        Spacer(modifier = Modifier.height(9.dp))

        Text(
            "How would you like to continue?",
            color = DarkBrown,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(9.dp))

        Text(
            "Your journey toward a more organized and focused student life starts here.",
            color = DarkBrown.copy(alpha = 0.72f),
            fontSize = 13.sp,
            lineHeight = 21.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(27.dp))

        // Sign In button
        Button(
            onClick = onLoginClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(17.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = WarmGold,
                contentColor = White
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 3.dp
            )
        ) {
            Text(
                "Sign In  →",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Create Account button
        OutlinedButton(
            onClick = onRegisterClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(17.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.5.dp,
                WarmGold
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = White,
                contentColor = DarkBrown
            )
        ) {
            Text(
                "Create Account  +",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            "DON'T STOP AT YOUR CURRENT LEVEL.",
            color = DarkBrown.copy(alpha = 0.70f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            "Keep growing. Keep becoming.",
            color = DarkBrown.copy(alpha = 0.65f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))
    }
}
