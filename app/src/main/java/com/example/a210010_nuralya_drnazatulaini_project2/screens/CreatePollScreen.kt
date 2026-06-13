package com.example.a210010_nuralya_drnazatulaini_project2.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.a210010_nuralya_drnazatulaini_project2.viewmodel.PollViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun CreatePollScreen(
    navController: NavController,
    viewModel: PollViewModel,
    onPollPublished: () -> Unit
) {
    var question by remember { mutableStateOf("") }
    var impactDetail by remember { mutableStateOf("") }
    val options = remember { mutableStateListOf("", "", "") }
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    // Voting deadline state (null = no deadline set)
    var deadlineMillis by remember { mutableStateOf<Long?>(null) }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    // Function to open date then time picker
    fun pickDeadline() {
        val now = Calendar.getInstance()

        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->

                TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        val cal = Calendar.getInstance()
                        cal.set(year, month, dayOfMonth, hour, minute, 0)
                        deadlineMillis = cal.timeInMillis
                    },
                    now.get(Calendar.HOUR_OF_DAY),
                    now.get(Calendar.MINUTE),
                    false
                ).show()
            },
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH),
            now.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        Text("PICKR", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("Civic Engagement & Consultation", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)

        Spacer(modifier = Modifier.height(24.dp))
        Text("LIVE PREVIEW", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Visibility, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Real-time Consultation Preview")
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(if (question.isBlank()) "Enter your proposal question" else question, fontWeight = FontWeight.Bold)

                if (impactDetail.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(impactDetail)
                }

                Spacer(modifier = Modifier.height(12.dp))
                options.forEach { option ->
                    if (option.isNotBlank()) {
                        Surface(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), shape = RoundedCornerShape(10.dp)) {
                            Text(option, modifier = Modifier.padding(10.dp))
                        }
                    }
                }

                // Show deadline in preview
                deadlineMillis?.let { millis ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Voting closes: ${dateFormatter.format(millis)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("PROPOSAL DETAILS", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text("Consultation Question") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(value = impactDetail, onValueChange = { impactDetail = it }, label = { Text("Impact Information") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                Spacer(modifier = Modifier.height(16.dp))

                Text("OPTIONS", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                options.forEachIndexed { index, text ->
                    OutlinedTextField(
                        value = text,
                        onValueChange = { options[index] = it },
                        label = { Text("Option ${index + 1}") },
                        leadingIcon = { Icon(Icons.Default.CheckCircle, null) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("VOTING DEADLINE (Optional)", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { pickDeadline() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = deadlineMillis?.let { dateFormatter.format(it) }
                            ?: "Set voting deadline"
                    )
                }

                if (deadlineMillis != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(onClick = { deadlineMillis = null }) {
                        Text("Remove deadline")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (question.isNotBlank() && options.count { it.isNotBlank() } >= 2) {
                            viewModel.addPoll(question, options.toList(), impactDetail, deadlineMillis)
                            onPollPublished()
                        }
                    },
                    enabled = question.isNotBlank() && options.count { it.isNotBlank() } >= 2,
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("PUBLISH CONSULTATION")
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}
