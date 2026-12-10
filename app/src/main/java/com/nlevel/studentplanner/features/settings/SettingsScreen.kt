package com.nlevel.studentplanner.features.settings

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONArray
import org.json.JSONObject
import androidx.core.content.edit

private val settingsAvatarOptions = listOf(
    "👩‍🎓", "👨‍🎓", "🧑‍💻", "👩‍💻",
    "👨‍💻", "🦊", "🐼", "🐱",
    "🦋", "🌻", "🚀", "⭐",
    "🎯", "🐨", "🦉", "🌈"
)

data class UserTask(
    val title: String,
    val description: String
)

@Composable
fun SettingsScreen(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentUser = FirebaseAuth.getInstance().currentUser
    val userId = currentUser?.uid

    var selectedAvatar by remember(userId) {
        mutableStateOf(
            if (userId == null) {
                "👩‍🎓"
            } else {
                context.getSharedPreferences(
                    "level_profiles",
                    Context.MODE_PRIVATE
                ).getString("avatar_$userId", "👩‍🎓") ?: "👩‍🎓"
            }
        )
    }

    var taskTitle by remember { mutableStateOf("") }
    var taskDescription by remember { mutableStateOf("") }

    val sharedPrefs = remember(userId) {
        context.getSharedPreferences("level_profiles", Context.MODE_PRIVATE)
    }

    var tasksList by remember(userId) {
        mutableStateOf(
            if (userId == null) emptyList()
            else {
                val jsonStr = sharedPrefs.getString("tasks_$userId", "[]") ?: "[]"
                try {
                    val jsonArray = JSONArray(jsonStr)
                    val list = mutableListOf<UserTask>()
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        list.add(UserTask(obj.getString("title"), obj.getString("description")))
                    }
                    list
                } catch (_: Exception) {
                    emptyList()
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Settings & Profile",
            style = MaterialTheme.typography.headlineLarge
        )

        // Account information
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Account Information",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Email: ${currentUser?.email ?: "Not available"}",
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = "Account ID: ${currentUser?.uid ?: "Not available"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Avatar selection (Profile settings)
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Profile Avatar",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Choose an emoji that represents your profile.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .align(Alignment.CenterHorizontally)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = selectedAvatar,
                        fontSize = 42.sp
                    )
                }

                settingsAvatarOptions.chunked(4).forEach { avatarRow ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        avatarRow.forEach { avatar ->
                            val isSelected = selectedAvatar == avatar

                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        }
                                    )
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        selectedAvatar = avatar

                                        if (userId != null) {
                                            sharedPrefs.edit {
                                                putString("avatar_$userId", avatar)
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = avatar,
                                    fontSize = 27.sp
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Selected: $selectedAvatar",
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Create Task Section in Settings
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Create a Task",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Add a study task or reminder directly from your settings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = taskTitle,
                    onValueChange = { taskTitle = it },
                    label = { Text("Task Title") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = taskDescription,
                    onValueChange = { taskDescription = it },
                    label = { Text("Task Description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                Button(
                    onClick = {
                        if (taskTitle.isNotBlank()) {
                            val newTask = UserTask(taskTitle.trim(), taskDescription.trim())
                            val updatedList = tasksList + newTask
                            tasksList = updatedList

                            if (userId != null) {
                                val jsonArray = JSONArray()
                                updatedList.forEach { t ->
                                    val obj = JSONObject()
                                    obj.put("title", t.title)
                                    obj.put("description", t.description)
                                    jsonArray.put(obj)
                                }
                                sharedPrefs.edit {
                                    putString("tasks_$userId", jsonArray.toString())
                                }
                            }

                            taskTitle = ""
                            taskDescription = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = taskTitle.isNotBlank()
                ) {
                    Text("Save Task")
                }

                if (tasksList.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Created Tasks (${tasksList.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    tasksList.forEach { t ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = t.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                if (t.description.isNotBlank()) {
                                    Text(
                                        text = t.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Account Actions",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Log out")
        }
    }
}
