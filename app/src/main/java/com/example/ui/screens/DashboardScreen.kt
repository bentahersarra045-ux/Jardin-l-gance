package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.i18n.LocalAppLanguage
import com.example.core.i18n.LocalAppStrings
import com.example.core.util.DateFormatters
import com.example.data.local.ActivityType
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.JardinAvatar
import com.example.ui.components.OfflineReadyChip
import com.example.ui.components.QrCodeDialog
import com.example.ui.components.StatMetricCard
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.MintGlow
import com.example.ui.theme.MintSoft
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TerracottaSoft
import com.example.ui.viewmodel.JardinDataState
import com.example.ui.viewmodel.JardinRoute

@Composable
fun DashboardScreen(
    data: JardinDataState,
    onNavigate: (JardinRoute) -> Unit,
    onOpenCustomer: (String) -> Unit,
    onQuickAddCustomer: () -> Unit,
    onQuickAddIntervention: () -> Unit,
    onQuickAddAppointment: () -> Unit,
    onLoadExamples: () -> Unit,
    onSuccessMessage: (String) -> Unit,
    onErrorMessage: (String) -> Unit,
) {
    val strings = LocalAppStrings.current
    val isArabic = LocalAppLanguage.current.isRtl
    var showQrDialog by remember { mutableStateOf(false) }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_garden_hero)
    } else {
        null
    }

    val upcoming = data.appointments
        .filter { !it.isDone && it.dateTimeMillis >= System.currentTimeMillis() - 3_600_000L }
        .sortedBy { it.dateTimeMillis }
        .take(4)

    val recentCustomers = data.customers.take(4)
    val recentActivities = data.activities.take(6)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // Editorial Mediterranean Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(24.dp)),
            ) {
                AsyncImage(
                    model = R.drawable.img_garden_hero,
                    contentDescription = strings.appName,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ForestDeep.copy(alpha = 0.18f),
                                    ForestDeep.copy(alpha = 0.86f),
                                )
                            )
                        )
                )
                Column(
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MintGlow.copy(alpha = 0.24f),
                        ) {
                            Text(
                                text = strings.tunisiaTagline,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        OfflineReadyChip()
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = strings.dashboardGreeting,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = strings.dashboardSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f),
                    )
                }
            }
        }

        // KPI Metric Grid (2 x 2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    StatMetricCard(
                        label = strings.statCustomers,
                        value = data.customers.size.toString(),
                        icon = Icons.Rounded.People,
                        tint = MaterialTheme.colorScheme.primary,
                        tintBackground = MintSoft,
                        onClick = { onNavigate(JardinRoute.CUSTOMERS) },
                        modifier = Modifier.weight(1f),
                    )
                    StatMetricCard(
                        label = strings.statUpcoming,
                        value = data.upcomingAppointmentsCount.toString(),
                        icon = Icons.Rounded.CalendarMonth,
                        tint = Terracotta,
                        tintBackground = TerracottaSoft,
                        onClick = { onNavigate(JardinRoute.APPOINTMENTS) },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    StatMetricCard(
                        label = strings.statPendingWork,
                        value = data.pendingInterventionsCount.toString(),
                        icon = Icons.Rounded.Engineering,
                        tint = AmberWarm,
                        tintBackground = AmberSoft,
                        onClick = { onNavigate(JardinRoute.INTERVENTIONS) },
                        modifier = Modifier.weight(1f),
                    )
                    StatMetricCard(
                        label = strings.statPhotos,
                        value = data.totalPhotosCount.toString(),
                        icon = Icons.Rounded.PhotoLibrary,
                        tint = ForestDeep,
                        tintBackground = MintSoft,
                        onClick = { onNavigate(JardinRoute.GARDENS) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Quick Actions Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.quickActions,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        QuickActionTile(
                            label = strings.actionNewCustomer,
                            icon = Icons.Rounded.PersonAdd,
                            highlighted = true,
                            onClick = onQuickAddCustomer,
                            testTag = "quick_add_customer",
                        )
                    }
                    item {
                        QuickActionTile(
                            label = strings.actionNewIntervention,
                            icon = Icons.Rounded.Engineering,
                            highlighted = false,
                            onClick = onQuickAddIntervention,
                            testTag = "quick_add_intervention",
                        )
                    }
                    item {
                        QuickActionTile(
                            label = strings.actionNewAppointment,
                            icon = Icons.Rounded.CalendarMonth,
                            highlighted = false,
                            onClick = onQuickAddAppointment,
                            testTag = "quick_add_appointment",
                        )
                    }
                    item {
                        QuickActionTile(
                            label = strings.portfolioTitle,
                            icon = Icons.Rounded.PhotoLibrary,
                            highlighted = false,
                            onClick = { onNavigate(JardinRoute.GARDENS) },
                            testTag = "quick_open_portfolio",
                        )
                    }
                    item {
                        QuickActionTile(
                            label = strings.qrActionLabel,
                            icon = Icons.Rounded.QrCode2,
                            highlighted = false,
                            onClick = { showQrDialog = true },
                            testTag = "quick_open_qr",
                        )
                    }
                    item {
                        QuickActionTile(
                            label = strings.actionExportBackup,
                            icon = Icons.Rounded.Backup,
                            highlighted = false,
                            onClick = { onNavigate(JardinRoute.BACKUP) },
                            testTag = "quick_export_backup",
                        )
                    }
                }
            }
        }

        // First-launch Empty State with optional Tunisian examples button
        if (data.customers.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = strings.emptyDashboardTitle,
                    body = strings.emptyDashboardBody,
                    actionLabel = strings.newCustomer,
                    onAction = onQuickAddCustomer,
                    secondaryLabel = strings.loadExamples,
                    onSecondaryAction = onLoadExamples,
                    showIllustration = true,
                )
            }
        } else {
            // Upcoming Appointments Section
            item {
                SectionHeaderRow(
                    title = strings.upcomingAppointments,
                    actionLabel = strings.seeAll,
                    onAction = { onNavigate(JardinRoute.APPOINTMENTS) },
                )
            }
            if (upcoming.isEmpty()) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = strings.emptyAppointmentsTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                items(upcoming, key = { "dash_app_${it.id}" }) { app ->
                    val customer = data.customerById(app.customerId)
                    val (day, month) = DateFormatters.formatDayBadge(app.dateTimeMillis, isArabic)
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable {
                                if (customer != null) onOpenCustomer(customer.id)
                                else onNavigate(JardinRoute.APPOINTMENTS)
                            },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(52.dp),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = day,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ForestDeep,
                                    )
                                    Text(
                                        text = month,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ForestDeep.copy(alpha = 0.8f),
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = customer?.fullName ?: strings.navCustomers,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${DateFormatters.formatTime(app.dateTimeMillis)} · ${customer?.city.orEmpty()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (app.notes.isNotBlank()) {
                                    Text(
                                        text = app.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Recent Customers
            item {
                SectionHeaderRow(
                    title = strings.recentCustomers,
                    actionLabel = strings.seeAll,
                    onAction = { onNavigate(JardinRoute.CUSTOMERS) },
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(recentCustomers, key = { "dash_cust_${it.id}" }) { customer ->
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .width(154.dp)
                                .clip(MaterialTheme.shapes.large)
                                .clickable { onOpenCustomer(customer.id) },
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                JardinAvatar(
                                    name = customer.fullName,
                                    photoPath = customer.avatarPath,
                                    size = 54.dp,
                                )
                                Text(
                                    text = customer.fullName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = customer.city,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Activities
        if (recentActivities.isNotEmpty()) {
            item {
                Text(
                    text = strings.recentActivities,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            items(recentActivities, key = { "act_${it.id}" }) { log ->
                val (icon, tint, bg) = when (log.type) {
                    ActivityType.CUSTOMER -> Triple(Icons.Rounded.People, MaterialTheme.colorScheme.primary, MintSoft)
                    ActivityType.INTERVENTION_DONE -> Triple(Icons.Rounded.CheckCircle, MaterialTheme.colorScheme.primary, MintSoft)
                    ActivityType.INTERVENTION -> Triple(Icons.Rounded.Engineering, AmberWarm, AmberSoft)
                    ActivityType.APPOINTMENT -> Triple(Icons.Rounded.Schedule, Terracotta, TerracottaSoft)
                    ActivityType.GARDEN -> Triple(Icons.Rounded.Eco, ForestDeep, MintSoft)
                    else -> Triple(Icons.Rounded.Backup, ForestDeep, MintSoft)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(bg),
                    ) {
                        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = log.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = log.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = DateFormatters.formatDateShort(log.timestamp, isArabic),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showQrDialog) {
        QrCodeDialog(
            businessName = data.settings.businessName,
            onDismiss = { showQrDialog = false },
            onSavedSuccess = onSuccessMessage,
            onSaveFailed = onErrorMessage,
        )
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    highlighted: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val bg = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val fg = if (highlighted) Color.White else MaterialTheme.colorScheme.onSurface
    val border = if (highlighted) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = border,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlighted) MintGlow else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = fg,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        TextButton(onClick = onAction) {
            Text(actionLabel)
        }
    }
}
