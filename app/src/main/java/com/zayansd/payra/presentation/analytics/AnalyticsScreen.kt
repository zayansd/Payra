package com.zayansd.payra.presentation.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zayansd.payra.R
import com.zayansd.payra.domain.analytics.model.AnalyticsData
import com.zayansd.payra.domain.analytics.model.CategorySlice
import com.zayansd.payra.domain.analytics.model.WeeklyPoint
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AnalyticsScreen(state: AnalyticsUiState) {
    Scaffold { padding ->
        when {
            state.isLoading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            state.errorMessage != null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) { Text(state.errorMessage, color = MaterialTheme.colorScheme.error) }

            state.data != null -> AnalyticsContent(
                data = state.data,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            )
        }
    }
}

@Composable
private fun AnalyticsContent(data: AnalyticsData, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(
                text = stringResource(R.string.analytics_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        item {
            Text(
                text = data.monthLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2F91))
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(data.aiInsightTitle, color = Color(0xFFB7D4FF), fontWeight = FontWeight.Bold)
                    Text(data.aiInsightBody, color = Color.White)
                }
            }
        }
        item { HealthScoreCard(data.healthScore) }
        item { WeeklyBarChart(data.weeklyFlow) }
        item { DistributionChart(data.distribution) }
        item {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF101827))) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(stringResource(R.string.analytics_predictive_title), color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(stringResource(R.string.analytics_predictive_subtitle), color = Color(0xFFD2D6DB))
                    }
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE9FE))) {
                        Text(
                            stringResource(R.string.analytics_upgrade),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            color = Color(0xFF4C1D95)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthScoreCard(score: Int) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF73F0DA))) {
        Column(Modifier.padding(14.dp)) {
            Text(stringResource(R.string.analytics_health_score), fontWeight = FontWeight.Bold)
            Text("$score / 100", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Canvas(modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)) {
                drawLine(Color(0x66000000), Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 10f, StrokeCap.Round)
                drawLine(Color(0xFF13666B), Offset(0f, size.height / 2), Offset(size.width * (score / 100f), size.height / 2), 10f, StrokeCap.Round)
            }
        }
    }
}

@Composable
private fun WeeklyBarChart(points: List<WeeklyPoint>) {
    Card(shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text(stringResource(R.string.analytics_weekly_flow), fontWeight = FontWeight.SemiBold)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(top = 8.dp)
            ) {
                val max = (points.maxOfOrNull { it.value } ?: 1f).coerceAtLeast(1f)
                val barWidth = size.width / (points.size * 1.8f)
                points.forEachIndexed { index, p ->
                    val x = index * (barWidth * 1.8f) + barWidth
                    val h = (p.value / max) * (size.height - 20f)
                    drawRoundRect(
                        color = if (index == 2) Color(0xFF1E2F91) else Color(0xFFE5E7EB),
                        topLeft = Offset(x, size.height - h),
                        size = Size(barWidth, h),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                points.forEach { Text(it.label, style = MaterialTheme.typography.labelSmall) }
            }
        }
    }
}

@Composable
private fun DistributionChart(slices: List<CategorySlice>) {
    Card(shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.analytics_distribution), fontWeight = FontWeight.SemiBold)
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                Canvas(modifier = Modifier.height(140.dp).fillMaxWidth(0.45f)) {
                    val colors = listOf(Color(0xFF1E2F91), Color(0xFF0F8A73), Color(0xFFB42318))
                    var start = -90f
                    slices.forEachIndexed { idx, s ->
                        val sweep = 360f * s.share
                        drawArc(
                            color = colors[idx % colors.size],
                            startAngle = start,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(width = 28f, cap = StrokeCap.Butt)
                        )
                        start += sweep
                    }
                }
            }
            slices.forEach { slice ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(slice.category)
                    Text(NumberFormat.getCurrencyInstance(Locale.getDefault()).format(slice.amount), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
