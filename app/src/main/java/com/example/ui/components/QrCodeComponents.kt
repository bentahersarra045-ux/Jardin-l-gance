package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.core.i18n.LocalAppStrings
import com.example.core.util.AppLinks
import com.example.core.util.QrCodeHelper
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.MintSoft
import kotlinx.coroutines.launch

@Composable
fun OfflineReadyChip(modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    Surface(
        shape = RoundedCornerShape(50),
        color = MintSoft,
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.WifiOff,
                contentDescription = strings.offlineReadyBadge,
                tint = ForestDeep,
                modifier = Modifier.size(13.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = strings.offlineReadyBadge,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = ForestDeep,
            )
        }
    }
}

@Composable
fun QrCodeCard(
    businessName: String,
    onSavedSuccess: (String) -> Unit,
    onSaveFailed: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = App URL, 1 = WhatsApp Pro
    var whatsappNumber by remember { mutableStateOf("+216 ") }

    val qrTarget = remember(selectedTab, whatsappNumber) {
        if (selectedTab == 0) {
            AppLinks.SHARED_APP_URL
        } else {
            var digits = whatsappNumber.replace(Regex("[^0-9]"), "")
            if (digits.length == 8) digits = "216$digits"
            if (digits.length >= 8) "https://wa.me/$digits" else ""
        }
    }

    val qrBitmap = remember(qrTarget) {
        if (qrTarget.isBlank()) null else QrCodeHelper.generateQrBitmap(qrTarget, sizePx = 720)
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MintSoft,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = strings.qrSectionTitle,
                        tint = ForestDeep,
                        modifier = Modifier.padding(8.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.qrSectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = strings.qrSectionSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Tab chips: App Link vs WhatsApp Pro
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text(strings.qrTabApp) },
                    modifier = Modifier.weight(1f).testTag("qr_tab_app"),
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text(strings.qrTabWhatsapp) },
                    modifier = Modifier.weight(1f).testTag("qr_tab_whatsapp"),
                )
            }

            if (selectedTab == 1) {
                OutlinedTextField(
                    value = whatsappNumber,
                    onValueChange = { whatsappNumber = it },
                    label = { Text(strings.qrWhatsappInputLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("qr_whatsapp_input"),
                )
            }

            // QR Preview Box
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shadowElevation = 2.dp,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp),
                ) {
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = strings.qrSectionTitle,
                            modifier = Modifier
                                .size(210.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White),
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(210.dp),
                        ) {
                            Text(
                                text = strings.qrWhatsappInputLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = businessName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ForestDeep,
                    )
                    Text(
                        text = if (selectedTab == 0) strings.qrScanHintApp else strings.qrScanHintWhatsapp,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Button(
                    onClick = {
                        val bmp = qrBitmap ?: return@Button
                        val name = if (selectedTab == 0) "jardin_pro_app_qr.png" else "jardin_pro_whatsapp_qr.png"
                        scope.launch {
                            QrCodeHelper.saveQrToGallery(context, bmp, name)
                                .onSuccess { onSavedSuccess(strings.qrSavedSuccess) }
                                .onFailure { onSaveFailed(strings.qrSaveFailed) }
                        }
                    },
                    enabled = qrBitmap != null,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("qr_save_button"),
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.qrSaveButton, maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        val sharePayload = if (qrTarget.isNotBlank()) {
                            "$businessName — $qrTarget"
                        } else {
                            "$businessName — ${AppLinks.SHARED_APP_URL}"
                        }
                        QrCodeHelper.shareText(context, sharePayload, strings.qrShareButton)
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("qr_share_button"),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.qrShareButton, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun QrCodeDialog(
    businessName: String,
    onDismiss: () -> Unit,
    onSavedSuccess: (String) -> Unit,
    onSaveFailed: (String) -> Unit,
) {
    val strings = LocalAppStrings.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                QrCodeCard(
                    businessName = businessName,
                    onSavedSuccess = onSavedSuccess,
                    onSaveFailed = onSaveFailed,
                )
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(strings.close)
                }
            }
        }
    }
}
