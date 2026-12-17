package com.cynora.luna.feature.fortune.birthchart

import com.cynora.luna.feature.fortune.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cynora.luna.core.data.repository.BirthChartData
import com.cynora.luna.core.ui.modern.LunaPrimaryButton
import com.cynora.luna.core.ui.modern.NatalChartWheel
import com.cynora.luna.core.ui.theme.LunaColors
import com.cynora.luna.core.ui.theme.LunaEditorialFont
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthChartScreen(
    onBack: () -> Unit,
    viewModel: BirthChartViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    
    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.ui_fortune_bc_title)) },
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
                .padding(16.dp)
        ) {
            if (state.birthInfo == null) {
                BirthInfoForm { date, time, place ->
                    viewModel.onIntent(BirthChartIntent.SubmitBirthInfo(date, time, place))
                }
            } else if (state.birthChart != null) {
                BirthChartResult(state.birthChart!!)
                Spacer(modifier = Modifier.height(16.dp))
                val shareContext = androidx.compose.ui.platform.LocalContext.current
                LunaPrimaryButton(
                    text = stringResource(R.string.ui_fortune_bc_share),
                    onClick = {
                        val chart = state.birthChart!!
                        com.cynora.luna.core.utils.ShareUtils.shareCard(
                            context = shareContext,
                            title = shareContext.getString(R.string.ui_fortune_bc_share_title),
                            body = shareContext.getString(
                                R.string.ui_fortune_bc_share_body,
                                "${chart.sunSign.symbol} ${chart.sunSign.displayName}",
                                "${chart.moonSign.symbol} ${chart.moonSign.displayName}",
                                "${chart.risingSign.symbol} ${chart.risingSign.displayName}",
                                chart.personality
                            ),
                            footer = shareContext.getString(R.string.ui_fortune_bc_share_footer),
                            medium = "big_three"
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                LunaPrimaryButton(
                    text = stringResource(R.string.ui_fortune_bc_another),
                    onClick = { viewModel.onIntent(BirthChartIntent.Reset) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthInfoForm(
    onSubmit: (LocalDate, LocalTime?, String) -> Unit
) {
    var selectedDate by remember { mutableStateOf(LocalDate(1996, 6, 15)) }
    var selectedTime by remember { mutableStateOf<LocalTime?>(null) }
    var place by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                set(selectedDate.year, selectedDate.monthNumber - 1, selectedDate.dayOfMonth, 12, 0, 0)
            }.timeInMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val dt = Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC)
                        selectedDate = dt.date
                    }
                    showDatePicker = false
                }) {
                    Text(stringResource(R.string.ui_fortune_bc_reveal), color = LunaColors.Gold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.ui_fortune_close), color = Color.White.copy(alpha = 0.6f))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = selectedTime?.hour ?: 12,
            initialMinute = selectedTime?.minute ?: 0,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = LunaColors.SurfaceDark,
            title = { Text(stringResource(R.string.ui_fortune_bc_time), color = LunaColors.Gold) },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(onClick = {
                    selectedTime = LocalTime(timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }) {
                    Text(stringResource(R.string.ui_fortune_bc_reveal), color = LunaColors.Gold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.ui_fortune_close), color = Color.White.copy(alpha = 0.6f))
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LunaColors.GlassFill),
        border = LunaColors.GlassBorder,
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                stringResource(R.string.ui_fortune_bc_heading),
                fontFamily = LunaEditorialFont,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = LunaColors.Gold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                stringResource(R.string.ui_fortune_bc_subtitle),
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.72f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))

            // Modern interactive Date selector tile
            Text(stringResource(R.string.ui_fortune_bc_date), color = LunaColors.Gold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(1.dp, LunaColors.Gold.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .clickable { showDatePicker = true }
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = String.format(
                        java.util.Locale.US,
                        "%02d / %02d / %04d",
                        selectedDate.dayOfMonth,
                        selectedDate.monthNumber,
                        selectedDate.year
                    ),
                    fontFamily = LunaEditorialFont,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Modern interactive Time selector tile
            Text(stringResource(R.string.ui_fortune_bc_time), color = LunaColors.Gold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                    .clickable { showTimePicker = true }
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = selectedTime?.let {
                        String.format(java.util.Locale.US, "%02d:%02d", it.hour, it.minute)
                    } ?: "--:--",
                    fontFamily = LunaEditorialFont,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selectedTime != null) Color.White else Color.White.copy(alpha = 0.45f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(stringResource(R.string.ui_fortune_bc_place), color = LunaColors.Gold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = place,
                onValueChange = { place = it },
                singleLine = true,
                label = { Text(stringResource(R.string.ui_fortune_bc_city)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color.White.copy(alpha = 0.05f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.05f)
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            LunaPrimaryButton(
                text = stringResource(R.string.ui_fortune_bc_reveal),
                onClick = { onSubmit(selectedDate, selectedTime, place) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun BirthChartResult(birthChart: BirthChartData) {
    Card(
        modifier = Modifier.fillMaxWidth()
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(listOf(LunaColors.Gold, LunaColors.MysticPurple, LunaColors.Gold)),
                shape = RoundedCornerShape(24.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = LunaColors.GlassFill),
        border = LunaColors.GlassBorder,
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                stringResource(R.string.ui_fortune_bc_big3),
                fontFamily = LunaEditorialFont,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = LunaColors.Gold
            )
            Spacer(modifier = Modifier.height(18.dp))
            NatalChartWheel(
                sunSignIndex = birthChart.sunSign.ordinal,
                moonSignIndex = birthChart.moonSign.ordinal,
                risingSignIndex = birthChart.risingSign.ordinal,
                size = 220.dp
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                BigThreeItem(stringResource(R.string.ui_fortune_bc_sun), birthChart.sunSign.symbol + " " + birthChart.sunSign.displayName)
                BigThreeItem(stringResource(R.string.ui_fortune_bc_moon), birthChart.moonSign.symbol + " " + birthChart.moonSign.displayName)
                BigThreeItem(stringResource(R.string.ui_fortune_bc_rising), birthChart.risingSign.symbol + " " + birthChart.risingSign.displayName)
            }
        }
    }
    
    Spacer(modifier = Modifier.height(16.dp))
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LunaColors.GlassFill),
        border = LunaColors.GlassBorder,
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(stringResource(R.string.ui_fortune_bc_planets), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = LunaColors.Gold)
            Spacer(modifier = Modifier.height(12.dp))
            PlanetRow(stringResource(R.string.ui_fortune_bc_mercury), birthChart.mercurySign.symbol + " " + birthChart.mercurySign.displayName)
            PlanetRow(stringResource(R.string.ui_fortune_bc_venus), birthChart.venusSign.symbol + " " + birthChart.venusSign.displayName)
            PlanetRow(stringResource(R.string.ui_fortune_bc_mars), birthChart.marsSign.symbol + " " + birthChart.marsSign.displayName)
        }
    }
    
    Spacer(modifier = Modifier.height(16.dp))
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LunaColors.GlassFill),
        border = LunaColors.GlassBorder,
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(stringResource(R.string.ui_fortune_bc_additional), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = LunaColors.Gold)
            Spacer(modifier = Modifier.height(12.dp))
            InfoRow(stringResource(R.string.ui_fortune_bc_life_path), birthChart.numerologyLifePath.toString())
            InfoRow(stringResource(R.string.ui_fortune_bc_chinese), birthChart.chineseZodiac)
            InfoRow(stringResource(R.string.ui_fortune_bc_birth_card), birthChart.birthCard)
        }
    }
    
    Spacer(modifier = Modifier.height(16.dp))
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LunaColors.GlassFill),
        border = LunaColors.GlassBorder,
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(stringResource(R.string.ui_fortune_bc_personality), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = LunaColors.Gold)
            Spacer(modifier = Modifier.height(12.dp))
            Text(birthChart.personality, fontSize = 14.sp, color = Color.White.copy(alpha = 0.9f), lineHeight = 22.sp)
        }
    }
    
    Spacer(modifier = Modifier.height(16.dp))
    
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = LunaColors.GlassFill),
        border = LunaColors.GlassBorder,
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.ui_fortune_lbl_strengths), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = LunaColors.Gold)
                Spacer(modifier = Modifier.height(8.dp))
                birthChart.strengths.forEach { Text("• $it", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f)) }
            }
        }
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = LunaColors.GlassFill),
        border = LunaColors.GlassBorder,
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.ui_fortune_bc_growth), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = LunaColors.Gold)
                Spacer(modifier = Modifier.height(8.dp))
                birthChart.challenges.forEach { Text("• $it", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f)) }
            }
        }
    }
}

@Composable
private fun BigThreeItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
private fun PlanetRow(planet: String, sign: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(planet, fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f))
        Text(sign, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = LunaColors.Gold)
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = LunaColors.Gold)
    }
}
