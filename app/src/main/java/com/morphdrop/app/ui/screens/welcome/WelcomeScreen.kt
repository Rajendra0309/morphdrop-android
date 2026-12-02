package com.morphdrop.app.ui.screens.welcome

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import com.morphdrop.app.ui.components.MorphButton
import com.morphdrop.app.ui.components.MorphButtonVariant
import com.morphdrop.app.ui.components.brutalistShadowColor
import com.morphdrop.app.ui.components.hardShadow
import com.morphdrop.app.ui.theme.BrutalistPeachDark
import com.morphdrop.app.ui.theme.BrutalistPeachLight
import com.morphdrop.app.ui.theme.MorphDropTheme
import com.morphdrop.app.ui.theme.isNeoBrutalist
import kotlinx.coroutines.launch

@Composable
fun WelcomeScreen(
    onFinish: () -> Unit
) {
    val pages = listOf(
        OnboardingPage.Drop,
        OnboardingPage.Search,
        OnboardingPage.Favourites
    )
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            // Wide (a phone turned sideways, a tablet, a foldable
            // unfolded, a PC): the poster panel and the text sit side
            // by side. Narrow (phone portrait): panel on top, text
            // below. One layout per shape, so nothing overflows or
            // stretches on any screen.
            val isWide = maxWidth >= 600.dp
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar with Skip
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    if (pagerState.currentPage < pages.size - 1) {
                        MorphButton(
                            text = "Skip",
                            onClick = onFinish,
                            // A dark button like Next, not a plain text
                            // link — Skip is a real action on this screen.
                            variant = MorphButtonVariant.Primary
                        )
                    }
                }

                // Pager for Content
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) { position ->
                    OnboardingPagerItem(page = pages[position], isWide = isWide)
                }

                // Bottom Navigation Area: indicators 24dp above the
                // 56dp button. Capped at 560dp and centred, so the
                // button never stretches edge to edge on a tablet.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp)
                            .padding(top = 8.dp, bottom = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Page Indicators (Animated Dots)
                        Row(
                            modifier = Modifier.height(12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(pages.size) { iteration ->
                                val isSelected = pagerState.currentPage == iteration
                                val width by animateDpAsState(
                                    targetValue = if (isSelected) 24.dp else 8.dp,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                    label = "dot_width"
                                )
                                val color by animateColorAsState(
                                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary
                                                  else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                    label = "dot_color"
                                )

                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp)
                                        .height(8.dp)
                                        .width(width)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Primary Action Button
                        MorphButton(
                            text = if (pagerState.currentPage == pages.size - 1) "Start converting" else "Next",
                            onClick = {
                                if (pagerState.currentPage < pages.size - 1) {
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                } else {
                                    onFinish()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            variant = MorphButtonVariant.Primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingPagerItem(page: OnboardingPage, isWide: Boolean) {
    val brutalist = isNeoBrutalist
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.surface.luminance() < 0.5f
    // One pastel panel per page, in the app's own palette. The fills are
    // theme-aware: lemon / mint under Neo-Brutalist (and the matching
    // containers under System), peach for Favourites via its category
    // fill. Only the ink border + hard shadow are Neo-Brutalist-only.
    val panelFill = when (page) {
        OnboardingPage.Drop -> scheme.primaryContainer
        OnboardingPage.Search -> scheme.tertiaryContainer
        OnboardingPage.Favourites -> if (brutalist) {
            if (isDark) BrutalistPeachDark else BrutalistPeachLight
        } else {
            scheme.secondaryContainer
        }
    }
    val panelShape = RoundedCornerShape(24.dp)

    // The poster panel. A Surface, not a Box with background():
    // the Surface draws its fill and border itself, after the
    // hard-shadow modifier's drawBehind — so the shadow sits BEHIND
    // the pastel. A Box with background() then hardShadow() painted
    // the black shadow OVER the pastel and turned the whole panel
    // black, hiding the icons too.
    @Composable
    fun PosterPanel(modifier: Modifier) {
        Surface(
            modifier = modifier.then(
                if (brutalist) Modifier.hardShadow(
                    panelShape,
                    color = MaterialTheme.brutalistShadowColor
                ) else Modifier
            ),
            shape = panelShape,
            color = panelFill,
            border = if (brutalist) BorderStroke(2.5.dp, scheme.outline) else null
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                // Every page has a moving Lottie, like the first
                // page's file animation — no static icons. Search
                // gets the magnifier-over-paper animation; Favourites
                // gets the checkmark-with-sparkles (saved) one.
                LottieAnimationView(
                    resId = page.lottieRes,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }
        }
    }

    @Composable
    fun PageTitleAndDescription(textAlign: TextAlign, horizontalAlignment: Alignment.Horizontal) {
        Column(horizontalAlignment = horizontalAlignment) {
            Text(
                text = page.title,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.onBackground,
                    letterSpacing = (-0.5).sp
                ),
                textAlign = textAlign
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = page.description,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = scheme.onSurfaceVariant,
                    lineHeight = 26.sp,
                    textAlign = textAlign
                ),
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            // Privacy stays as a badge on the last page, not a whole
            // page: the offline promise is still there, in one pill.
            if (page == OnboardingPage.Favourites) {
                Spacer(modifier = Modifier.height(20.dp))
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = scheme.primaryContainer,
                    border = if (brutalist) BorderStroke(2.dp, scheme.outline) else null,
                    modifier = Modifier.then(
                        if (brutalist) Modifier.hardShadow(
                            RoundedCornerShape(100.dp),
                            offset = 3.dp,
                            color = MaterialTheme.brutalistShadowColor
                        ) else Modifier
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = scheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "100% offline",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = scheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }

    if (isWide) {
        // Panel left, text right. The panel height follows the space
        // it has (capped, so it never becomes a tower on a tablet),
        // and the whole row is capped at 900dp and centred.
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val panelHeight = (maxHeight - 32.dp).coerceAtMost(420.dp).coerceAtLeast(160.dp)
            Row(
                modifier = Modifier
                    .widthIn(max = 900.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PosterPanel(
                    modifier = Modifier
                        .weight(0.45f)
                        .height(panelHeight)
                )
                Spacer(modifier = Modifier.width(32.dp))
                Box(modifier = Modifier.weight(0.55f)) {
                    PageTitleAndDescription(
                        textAlign = TextAlign.Start,
                        horizontalAlignment = Alignment.Start
                    )
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            PosterPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            PageTitleAndDescription(
                textAlign = TextAlign.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            )
        }
    }
}

@Composable
fun LottieAnimationView(resId: Int, modifier: Modifier = Modifier) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(resId))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )

    if (composition != null) {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = modifier
        )
    }
}

// The three fast ways to find a tool — the onboarding teaches them on
// day one, so a new user never has to scroll through all 42 tools.
sealed class OnboardingPage(
    val title: String,
    val description: String,
    // Every page shows a moving Lottie — the Search and Favourites
    // pages used to show static icons, and they looked flat next to
    // the first page's file animation.
    val lottieRes: Int
) {
    data object Drop : OnboardingPage(
        title = "Drop any file",
        description = "Pick a PDF, image, or spreadsheet — the app suggests the right tools for it.",
        lottieRes = com.morphdrop.app.R.raw.convert
    )

    data object Search : OnboardingPage(
        title = "Search, don't scroll",
        description = "Type a name and find any of the 42 tools in seconds — no scrolling through the list.",
        // The magnifier-over-paper animation from the search
        // empty state.
        lottieRes = com.morphdrop.app.R.raw.empty_search
    )

    data object Favourites : OnboardingPage(
        title = "Favourite it once",
        description = "Tap the heart on any tool and it lives in Favourites, right at the top of Home.",
        // The heart animation he sent (Favourite.json) — a heart
        // with a burst. It suits this page better than the green
        // tick (success) that was here before.
        lottieRes = com.morphdrop.app.R.raw.favourite
    )
}

@Preview(name = "Light Mode", showBackground = true, showSystemUi = true, device = Devices.PIXEL_7_PRO)
@Composable
fun WelcomeScreenLightPreview() {
    MorphDropTheme(darkTheme = false) {
        WelcomeScreen(onFinish = {})
    }
}

@Preview(name = "Dark Mode", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, showSystemUi = true, device = Devices.PIXEL_7_PRO)
@Composable
fun WelcomeScreenDarkPreview() {
    MorphDropTheme(darkTheme = true) {
        WelcomeScreen(onFinish = {})
    }
}
