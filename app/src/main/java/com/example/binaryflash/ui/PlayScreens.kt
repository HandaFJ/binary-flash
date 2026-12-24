package com.example.binaryflash.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.binaryflash.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
private fun PlayFrame(title: String, onAbort: () -> Unit, content: @Composable BoxScope.() -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(title, Modifier.weight(1f))
            OutlinedButton(onAbort) { Text("中断") }
        }
        Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center, content = content)
    }
}

@Composable
fun CountdownScreen(onAbort: () -> Unit, onDone: () -> Unit) {
    var number by remember { mutableIntStateOf(3) }
    val progress = remember { Animatable(0f) }
    val color = MaterialTheme.colorScheme.tertiary
    LaunchedEffect(Unit) {
        for (n in 3 downTo 1) {
            number = n
            progress.snapTo(0f)
            launch { progress.animateTo(1f, tween(500, easing = LinearEasing)) }
            delay(500) // 端末のアニメーション無効設定でも時間を保つ
        }
        onDone()
    }
    PlayFrame("準備", onAbort) {
        val track = MaterialTheme.colorScheme.surfaceVariant
        // 円の大きさは固定し、上から時計回りにバーを進める
        Canvas(Modifier.size(220.dp).padding(6.dp)) {
            val stroke = Stroke(10.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawCircle(track, style = stroke)
            drawArc(color, -90f, 360f * progress.value, useCenter = false, style = stroke)
        }
        Text("$number", style = MaterialTheme.typography.titleLarge, color = color)
    }
}

@Composable
fun FlashingScreen(
    round: FlashRound, s: GameSettings, onAbort: () -> Unit,
    onShow: () -> Unit, onDone: () -> Unit,
) {
    var index by remember { mutableIntStateOf(0) }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(round) {
        round.numbers.indices.forEach { i ->
            index = i
            visible = true
            onShow()
            delay(s.displayMs)
            visible = false
            delay(s.blankMs)
        }
        onDone()
    }
    PlayFrame("${index + 1} / ${round.numbers.size}", onAbort) {
        BoxWithConstraints(Modifier.fillMaxWidth(), Alignment.Center) {
            // 8bitでも折り返さないサイズにする
            val fontSize = with(LocalDensity.current) { minOf(maxWidth / (s.bits * 0.7f), 120.dp).toSp() }
            if (visible) Text(
                round.numbers[index], fontSize = fontSize, softWrap = false,
                fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
fun AnsweringScreen(maxDigits: Int, onKey: () -> Unit, onSubmit: (Int) -> Unit) {
    var input by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("合計を10進数で入力")
        Box(Modifier.weight(1f), Alignment.Center) {
            Text(input.ifEmpty { "?" }, style = MaterialTheme.typography.displayLarge)
        }
        listOf("123", "456", "789").map { row -> row.map { "$it" } }
            .plus(listOf(listOf("C", "0", "⌫")))
            .forEach { row ->
                Row(Modifier.padding(bottom = 8.dp), Arrangement.spacedBy(8.dp)) {
                    row.forEach { key ->
                        FilledTonalButton(
                            onClick = {
                                onKey()
                                input = when (key) {
                                    "C" -> ""
                                    "⌫" -> input.dropLast(1)
                                    else -> if (input == "0") key
                                    else if (input.length < maxDigits) input + key else input
                                }
                            },
                            modifier = Modifier.weight(1f).height(60.dp)
                        ) { Text(key, style = MaterialTheme.typography.headlineSmall) }
                    }
                }
            }
        Button(
            onClick = { input.toIntOrNull()?.let(onSubmit) },
            enabled = input.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) { Text("確定") }
    }
}