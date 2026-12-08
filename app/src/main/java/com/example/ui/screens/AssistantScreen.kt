package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage
import com.example.ui.InnerSpaceUiState
import com.example.ui.InnerSpaceViewModel
import com.example.ui.components.SpaceCard

@Composable
fun AssistantScreen(
  state: InnerSpaceUiState,
  viewModel: InnerSpaceViewModel,
  modifier: Modifier = Modifier,
) {
  var queryText by remember { mutableStateOf("") }

  Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
    // Honest Mode Banner
    SpaceCard {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Free-First Assistant", style = MaterialTheme.typography.titleLarge)
          Text(
            "Local Rule-Based Engine • Offline • No Paid API Required",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        IconButton(
          onClick = { viewModel.clearAssistantChat() },
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear assistant chat")
        }
      }
      Spacer(Modifier.height(8.dp))
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        AppLanguage.entries.forEach { lang ->
          FilterChip(
            selected = state.prefs.language == lang,
            onClick = { viewModel.setLanguage(lang) },
            label = { Text(lang.nativeLabel) },
          )
        }
      }
      Spacer(Modifier.height(6.dp))
      val suggestions =
        when (state.prefs.language) {
          AppLanguage.ROMAN_URDU ->
            listOf("mere tasks dikhao", "task banao Study chapter 3", "yaad dilao 20 min baad paani", "aaj ka schedule suggest karo", "mere goals dikhao")
          AppLanguage.URDU ->
            listOf("میرے ٹاسکس دکھاؤ", "ٹاسک مطالعہ مکمل کرنا", "یاد دلاؤ 20 منٹ بعد پانی", "آج کا شیڈول بناؤ", "میرے مقاصد دکھاؤ")
          AppLanguage.HINDI ->
            listOf("show my tasks", "add task गणित रिवीजन", "remind me in 20 minutes to stretch", "suggest schedule", "show goals")
          AppLanguage.ENGLISH ->
            listOf("show my tasks", "add task Plan tomorrow", "remind me in 20 minutes to drink water", "search diary", "suggest schedule", "show goals")
        }
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        suggestions.forEach { cmd ->
          AssistChip(onClick = { viewModel.sendAssistantQuery(cmd) }, label = { Text(cmd) })
        }
      }
    }

    Spacer(Modifier.height(10.dp))

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (state.data.assistantMessages.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Ask in English, Urdu (اردو), Hindi (हिन्दी), or Roman Urdu. Tap any quick command above or type your own (e.g. 'add task Read 15 pages'). Responses use deterministic local rules — never fake AI.",
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.padding(14.dp),
            )
          }
        }
      } else {
        items(state.data.assistantMessages, key = { it.id }) { msg ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start,
          ) {
            Surface(
              shape = RoundedCornerShape(18.dp),
              color =
                if (msg.isUser) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
              tonalElevation = 2.dp,
              modifier = Modifier.widthIn(max = 320.dp),
            ) {
              Text(
                text = msg.text,
                style = MaterialTheme.typography.bodyMedium,
                color =
                  if (msg.isUser) MaterialTheme.colorScheme.onPrimaryContainer
                  else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(12.dp),
              )
            }
          }
        }
      }
    }

    Spacer(Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedTextField(
        value = queryText,
        onValueChange = { queryText = it },
        label = { Text("Command or question (EN / اردو / हिन्दी / Roman Urdu)") },
        singleLine = true,
        modifier = Modifier.weight(1f).testTag("assistant_input"),
      )
      FilledIconButton(
        onClick = {
          if (queryText.isNotBlank()) {
            viewModel.sendAssistantQuery(queryText)
            queryText = ""
          }
        },
        modifier = Modifier.size(52.dp).testTag("assistant_send"),
      ) {
        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send to local assistant")
      }
    }
  }
}
