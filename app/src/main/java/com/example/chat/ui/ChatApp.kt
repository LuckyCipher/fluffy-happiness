@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.chat.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.chat.db.MessageEntity

@Composable
fun ChatApp() {
    val vm: ChatViewModel = viewModel()
    val state by vm.state.collectAsState()
    val history by vm.history.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("OpenAI Compose Chat K2", fontWeight = FontWeight.SemiBold) },
                actions = { TextButton(onClick = { vm.clearHistory() }) { Text("Clear") } }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp)
        ) {
            OutlinedTextField(
                value = state.apiKey,
                onValueChange = vm::setApiKey,
                label = { Text("OpenAI API Key") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            // 👇 Now this composable is a Column child and can use weight internally
            MessagesList(history)

            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = state.input,
                    onValueChange = vm::setInput,
                    label = { Text("Message") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    enabled = state.apiKey.isNotBlank() && state.input.isNotBlank() && !state.isSending,
                    onClick = vm::send
                ) { Text(if (state.isSending) "Sending..." else "Send") }
            }

            state.error?.let {
                Spacer(Modifier.height(8.dp))
                Text("Error: $it", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

/** Make this a ColumnScope extension so weight() is legal inside it */
@Composable
private fun ColumnScope.MessagesList(history: List<MessageEntity>) {
    LazyColumn(
        modifier = Modifier
            .weight(1f)     // ✅ valid now (we're in ColumnScope)
            .fillMaxWidth()
    ) {
        items(history) { m ->
            MessageBubble(role = m.role, text = m.text)
            Spacer(Modifier.height(6.dp))
        }
    }
}
