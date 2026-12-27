package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UzTurquoise

@Composable
fun LinkCardDialog(
    onDismiss: () -> Unit,
    onLink: (cardNumber: String, expiry: String, holderName: String) -> Unit,
) {
    var cardNumber by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var holder by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        title = {
            Text(
                text = "Virtual karta ulash",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Uzcard (8600), Humo (9860), Visa yoki Mastercard raqamini kiriting. Xavfsizlik uchun faqat oxirgi 4 raqam saqlanadi (sinov / virtual tizim).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
                OutlinedTextField(
                    value = cardNumber,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(16)
                        cardNumber = digits
                    },
                    label = { Text("Karta raqami (16 ta raqam)") },
                    placeholder = { Text("8600123412344242", color = TextMuted) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_number_input"),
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
                    value = expiry,
                    onValueChange = { raw ->
                        val clean = raw.filter { it.isDigit() }.take(4)
                        expiry = if (clean.length > 2) "${clean.take(2)}/${clean.drop(2)}" else clean
                    },
                    label = { Text("Muddati (MM/YY)") },
                    placeholder = { Text("12/28", color = TextMuted) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_expiry_input"),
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
                    value = holder,
                    onValueChange = { holder = it },
                    label = { Text("Karta egasi (ixtiyoriy)") },
                    placeholder = { Text("ALISHER VALIYEV", color = TextMuted) },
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
            }
        },
        confirmButton = {
            Button(
                onClick = { onLink(cardNumber, expiry, holder) },
                enabled = cardNumber.length == 16 && expiry.length == 5,
                colors = ButtonDefaults.buttonColors(containerColor = UzTurquoise, contentColor = Color.Black),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("card_save_button"),
            ) {
                Text("Ulash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Bekor qilish", color = TextSecondary)
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TopUpBalanceDialog(
    cardLabel: String,
    onDismiss: () -> Unit,
    onTopUp: (amountUsd: Long) -> Unit,
) {
    val presets = listOf(1L, 5L, 10L, 25L, 50L)
    var selected by remember { mutableStateOf(10L) }
    var customText by remember { mutableStateOf("10") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        title = {
            Text(
                text = "Virtual balans to‘ldirish",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Ulangan karta: $cardLabel\nSinov/virtual rejim — haqiqiy mablag‘ yechilmaydi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    presets.forEach { amount ->
                        val isSelected = selected == amount && customText == amount.toString()
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selected = amount
                                customText = amount.toString()
                            },
                            label = { Text("+$$amount") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ObsidianCard,
                                labelColor = TextSecondary,
                                selectedContainerColor = CinemaGold,
                                selectedLabelColor = Color.Black,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = ObsidianOutline,
                                selectedBorderColor = CinemaGold,
                            ),
                        )
                    }
                }
                OutlinedTextField(
                    value = customText,
                    onValueChange = { raw ->
                        val clean = raw.filter { it.isDigit() }.take(4)
                        customText = clean
                        selected = clean.toLongOrNull() ?: 0L
                    },
                    label = { Text("Summa (USD)") },
                    prefix = { Text("$", color = CinemaGold) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("topup_amount_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CinemaGold,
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
            val amount = customText.toLongOrNull() ?: 0L
            Button(
                onClick = { onTopUp(amount) },
                enabled = amount >= 1L,
                colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("topup_confirm_button"),
            ) {
                Text("+$$amount to‘ldirish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Bekor qilish", color = TextSecondary)
            }
        },
    )
}
