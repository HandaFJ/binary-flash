package com.example.binaryflash.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.binaryflash.model.*
import kotlin.math.roundToInt

@Composable
fun ReadyScreen(
    s: GameSettings, stats: StatsSummary, total: StatsSummary,
    onChange: (GameSettings) -> Unit, onStart: () -> Unit,
) {
    var showCustom by remember { mutableStateOf(false) }

    if (!showCustom) {
        // メイン画面: 難易度はタップですぐ開始、カスタムは設定画面へ
        Column(
            Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "0101 1011 0110", color = MaterialTheme.colorScheme.outline,
                    fontFamily = FontFamily.Monospace, letterSpacing = 4.sp
                )
                Text("フラッシュ暗算", fontSize = 36.sp, fontWeight = FontWeight.Black)
                Text("BINARY", fontFamily = FontFamily.Monospace, letterSpacing = 12.sp)
            }
            Spacer(Modifier.height(32.dp))
            DifficultyPreset.entries.forEach { p ->
                OutlinedButton(
                    onClick = {
                        onChange(s.withPreset(p))
                        if (p == DifficultyPreset.CUSTOM) showCustom = true else onStart()
                    },
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface),
                ) { Text(p.label, style = MaterialTheme.typography.titleLarge) }
            }
        }
        return
    }

    BackHandler { showCustom = false }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            TextButton({ showCustom = false }) { Text("← 戻る") }
            Param("ビット数 ${s.bits}", s.bits, 2..8, 1) { onChange(s.copy(bits = it)) }
            Param("出題数 ${s.count}", s.count, 2..20, 1) { onChange(s.copy(count = it)) }
            Param("表示 ${s.displayMs} ms", s.displayMs.toInt(), 150..3000, 50) {
                onChange(s.copy(displayMs = it.toLong()))
            }
            Param("空白 ${s.blankMs} ms", s.blankMs.toInt(), 0..1500, 50) {
                onChange(s.copy(blankMs = it.toLong()))
            }
            Toggle("0を除外", s.excludeZero) { onChange(s.copy(excludeZero = it)) }
            Toggle("連続重複を防止", s.preventConsecutiveDuplicate) {
                onChange(s.copy(preventConsecutiveDuplicate = it))
            }
            Toggle("音", s.soundEnabled) { onChange(s.copy(soundEnabled = it)) }
            Toggle("振動", s.hapticEnabled) { onChange(s.copy(hapticEnabled = it)) }
            Text("この条件のベスト: ${stats.bestTimeMs?.let(::formatMs) ?: "記録なし"}")
            Text("連勝 ${stats.currentStreak}（最大 ${stats.maxStreak}）・正解 ${stats.totalCorrect}/${stats.totalAttempts}")
            Text("全体: 正解 ${total.totalCorrect}/${total.totalAttempts}・最大連勝 ${total.maxStreak}")
        }
        Button(onStart, Modifier.fillMaxWidth().height(56.dp)) { Text("スタート") }
    }
}

fun formatMs(ms: Long) = "%.3f秒（%d ms）".format(ms / 1000.0, ms)

@Composable
private fun Param(label: String, value: Int, range: IntRange, step: Int, onValue: (Int) -> Unit) {
    Text(label)
    Slider(
        value = value.toFloat(),
        onValueChange = { onValue(range.first + ((it - range.first) / step).roundToInt() * step) },
        valueRange = range.first.toFloat()..range.last.toFloat(),
        steps = (range.last - range.first) / step - 1,
    )
}

@Composable
private fun Toggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(checked, onChange)
    }
}