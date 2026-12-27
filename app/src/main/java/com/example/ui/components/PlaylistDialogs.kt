package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UzTurquoise

@Composable
fun AddPlaylistDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, url: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        title = {
            Text(
                text = "M3U Pleylist qo‘shish",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Istalgan .m3u yoki .m3u8 IPTV pleylist havolasini kiriting. Masalan: O‘zbekiston kanallari, Setanta yoki shaxsiy provayder.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Pleylist nomi") },
                    placeholder = { Text("Masalan: Toshkent TV", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("playlist_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = UzTurquoise,
                        unfocusedBorderColor = ObsidianOutline,
                        focusedContainerColor = ObsidianCard,
                        unfocusedContainerColor = ObsidianCard,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("M3U havola") },
                    placeholder = { Text("https://example.com/channels.m3u", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("playlist_url_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = UzTurquoise,
                        unfocusedBorderColor = ObsidianOutline,
                        focusedContainerColor = ObsidianCard,
                        unfocusedContainerColor = ObsidianCard,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(name, url) },
                enabled = url.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                modifier = Modifier.testTag("playlist_save_button"),
            ) {
                Text("Qo‘shish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Bekor qilish", color = TextSecondary)
            }
        },
    )
}

@Composable
fun DirectStreamDialog(
    initialTitle: String = "",
    onDismiss: () -> Unit,
    onPlay: (title: String, url: String, isLive: Boolean, saveToFavorites: Boolean) -> Unit,
) {
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }
    var url by remember { mutableStateOf("") }
    var isLive by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        title = {
            Text(
                text = if (initialTitle.isNotBlank()) "$initialTitle havolasini qo‘shish" else "Oqim havolasini ochish",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (initialTitle.contains("Setanta", ignoreCase = true)) {
                        "Setanta Sports pullik rasmiy kanal. Agar sizda qonuniy IPTV provayderingizning .m3u8 havolasi bo‘lsa, uni shu yerga qo‘ying va saqlang."
                    } else {
                        "To‘g‘ridan-to‘g‘ri .m3u8 (HLS) yoki .mp4 havolasini kiriting va darhol tomosha qiling."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Kanal / film nomi") },
                    placeholder = { Text("Setanta Sports 1", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = UzTurquoise,
                        unfocusedBorderColor = ObsidianOutline,
                        focusedContainerColor = ObsidianCard,
                        unfocusedContainerColor = ObsidianCard,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Oqim havolasi (.m3u8 / .mp4)") },
                    placeholder = { Text("https://.../playlist.m3u8", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("direct_url_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = UzTurquoise,
                        unfocusedBorderColor = ObsidianOutline,
                        focusedContainerColor = ObsidianCard,
                        unfocusedContainerColor = ObsidianCard,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Jonli TV efiri",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                    )
                    Switch(
                        checked = isLive,
                        onCheckedChange = { isLive = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = CinemaCrimson,
                        ),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onPlay(title, url, isLive, initialTitle.isNotBlank()) },
                enabled = url.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                modifier = Modifier.testTag("direct_play_button"),
            ) {
                Text("Ijro etish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Bekor qilish", color = TextSecondary)
            }
        },
    )
}
