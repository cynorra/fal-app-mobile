package com.cynora.luna.feature.fortune.dailycard

import com.cynora.luna.feature.fortune.R
import androidx.compose.ui.res.stringResource
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cynora.luna.core.ui.modern.FoilCardOverlay
import com.cynora.luna.core.ui.modern.MysticIcon
import com.cynora.luna.core.ui.modern.MysticIconType
import com.cynora.luna.core.ui.theme.LunaColors
import com.cynora.luna.core.ui.theme.LunaEditorialFont
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyCardScreen(
    onBack: () -> Unit,
    viewModel: DailyCardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var isFlipped by remember { mutableStateOf(false) }
    // ✅ Double-tap koruması
    var isAnimating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "flip"
    )
    
    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.ui_fortune_dc_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.ui_fortune_back), tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.ui.graphics.Color.Transparent,
                    titleContentColor = LunaColors.Gold
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!isFlipped) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .widthIn(max = 280.dp)
                        .aspectRatio(1f)
                        .graphicsLayer { rotationY = rotation.coerceAtMost(90f); cameraDistance = 12f * density }
                        .clickable(enabled = !isAnimating) {
                            if (!isFlipped) {
                                isAnimating = true
                                isFlipped = true
                                viewModel.onIntent(DailyCardIntent.RevealCard)
                                scope.launch {
                                    delay(800)
                                    isAnimating = false
                                }
                            }
                        }
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(listOf(LunaColors.Gold, LunaColors.MysticPurple)),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    colors = CardDefaults.cardColors(containerColor = LunaColors.GlassFill),
        border = LunaColors.GlassBorder,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        FoilCardOverlay()
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            MysticIcon(type = MysticIconType.DAILY_CARD, size = 64.dp, tint = LunaColors.Gold)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                stringResource(R.string.ui_fortune_dc_tap),
                                fontFamily = LunaEditorialFont,
                                fontSize = 19.sp,
                                color = LunaColors.Gold,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(stringResource(R.string.ui_fortune_dc_breathe), fontSize = 14.sp, color = Color.White.copy(alpha = 0.6f))
            } else {
                state.card?.let { card ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.78f)
                            .widthIn(max = 280.dp)
                            .aspectRatio(1f)
                            .graphicsLayer { rotationY = -(180f - rotation).coerceAtLeast(0f).coerceAtMost(90f); cameraDistance = 12f * density }
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(listOf(LunaColors.Gold, LunaColors.MysticPurple)),
                                shape = RoundedCornerShape(16.dp)
                            ),
                        colors = CardDefaults.cardColors(containerColor = LunaColors.GlassFill),
        border = LunaColors.GlassBorder,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            FoilCardOverlay()
                            Column(
                                modifier = Modifier.fillMaxSize().padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(card.emoji, fontSize = 68.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    card.name,
                                    fontFamily = LunaEditorialFont,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = LunaColors.Gold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    card.keywords.joinToString(" • "),
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.75f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    MeaningSection(stringResource(R.string.ui_fortune_dc_general), card.generalMeaning)
                    MeaningSection(stringResource(R.string.ui_fortune_lbl_love), card.loveMeaning)
                    MeaningSection(stringResource(R.string.ui_fortune_lbl_career), card.careerMeaning)
                    MeaningSection(stringResource(R.string.ui_fortune_lbl_spiritual), card.spiritualMeaning)
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = LunaColors.Gold.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(stringResource(R.string.ui_fortune_dc_advice), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = LunaColors.Gold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(card.advice, fontSize = 14.sp, color = Color.White)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = LunaColors.MysticPurple.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(stringResource(R.string.ui_fortune_dc_affirmation), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = LunaColors.MysticPurple)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "\"${card.affirmation}\"",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    val shareContext = androidx.compose.ui.platform.LocalContext.current
                    Button(
                        onClick = {
                            com.cynora.luna.core.utils.ShareUtils.shareCard(
                                context = shareContext,
                                title = shareContext.getString(R.string.ui_fortune_dc_share_title, card.name),
                                body = card.generalMeaning + "\n\n" + card.advice,
                                footer = "\"${card.affirmation}\"",
                                medium = "daily_card"
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = LunaColors.MysticPurple)
                    ) {
                        Text(stringResource(R.string.ui_fortune_dc_share), color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            isAnimating = true
                            isFlipped = false
                            viewModel.onIntent(DailyCardIntent.DrawNewCard)
                            scope.launch {
                                delay(800)
                                isAnimating = false
                            }
                        },
                        enabled = !isAnimating,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = LunaColors.Gold)
                    ) {
                        Text(stringResource(R.string.ui_fortune_dc_another), color = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
private fun MeaningSection(title: String, meaning: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = LunaColors.GlassFill),
        border = LunaColors.GlassBorder,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = LunaColors.Gold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(meaning, fontSize = 14.sp, color = Color.White.copy(alpha = 0.9f), lineHeight = 20.sp)
        }
    }
}
