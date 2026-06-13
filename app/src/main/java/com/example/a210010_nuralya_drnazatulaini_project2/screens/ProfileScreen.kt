package com.example.a210010_nuralya_drnazatulaini_project2.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.a210010_nuralya_drnazatulaini_project2.navigation.Screen
import com.example.a210010_nuralya_drnazatulaini_project2.viewmodel.PollViewModel

@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: PollViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(modifier = Modifier.size(100.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
            Icon(Icons.Default.Person, null, modifier = Modifier.padding(20.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }

        Spacer(Modifier.height(16.dp))
        Text(viewModel.username, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall)
        Text(viewModel.email, color = MaterialTheme.colorScheme.outline)
        Spacer(Modifier.height(20.dp))

        val polls by viewModel.pollList.collectAsState()
        val pollsCreated = polls.size
        val votesCast = polls.count { it.userHasVoted }
        val totalVotes = viewModel.getTotalVotes()

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(value = pollsCreated.toString(), label = "Polls Available", modifier = Modifier.weight(1f))
            StatCard(value = votesCast.toString(), label = "Votes Cast", modifier = Modifier.weight(1f))
            StatCard(value = totalVotes.toString(), label = "Community Votes", modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(12.dp))
        ProfileSectionHeader("Account Settings")
        MenuOption(icon = Icons.Default.Edit, title = "Edit Profile", onClick = { navController.navigate(Screen.EditProfile.route) })
        MenuOption(Icons.Default.Notifications, "Notifications") {}
        MenuOption(Icons.Default.Lock, "Privacy & Security") {}

        Spacer(Modifier.height(24.dp))
        ProfileSectionHeader("Explore Features")
        MenuOption(icon = Icons.Default.Cloud, title = "Community Cloud Polls", onClick = { navController.navigate(Screen.Community.route) })

        Spacer(Modifier.height(24.dp))
        ProfileSectionHeader("App Information")
        MenuOption(Icons.Default.Info, "About PICKR") {}
        MenuOption(Icons.Default.Help, "Help & Support") {}
        MenuOption(Icons.Default.Description, "Terms of Service") {}

        Spacer(Modifier.height(32.dp))
        Button(
            onClick = {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Dashboard.route) { inclusive = true }
                }
            },
            modifier = Modifier.fillMaxWidth().height(55.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.error)
        ) {
            Icon(Icons.Default.Logout, null)
            Spacer(Modifier.width(8.dp))
            Text("Log Out", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun MenuOption(icon: ImageVector, title: String, onClick: () -> Unit = {}) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null)
            Spacer(Modifier.width(16.dp))
            Text(title, modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, null)
        }
    }
}

@Composable
fun ProfileSectionHeader(title: String) {
    Text(title, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
}

@Composable
fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.height(90.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(value, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(2.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline, textAlign = TextAlign.Center)
        }
    }
}