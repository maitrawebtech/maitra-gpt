package com.maitra.maitragpt.ui.chat

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.maitra.maitragpt.database.ChatMessage
import com.maitra.maitragpt.database.MessageRole
import com.maitra.maitragpt.ui.components.drawCyberGrid
import com.maitra.maitragpt.ui.theme.*
import androidx.hilt.navigation.compose.hiltViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ChatScreen(onBack: () -> Unit, viewModel: ChatViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val sdf = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    LaunchedEffect(state.messages.size, state.streamingText) {
        if (state.messages.isNotEmpty()) listState.animateScrollToItem(
            maxOf(0, state.messages.size - 1))
    }

    Box(modifier = Modifier.fillMaxSize().background(DeepVoid)) {
        Canvas(modifier = Modifier.fillMaxSize()) { drawCyberGrid() }

        Column(modifier = Modifier.fillMaxSize()) {

            // ── Header ────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(DarkCard, DeepVoid.copy(0f))))
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = NeonBlue)
                    }
                    // Avatar
                    Box(
                        modifier = Modifier.size(40.dp)
                            .background(Brush.linearGradient(listOf(NeonBlue, NeonPurple)), CircleShape)
                            .border(1.5.dp, NeonCyan.copy(0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Psychology, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("MaitraGPT", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(Modifier.size(6.dp).background(AccentGreen, CircleShape))
                            Text("Online • Hinglish Mode", fontSize = 11.sp, color = AccentGreen)
                        }
                    }
                    IconButton(onClick = { viewModel.clearChat() }) {
                        Icon(Icons.Filled.DeleteSweep, null, tint = TextMuted)
                    }
                }
            }

            // ── Messages ──────────────────────────────────────────
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (state.messages.isEmpty()) {
                    item { EmptyStateHint() }
                }

                items(state.messages, key = { it.id }) { msg ->
                    AnimatedChatBubble(msg, sdf.format(Date(msg.timestamp)))
                }

                if (state.streamingText.isNotBlank()) {
                    item { StreamingBubble(state.streamingText) }
                }
                if (state.isLoading && state.streamingText.isBlank()) {
                    item { ThinkingBubble() }
                }
            }

            // ── Input Bar ────────────────────────────────────────
            ChatInput(
                text = state.inputText,
                isListening = state.isListening,
                isSpeaking = state.isSpeaking,
                onTextChange = viewModel::updateInput,
                onSend = { viewModel.sendMessage(state.inputText) },
                onMicToggle = { if (state.isListening) viewModel.stopVoiceInput() else viewModel.startVoiceInput() },
                onStopSpeak = viewModel::stopSpeaking
            )
        }
    }
}

@Composable
fun EmptyStateHint() {
    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 64.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier.size(80.dp)
                    .background(NeonBlue.copy(0.08f), CircleShape)
                    .border(1.dp, NeonBlue.copy(0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Psychology, null, tint = NeonBlue.copy(0.6f), modifier = Modifier.size(40.dp))
            }
            Text("Namaste Ishan! 👋", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
            Text("Kuch bhi pucho ya bolo,\nmain hoon na!", fontSize = 13.sp, color = TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            // Hint chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("YouTube kholo", "Mausam kya hai?").forEach { hint ->
                    Text(hint, modifier = Modifier
                        .background(NeonBlue.copy(0.1f), RoundedCornerShape(20.dp))
                        .border(1.dp, NeonBlue.copy(0.2f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 11.sp, color = NeonBlue)
                }
            }
        }
    }
}

@Composable
fun AnimatedChatBubble(msg: ChatMessage, timeStr: String) {
    val isUser = msg.role == MessageRole.USER
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier.size(30.dp)
                    .background(Brush.linearGradient(listOf(NeonBlue, NeonPurple)), CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Psychology, null, tint = Color.White, modifier = Modifier.size(17.dp)) }
            Spacer(Modifier.width(8.dp))
        }
        Column(
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 290.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(
                        brush = if (isUser)
                            Brush.linearGradient(listOf(NeonBlue.copy(0.28f), ElectricViolet.copy(0.18f)))
                        else Brush.linearGradient(listOf(CardSurface, DarkCard)),
                        shape = RoundedCornerShape(
                            topStart = if (isUser) 20.dp else 4.dp,
                            topEnd = if (isUser) 4.dp else 20.dp,
                            bottomStart = 20.dp, bottomEnd = 20.dp
                        )
                    )
                    .border(
                        1.dp,
                        if (isUser) NeonBlue.copy(0.3f) else CardBorder,
                        RoundedCornerShape(
                            topStart = if (isUser) 20.dp else 4.dp,
                            topEnd = if (isUser) 4.dp else 20.dp,
                            bottomStart = 20.dp, bottomEnd = 20.dp
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(msg.content, color = TextPrimary, fontSize = 14.sp, lineHeight = 21.sp)
            }
            Text(timeStr, fontSize = 9.sp, color = TextMuted, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
        }
        if (isUser) Spacer(Modifier.width(4.dp))
    }
}

