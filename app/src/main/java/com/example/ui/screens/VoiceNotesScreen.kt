package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.audio.RecordingStatus
import com.example.data.local.VoiceNote
import com.example.ui.InnerSpaceUiState
import com.example.ui.InnerSpaceViewModel
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.SpaceCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VoiceNotesScreen(
  state: InnerSpaceUiState,
  viewModel: InnerSpaceViewModel,
) {
  val context = LocalContext.current
  var hasMicPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
        PackageManager.PERMISSION_GRANTED
    )
  }
  val micPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasMicPermission = granted
      if (granted) viewModel.startRecording()
      else viewModel.showMessage("Microphone permission is needed to record voice notes.")
    }

  var pendingTranscript by remember { mutableStateOf("") }
  var noteTitleInput by remember { mutableStateOf("") }
  var renamingNote by remember { mutableStateOf<VoiceNote?>(null) }
  var dictatingForNote by remember { mutableStateOf<VoiceNote?>(null) }

  val speechLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
      if (res.resultCode == Activity.RESULT_OK) {
        val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
        if (spoken.isNotBlank()) {
          val target = dictatingForNote
          if (target != null) {
            viewModel.updateVoiceTranscript(target, spoken)
            dictatingForNote = null
          } else {
            pendingTranscript = spoken
          }
        }
      }
    }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      SpaceCard {
        Text("Voice Notes Recorder", style = MaterialTheme.typography.titleLarge)
        Text(
          "Local .m4a audio stored privately on your device",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
          value = noteTitleInput,
          onValueChange = { noteTitleInput = it },
          label = { Text("Recording title (optional)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))

        val recSecs = state.recordingSeconds
        val timeDisplay = "%02d:%02d".format(recSecs / 60, recSecs % 60)
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = when (state.recordingStatus) {
              RecordingStatus.IDLE -> "Ready • 00:00"
              RecordingStatus.RECORDING -> "Recording • $timeDisplay"
              RecordingStatus.PAUSED -> "Paused • $timeDisplay"
            },
            style = MaterialTheme.typography.titleMedium,
            color = if (state.recordingStatus == RecordingStatus.RECORDING) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            when (state.recordingStatus) {
              RecordingStatus.IDLE -> {
                Button(
                  onClick = {
                    if (hasMicPermission) viewModel.startRecording()
                    else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                  },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("voice_start_button"),
                ) {
                  Icon(Icons.Filled.Mic, contentDescription = "Start recording")
                  Spacer(Modifier.width(6.dp))
                  Text("Record")
                }
              }
              RecordingStatus.RECORDING -> {
                FilledTonalButton(
                  onClick = { viewModel.pauseRecording() },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("voice_pause_button"),
                ) {
                  Icon(Icons.Filled.Pause, contentDescription = "Pause recording")
                  Spacer(Modifier.width(4.dp))
                  Text("Pause")
                }
                Button(
                  onClick = {
                    viewModel.stopAndSaveRecording(noteTitleInput, pendingTranscript)
                    noteTitleInput = ""
                    pendingTranscript = ""
                  },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("voice_stop_button"),
                ) {
                  Icon(Icons.Filled.Stop, contentDescription = "Stop and save")
                  Spacer(Modifier.width(4.dp))
                  Text("Save")
                }
              }
              RecordingStatus.PAUSED -> {
                FilledTonalButton(
                  onClick = { viewModel.resumeRecording() },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("voice_resume_button"),
                ) {
                  Icon(Icons.Filled.PlayArrow, contentDescription = "Resume recording")
                  Spacer(Modifier.width(4.dp))
                  Text("Resume")
                }
                Button(
                  onClick = {
                    viewModel.stopAndSaveRecording(noteTitleInput, pendingTranscript)
                    noteTitleInput = ""
                    pendingTranscript = ""
                  },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(Icons.Filled.Stop, contentDescription = "Stop and save")
                  Spacer(Modifier.width(4.dp))
                  Text("Save")
                }
              }
            }
          }
        }

        Spacer(Modifier.height(10.dp))
        // Honest Speech-to-Text Availability Check
        if (state.isSpeechSupported) {
          OutlinedButton(
            onClick = {
              dictatingForNote = null
              val intent =
                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                  putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                  putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to transcribe into note")
                }
              runCatching { speechLauncher.launch(intent) }
                .onFailure { viewModel.showMessage("Device speech recognizer could not be launched.") }
            },
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.Filled.RecordVoiceOver, contentDescription = "Speech to text")
            Spacer(Modifier.width(8.dp))
            Text("Dictate Speech-to-Text (Device Service)")
          }
          if (pendingTranscript.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text("Dictated text: $pendingTranscript", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
          }
        } else {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Speech-to-Text is not available on this device/ROM (SpeechRecognizer service missing). Audio recording and playback still work 100% offline.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(10.dp),
            )
          }
        }
      }
    }

    if (state.data.voiceNotes.isEmpty()) {
      item {
        EmptyStateBanner(
          icon = Icons.Filled.GraphicEq,
          title = "No voice notes yet",
          hint = "Record thoughts, reminders, or ideas using your device microphone.",
        )
      }
    } else {
      items(state.data.voiceNotes, key = { it.id }) { note ->
        val isPlaying = state.playingVoiceId == note.id
        val dateStr = SimpleDateFormat("MMM d, hh:mm a", Locale.US).format(Date(note.createdAt))
        val durSecs = (note.durationMs / 1000L).toInt()
        SpaceCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            IconButton(
              onClick = { viewModel.togglePlayVoiceNote(note) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("voice_play_${note.id}"),
            ) {
              Icon(
                if (isPlaying) Icons.Filled.StopCircle else Icons.Filled.PlayCircle,
                contentDescription = if (isPlaying) "Stop playback" else "Play voice note",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp),
              )
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
              Text(note.title, style = MaterialTheme.typography.titleMedium)
              Text(
                "$dateStr • %02d:%02d".format(durSecs / 60, durSecs % 60),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              if (note.transcript.isNotBlank()) {
                Text("Transcript: ${note.transcript}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
              }
            }
            Row {
              if (state.isSpeechSupported) {
                IconButton(onClick = {
                  dictatingForNote = note
                  val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                  }
                  runCatching { speechLauncher.launch(intent) }
                }) {
                  Icon(Icons.Filled.Subtitles, contentDescription = "Add speech transcript")
                }
              }
              IconButton(onClick = { renamingNote = note }) {
                Icon(Icons.Filled.DriveFileRenameOutline, contentDescription = "Rename voice note")
              }
              IconButton(onClick = { viewModel.deleteVoiceNote(note) }) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete voice note")
              }
            }
          }
          if (isPlaying) {
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(progress = { state.playbackProgressFraction }, modifier = Modifier.fillMaxWidth())
          }
        }
      }
    }
  }

  renamingNote?.let { note ->
    var newName by remember(note.id) { mutableStateOf(note.title) }
    AlertDialog(
      onDismissRequest = { renamingNote = null },
      title = { Text("Rename Voice Note") },
      text = {
        OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Title") }, singleLine = true)
      },
      confirmButton = {
        Button(onClick = {
          viewModel.renameVoiceNote(note, newName)
          renamingNote = null
        }) { Text("Rename") }
      },
      dismissButton = { TextButton(onClick = { renamingNote = null }) { Text("Cancel") } },
    )
  }
}
