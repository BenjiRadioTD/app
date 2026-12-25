package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SettingsInputAntenna
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.NowPlayingMetadataFetcher
import com.example.data.RadioConfig
import com.example.data.RadioSettings
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldContainerDark
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.MutedSlateTertiary
import com.example.ui.theme.OnAirCrimson
import com.example.ui.theme.WarmSandSecondary
import com.example.ui.theme.WhatsAppEmerald
import com.example.ui.theme.WhatsAppEmeraldDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StreamSettingsSheet(
    currentSettings: RadioSettings,
    onDismiss: () -> Unit,
    onSave: (streamUrl: String, metadataUrl: String, pollIntervalSeconds: Int, whatsappNumber: String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var streamUrl by remember(currentSettings.streamUrl) { mutableStateOf(currentSettings.streamUrl) }
    var metadataUrl by remember(currentSettings.metadataUrl) { mutableStateOf(currentSettings.metadataUrl) }
    var whatsappNumber by remember(currentSettings.whatsappNumber) { mutableStateOf(currentSettings.whatsappNumber) }
    var pollInterval by remember(currentSettings.pollIntervalSeconds) {
        mutableIntStateOf(currentSettings.pollIntervalSeconds)
    }
    var validationError by remember { mutableStateOf<String?>(null) }
    val invalidUrlMessage = stringResource(R.string.settings_invalid_url)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightCanvas,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.SettingsInputAntenna,
                        contentDescription = null,
                        tint = AntiqueGold,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGold,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.settings_close),
                        tint = WarmSandSecondary,
                    )
                }
            }

            Text(
                text = stringResource(R.string.settings_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = WarmSandSecondary,
            )

            OutlinedTextField(
                value = streamUrl,
                onValueChange = {
                    streamUrl = it
                    validationError = null
                },
                label = { Text(stringResource(R.string.settings_stream_url_label)) },
                placeholder = { Text(stringResource(R.string.settings_stream_url_placeholder)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stream_url_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AntiqueGold,
                    unfocusedBorderColor = GoldBorderSubtle,
                    focusedLabelColor = ChampagneGold,
                    unfocusedLabelColor = WarmSandSecondary,
                    cursorColor = ChampagneGold,
                ),
            )

            OutlinedTextField(
                value = metadataUrl,
                onValueChange = {
                    metadataUrl = it
                    validationError = null
                },
                label = { Text(stringResource(R.string.settings_metadata_url_label)) },
                placeholder = { Text(stringResource(R.string.settings_metadata_url_placeholder)) },
                supportingText = {
                    Text(
                        text = stringResource(R.string.settings_metadata_url_hint),
                        color = MutedSlateTertiary,
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("metadata_url_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AntiqueGold,
                    unfocusedBorderColor = GoldBorderSubtle,
                    focusedLabelColor = ChampagneGold,
                    unfocusedLabelColor = WarmSandSecondary,
                    cursorColor = ChampagneGold,
                ),
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.settings_poll_interval_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = WarmSandSecondary,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RadioConfig.POLL_INTERVAL_OPTIONS.forEach { seconds ->
                        val selected = pollInterval == seconds
                        FilterChip(
                            selected = selected,
                            onClick = { pollInterval = seconds },
                            label = {
                                Text(
                                    text = stringResource(R.string.metadata_poll_interval, seconds),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainerDark,
                                selectedLabelColor = ChampagneGold,
                                containerColor = MidnightSurfaceElevated,
                                labelColor = WarmSandSecondary,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = GoldBorderSubtle,
                                selectedBorderColor = AntiqueGold,
                            ),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = whatsappNumber,
                onValueChange = { input -> whatsappNumber = input.filter { it.isDigit() || it == '+' || it == ' ' } },
                label = { Text(stringResource(R.string.settings_whatsapp_label)) },
                placeholder = { Text(stringResource(R.string.settings_whatsapp_placeholder)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("whatsapp_number_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AntiqueGold,
                    unfocusedBorderColor = GoldBorderSubtle,
                    focusedLabelColor = ChampagneGold,
                    unfocusedLabelColor = WarmSandSecondary,
                    cursorColor = ChampagneGold,
                ),
            )

            if (validationError != null) {
                Text(
                    text = validationError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = OnAirCrimson,
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MidnightSurfaceElevated.copy(alpha = 0.72f),
                border = BorderStroke(0.5.dp, GoldBorderSubtle),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = AntiqueGold,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.settings_stream_info_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampagneGold,
                        )
                        Text(
                            text = stringResource(R.string.settings_stream_info_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSandSecondary,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = {
                        streamUrl = ""
                        metadataUrl = ""
                        validationError = null
                    },
                ) {
                    Text(
                        text = stringResource(R.string.settings_clear),
                        color = WarmSandSecondary,
                    )
                }

                Button(
                    onClick = {
                        val trimmedStream = streamUrl.trim()
                        val trimmedMeta = metadataUrl.trim()
                        val streamInvalid = trimmedStream.isNotEmpty() && !NowPlayingMetadataFetcher.isValidHttpUrl(trimmedStream)
                        val metaInvalid = trimmedMeta.isNotEmpty() && !NowPlayingMetadataFetcher.isValidHttpUrl(trimmedMeta)
                        if (streamInvalid || metaInvalid) {
                            validationError = invalidUrlMessage
                        } else {
                            onSave(trimmedStream, trimmedMeta, pollInterval, whatsappNumber)
                        }
                    },
                    modifier = Modifier.testTag("save_signal_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AntiqueGold,
                        contentColor = MidnightVoid,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.settings_save),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GreetingComposerSheet(
    onDismiss: () -> Unit,
    onSendWhatsApp: (String) -> Unit,
    onShareOther: (String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val defaultGreeting = stringResource(R.string.greeting_default_text)
    var message by remember { mutableStateOf(defaultGreeting) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightCanvas,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.greeting_sheet_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGold,
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.settings_close),
                        tint = WarmSandSecondary,
                    )
                }
            }

            Text(
                text = stringResource(R.string.greeting_sheet_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = WarmSandSecondary,
            )

            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text(stringResource(R.string.greeting_input_label)) },
                placeholder = { Text(stringResource(R.string.greeting_input_placeholder)) },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("greeting_message_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WhatsAppEmerald,
                    unfocusedBorderColor = GoldBorderSubtle,
                    focusedLabelColor = WhatsAppEmerald,
                    unfocusedLabelColor = WarmSandSecondary,
                    cursorColor = WhatsAppEmerald,
                ),
            )

            Button(
                onClick = { onSendWhatsApp(message.trim().ifEmpty { defaultGreeting }) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("greeting_send_whatsapp_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = WhatsAppEmeraldDark,
                    contentColor = WhatsAppEmerald,
                ),
                border = BorderStroke(1.dp, WhatsAppEmerald.copy(alpha = 0.65f)),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChatBubbleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.greeting_send_whatsapp),
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            OutlinedButton(
                onClick = { onShareOther(message.trim().ifEmpty { defaultGreeting }) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("greeting_share_other_button"),
                shape = CircleShape,
                border = BorderStroke(1.dp, GoldBorderSubtle),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.greeting_share_other),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
