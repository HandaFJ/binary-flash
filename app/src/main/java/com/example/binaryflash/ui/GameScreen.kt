package com.example.binaryflash.ui

import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.binaryflash.audio.TonePlayer
import com.example.binaryflash.haptic.Haptics
import com.example.binaryflash.model.*
import com.example.binaryflash.storage.StatsStore

@Composable
fun GameScreen() {
    val context = LocalContext.current
    val view = LocalView.current
    val store = remember { StatsStore(context) }
    val tone = remember { TonePlayer() }
    val haptics = remember(view) { Haptics(view) }

    var phase by remember { mutableStateOf(GamePhase.READY) }
    var settings by remember { mutableStateOf(GameSettings()) }
    var round by remember { mutableStateOf<FlashRound?>(null) }
    var result by remember { mutableStateOf<RoundResult?>(null) }
    var newBest by remember { mutableStateOf(false) }
    var answerStart by remember { mutableLongStateOf(0L) }

    val activity = context.findActivity() as? ComponentActivity
    DisposableEffect(activity) {
        // バックグラウンド移行時は出題を中断
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP &&
                (phase == GamePhase.COUNTDOWN || phase == GamePhase.FLASHING)
            ) phase = GamePhase.READY
        }
        activity?.lifecycle?.addObserver(observer)
        onDispose {
            activity?.lifecycle?.removeObserver(observer)
            tone.release()
        }
    }
    KeepScreenOn(phase != GamePhase.READY && phase != GamePhase.RESULT)
    BackHandler(phase != GamePhase.READY) { phase = GamePhase.READY }

    fun start() {
        round = RoundGenerator.generate(settings)
        result = null
        phase = GamePhase.COUNTDOWN
    }

    fun submit(answer: Int) {
        val r = round ?: return
        if (phase != GamePhase.ANSWERING) return // 二重確定防止
        val ms = SystemClock.elapsedRealtime() - answerStart
        val correct = answer == r.decimalSum
        newBest = store.record(settings.key, correct, ms)
        result = RoundResult(r, answer, correct, ms, settings)
        haptics.result(settings.hapticEnabled, correct)
        phase = GamePhase.RESULT
    }

    val abort = { phase = GamePhase.READY }
    when (phase) {
        GamePhase.READY -> ReadyScreen(
            settings, store.load(settings.key), store.load(StatsStore.GLOBAL),
            onChange = { settings = it }, onStart = ::start
        )
        GamePhase.COUNTDOWN -> CountdownScreen(abort) { phase = GamePhase.FLASHING }
        GamePhase.FLASHING -> round?.let { r ->
            FlashingScreen(
                r, settings, abort,
                onShow = {
                    if (settings.soundEnabled) tone.beep()
                    haptics.tick(settings.hapticEnabled)
                },
                onDone = {
                    answerStart = SystemClock.elapsedRealtime()
                    phase = GamePhase.ANSWERING
                }
            )
        }
        GamePhase.ANSWERING -> AnsweringScreen(
            maxDigits = settings.maxSum.toString().length,
            onKey = { haptics.tick(settings.hapticEnabled) },
            onSubmit = ::submit
        )
        GamePhase.RESULT -> result?.let { ResultScreen(it, newBest, ::start, abort) }
    }
}
