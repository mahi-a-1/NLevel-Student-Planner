
package com.nlevel.studentplanner.features.onboarding.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nlevel.studentplanner.R

private val WarmGold = Color(0xFFDAA06D)
private val SoftPeach = Color(0xFFFAD6A5)
private val White = Color(0xFFFFFFFF)
private val DarkBrown = Color(0xFF493626)

private val OrganicBlobShape = GenericShape { size, _ ->
    moveTo(size.width * 0.50f, size.height * 0.02f)
    cubicTo(
        size.width * 0.85f, -size.height * 0.02f,
        size.width * 1.02f, size.height * 0.22f,
        size.width * 0.96f, size.height * 0.52f
    )
    cubicTo(
        size.width * 0.94f, size.height * 0.83f,
        size.width * 0.75f, size.height * 1.02f,
        size.width * 0.43f, size.height * 0.97f
    )
    cubicTo(
        size.width * 0.12f, size.height * 0.94f,
        -size.width * 0.03f, size.height * 0.75f,
        size.width * 0.04f, size.height * 0.43f
    )
    cubicTo(
        size.width * 0.08f, size.height * 0.14f,
        size.width * 0.25f, size.height * 0.04f,
        size.width * 0.50f, size.height * 0.02f
    )
    close()
}

private data class OnboardingPage(
    val title: String,
    val description: String,
    val imageRes: Int
)

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit
) {
    var currentPage by remember { mutableIntStateOf(0) }

    val pages = listOf(
        OnboardingPage(
            title = stringResource(R.string.onboarding_title_dream_big),
            description = stringResource(R.string.onboarding_desc_dream_big),
            imageRes = R.drawable.img_2
        ),
        OnboardingPage(
            title = stringResource(R.string.onboarding_title_plan_journey),
            description = stringResource(R.string.onboarding_desc_plan_journey),
            imageRes = R.drawable.img_1
        ),
        OnboardingPage(
            title = stringResource(R.string.onboarding_title_become_more),
            description = stringResource(R.string.onboarding_desc_become_more),
            imageRes = R.drawable.img
        )
    )

    val page = pages[currentPage]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftPeach)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onFinished) {
                Text(
                    text = stringResource(R.string.onboarding_skip),
                    color = WarmGold,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.88f)
                .clip(OrganicBlobShape)
                .background(White),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = page.imageRes),
                contentDescription = page.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(34.dp))

        Text(
            text = page.title,
            style = MaterialTheme.typography.headlineMedium,
            color = DarkBrown,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = page.description,
            style = MaterialTheme.typography.bodyLarge,
            color = DarkBrown,
            textAlign = TextAlign.Center,
            lineHeight = 27.sp,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            pages.indices.forEach { index ->
                Box(
                    modifier = Modifier
                        .size(
                            width = if (index == currentPage) 26.dp else 9.dp,
                            height = 9.dp
                        )
                        .clip(CircleShape)
                        .background(
                            if (index == currentPage) WarmGold
                            else WarmGold.copy(alpha = 0.25f)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = {
                if (currentPage < pages.lastIndex) {
                    currentPage++
                } else {
                    onFinished()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = WarmGold,
                contentColor = White
            )
        ) {
            Text(
                text = if (currentPage == pages.lastIndex) {
                    stringResource(R.string.onboarding_get_started)
                } else {
                    stringResource(R.string.onboarding_next)
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
