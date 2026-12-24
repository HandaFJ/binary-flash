package com.example.binaryflash.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.example.binaryflash.model.RoundResult

@Composable
fun ResultScreen(r: RoundResult, newBest: Boolean, onRetry: () -> Unit, onBack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        LazyColumn(Modifier.weight(1f)) {
            item {
                Surface(
                    color = if (r.isCorrect) colors.primaryContainer else colors.errorContainer,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        if (r.isCorrect) "○ 正解" else "× 不正解",
                        Modifier.padding(16.dp), style = MaterialTheme.typography.headlineMedium
                    )
                }
                Text("あなたの回答: ${r.userAnswer ?: "-"}")
                Text("正解: ${r.round.decimalSum}（2進数 ${r.round.binarySum}）")
                Text("回答タイム: ${formatMs(r.elapsedAnswerMs)}")
                Text(if (newBest) "自己ベスト更新！" else "自己ベスト更新なし")
                HorizontalDivider(Modifier.padding(vertical = 12.dp))
            }
            itemsIndexed(r.round.numbers) { i, bin ->
                val terms = bin.mapIndexed { pos, c -> if (c == '1') 1 shl (bin.lastIndex - pos) else 0 }
                Text(
                    "${i + 1}. $bin → ${terms.joinToString(" + ")} = ${r.round.values[i]}",
                    Modifier.padding(vertical = 4.dp), fontFamily = FontFamily.Monospace
                )
            }
        }
        Button(onRetry, Modifier.fillMaxWidth()) { Text("もう一度") }
        OutlinedButton(onBack, Modifier.fillMaxWidth()) { Text("設定へ戻る") }
    }
}