@Composable
fun StreamingBubble(text: String) {
    val blink by rememberInfiniteTransition(label = "blink").animateFloat(0f, 1f,
        infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "b")
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start, verticalAlignment = Alignment.Bottom) {
        Box(modifier = Modifier.size(30.dp).background(Brush.linearGradient(listOf(NeonBlue, NeonPurple)), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Psychology, null, tint = Color.White, modifier = Modifier.size(17.dp))
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier.widthIn(max = 290.dp)
                .background(Brush.linearGradient(listOf(CardSurface, DarkCard)),
                    RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp))
                .border(1.dp, CardBorder, RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text("$text${if (blink > 0.5f) "▌" else " "}", color = TextPrimary, fontSize = 14.sp, lineHeight = 21.sp)
        }
    }
}

@Composable
fun ThinkingBubble() {
    val t = rememberInfiniteTransition(label = "think")
    val a1 by t.animateFloat(0.3f, 1f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "a1")
    val a2 by t.animateFloat(0.3f, 1f, infiniteRepeatable(tween(500, delayMillis = 160), RepeatMode.Reverse), label = "a2")
    val a3 by t.animateFloat(0.3f, 1f, infiniteRepeatable(tween(500, delayMillis = 320), RepeatMode.Reverse), label = "a3")
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start, verticalAlignment = Alignment.Bottom) {
        Box(modifier = Modifier.size(30.dp).background(Brush.linearGradient(listOf(NeonBlue, NeonPurple)), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Psychology, null, tint = Color.White, modifier = Modifier.size(17.dp))
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .background(CardSurface, RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp))
                .border(1.dp, CardBorder, RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp))
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).background(NeonBlue.copy(a1), CircleShape))
                Box(Modifier.size(7.dp).background(NeonBlue.copy(a2), CircleShape))
                Box(Modifier.size(7.dp).background(NeonBlue.copy(a3), CircleShape))
            }
        }
    }
}

@Composable
fun ChatInput(
    text: String,
    isListening: Boolean,
    isSpeaking: Boolean,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    onMicToggle: () -> Unit,
    onStopSpeak: () -> Unit
) {
    val micScale by rememberInfiniteTransition(label = "mic").animateFloat(1f, 1.18f,
        infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "ms")

    Surface(
        color = DarkCard,
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(if (isListening) "Sun raha hoon Ishan..." else "Kuch bhi pucho...",
                        color = TextMuted, fontSize = 13.sp)
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonBlue.copy(0.5f),
                    unfocusedBorderColor = CardBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = NeonBlue,
                    focusedContainerColor = DeepVoid,
                    unfocusedContainerColor = DeepVoid
                ),
                shape = RoundedCornerShape(22.dp),
                maxLines = 4,
                textStyle = LocalTextStyle.current.copy(fontSize = 14.sp, color = TextPrimary)
            )

            // Mic
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .scale(if (isListening) micScale else 1f)
                    .background(
                        if (isListening) Brush.radialGradient(listOf(AccentRed, AccentRed.copy(0.7f)))
                        else Brush.radialGradient(listOf(NeonPurple, ElectricViolet)),
                        CircleShape
                    )
                    .clickable(onClick = onMicToggle),
                contentAlignment = Alignment.Center
            ) {
                Icon(if (isListening) Icons.Filled.MicOff else Icons.Filled.Mic, null,
                    tint = Color.White, modifier = Modifier.size(22.dp))
            }

            // Send / Stop
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        if (isSpeaking) Brush.radialGradient(listOf(AccentGreen, AccentGreen.copy(0.8f)))
                        else Brush.radialGradient(listOf(NeonBlue, NeonCyan.copy(0.9f))),
                        CircleShape
                    )
                    .clickable { if (isSpeaking) onStopSpeak() else onSend() },
                contentAlignment = Alignment.Center
            ) {
                Icon(if (isSpeaking) Icons.Filled.VolumeOff else Icons.AutoMirrored.Filled.Send,
                    null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
        }
    }
}
