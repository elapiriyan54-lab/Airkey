package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DeveloperIdentity
import com.example.model.ManualCategory
import com.example.model.UserManualRepository
import com.example.ui.components.LiquidGlassPanel
import com.example.ui.components.SkeuomorphicLedDot
import com.example.ui.components.SkeuomorphicPlaqueRow
import com.example.ui.components.SkeuomorphicRecessedWell
import com.example.ui.theme.AirKeyThemeStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun UserManualTabContent(
    theme: AirKeyThemeStyle,
    onJumpToFounderTab: () -> Unit,
    onJumpToShortcutsPcTab: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(ManualCategory.TOUCHPAD) }
    val activeSection = remember(selectedCategory) {
        UserManualRepository.sections.first { it.category == selectedCategory }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .testTag("user_manual_tab_content"),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left Column (~34%): Chapter Navigator + Visual Quick Cards + Attribution Footer
        Column(
            modifier = Modifier
                .weight(0.34f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("manual_chapter_list"),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 4.dp)
            ) {
                items(UserManualRepository.sections, key = { it.category.name }) { section ->
                    val isSelected = section.category == selectedCategory
                    SkeuomorphicPlaqueRow(
                        theme = theme,
                        isActive = isSelected,
                        cornerRadius = 12.dp,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        onClick = { selectedCategory = section.category },
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("manual_topic_${section.category.name}")
                    ) {
                        SkeuomorphicLedDot(
                            color = theme.accentPrimary,
                            isLit = isSelected,
                            size = 6.5.dp
                        )
                        Icon(
                            imageVector = manualIconFor(section.category),
                            contentDescription = null,
                            tint = if (isSelected) theme.accentPrimary else theme.accentSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = section.category.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) theme.accentPrimary else theme.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = section.category.badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = theme.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Qubit + Developer by Elapiriyan Footer Pill inside Manual
            SkeuomorphicPlaqueRow(
                theme = theme,
                isActive = true,
                cornerRadius = 12.dp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                onClick = onJumpToFounderTab,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manual_brand_footer_button")
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.brand_company_name),
                        style = MaterialTheme.typography.labelLarge,
                        color = theme.accentPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.brand_developer_credit),
                        style = MaterialTheme.typography.labelSmall,
                        color = theme.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = stringResource(R.string.tab_founder_about),
                    tint = theme.accentSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Right Column (~66%): Visual Illustration Hero + Highlights + Step-by-Step Guide
        SkeuomorphicRecessedWell(
            theme = theme,
            cornerRadius = 16.dp,
            modifier = Modifier
                .weight(0.66f)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
            val bannerShape = remember { RoundedCornerShape(14.dp) }
            val bannerRimBrush = remember(theme.id) {
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.55f),
                        theme.accentPrimary.copy(alpha = 0.65f),
                        Color.Black.copy(alpha = 0.72f)
                    )
                )
            }
            val bannerScrimBrush = remember {
                Brush.verticalGradient(
                    listOf(
                        Color.Black.copy(alpha = 0.15f),
                        Color.Black.copy(alpha = 0.78f)
                    )
                )
            }
            val chipShape = remember { RoundedCornerShape(50) }
            val chipBgBrush = remember(theme.id) {
                Brush.verticalGradient(
                    listOf(theme.accentPrimary.copy(alpha = 0.24f), theme.accentPrimary.copy(alpha = 0.10f))
                )
            }
            val chipRimBrush = remember(theme.id) {
                Brush.verticalGradient(
                    listOf(theme.accentPrimary.copy(alpha = 0.85f), Color.Black.copy(alpha = 0.55f))
                )
            }
            val stepBadgeBrush = remember(theme.id) {
                Brush.linearGradient(
                    listOf(theme.accentPrimary.copy(alpha = 0.42f), theme.accentSecondary.copy(alpha = 0.22f))
                )
            }
            val stepBadgeRimBrush = remember(theme.id) {
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.75f), theme.accentPrimary, Color.Black.copy(alpha = 0.65f))
                )
            }

            // Illustrated Visual Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(bannerShape)
                    .border(1.4.dp, bannerRimBrush, bannerShape)
            ) {
                Image(
                    painter = painterResource(id = activeSection.illustrationRes),
                    contentDescription = "${activeSection.title} Illustration",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(bannerScrimBrush)
                        .padding(12.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column {
                        Text(
                            text = activeSection.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = activeSection.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Visual Quick Gesture / Feature Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                activeSection.highlights.forEach { badge ->
                    Box(
                        modifier = Modifier
                            .clip(chipShape)
                            .background(chipBgBrush)
                            .border(1.dp, chipRimBrush, chipShape)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = theme.accentPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Step-by-Step Instructions
            activeSection.steps.forEach { step ->
                SkeuomorphicPlaqueRow(
                    theme = theme,
                    cornerRadius = 12.dp,
                    contentPadding = PaddingValues(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(stepBadgeBrush)
                            .border(1.2.dp, stepBadgeRimBrush, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = step.number.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = theme.accentPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = step.headline,
                            style = MaterialTheme.typography.labelLarge,
                            color = theme.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = step.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.textSecondary
                        )
                    }
                }
            }

            if (activeSection.category == ManualCategory.PC_SETUP || activeSection.category == ManualCategory.SHORTCUTS) {
                Button(
                    onClick = onJumpToShortcutsPcTab,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.accentPrimary,
                        contentColor = if (theme.isLight) Color.White else Color.Black
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("manual_open_pc_server_tab")
                ) {
                    Icon(Icons.Default.Computer, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open Shortcuts & PC Server Download Tab")
                }
            }
            }
        }
    }
}

@Composable
internal fun FounderAndCompanyTabContent(
    theme: AirKeyThemeStyle,
    @Suppress("UNUSED_PARAMETER") founderPhotoBitmap: Bitmap?,
    @Suppress("UNUSED_PARAMETER") hasCustomFounderPhoto: Boolean,
    @Suppress("UNUSED_PARAMETER") onPickFounderPhotoUri: (Uri) -> Unit,
    @Suppress("UNUSED_PARAMETER") onResetFounderPhoto: () -> Unit,
    onOpenUserManual: () -> Unit
) {
    val context = LocalContext.current

    val companyName = stringResource(R.string.brand_company_name)
    val companySubtitle = stringResource(R.string.brand_company_subtitle)
    val developerCredit = stringResource(R.string.brand_developer_credit)
    val founderRole = stringResource(R.string.brand_founder_role)
    val founderName = stringResource(R.string.brand_founder_name)
    val websiteUrl = stringResource(R.string.brand_website_url)
    val phoneNumber = stringResource(R.string.brand_phone_number)
    val emailId = stringResource(R.string.brand_email_id)
    val copyrightLine = stringResource(R.string.brand_copyright)

    val dividerColor = theme.textPrimary.copy(alpha = 0.14f)

    val openWebsite = {
        val opened = launchSafeIntent(
            context = context,
            intent = Intent(Intent.ACTION_VIEW, Uri.parse(websiteUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
        if (!opened) copyToClipboard(context, "Website", websiteUrl)
    }
    val openPhone = {
        val dialDigits = phoneNumber.filter { it.isDigit() || it == '+' }
        val opened = launchSafeIntent(
            context = context,
            intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$dialDigits")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
        if (!opened) copyToClipboard(context, "Phone", phoneNumber)
    }
    val openEmail = {
        val opened = launchSafeIntent(
            context = context,
            intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$emailId")).apply {
                putExtra(Intent.EXTRA_SUBJECT, "AirKey — Qubit Inquiry")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
        if (!opened) copyToClipboard(context, "Email", emailId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("founder_company_tab_content"),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassPanel(
            theme = theme,
            glowIntensity = 0.65f,
            cornerRadius = 18.dp,
            showCornerScrews = true,
            surfaceColor = if (theme.isLight) Color(0xD8FFFFFF) else Color(0x66161B26),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 840.dp)
                .testTag("qubit_footer_container")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
            // Top Website-Footer Brushed Metallic Qubit Nameplate Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QubitMonogramBadge(
                        theme = theme,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("qubit_monogram_badge")
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "$companyName • $developerCredit",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = theme.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("qubit_brand_attribution")
                        )
                        Text(
                            text = "$founderRole: $founderName",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = theme.accentPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("qubit_founder_name_label")
                        )
                        Text(
                            text = companySubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                TextButton(
                    onClick = onOpenUserManual,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("founder_open_manual_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = null,
                        tint = theme.accentPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "User Manual",
                        style = MaterialTheme.typography.labelMedium,
                        color = theme.accentPrimary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(dividerColor)
            )

            // Compact Website-Footer Contact Link Bar (Responsive 3-column on wide landscape, clean wrap on compact)
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                if (maxWidth >= 640.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FooterContactLinkItem(
                            leadingIcon = Icons.Rounded.Language,
                            label = "Website",
                            value = websiteUrl,
                            theme = theme,
                            onOpen = openWebsite,
                            onCopy = { copyToClipboard(context, "Website", websiteUrl) },
                            rowTestTag = "founder_website_row",
                            copyTestTag = "copy_website_button",
                            modifier = Modifier.weight(1f)
                        )
                        FooterContactLinkItem(
                            leadingIcon = Icons.Rounded.Phone,
                            label = "Phone",
                            value = phoneNumber,
                            theme = theme,
                            onOpen = openPhone,
                            onCopy = { copyToClipboard(context, "Phone", phoneNumber) },
                            rowTestTag = "founder_phone_row",
                            copyTestTag = "copy_phone_button",
                            modifier = Modifier.weight(1f)
                        )
                        FooterContactLinkItem(
                            leadingIcon = Icons.Rounded.Email,
                            label = "Email",
                            value = emailId,
                            theme = theme,
                            onOpen = openEmail,
                            onCopy = { copyToClipboard(context, "Email", emailId) },
                            rowTestTag = "founder_email_row",
                            copyTestTag = "copy_email_button",
                            modifier = Modifier.weight(1.15f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FooterContactLinkItem(
                                leadingIcon = Icons.Rounded.Language,
                                label = "Website",
                                value = websiteUrl,
                                theme = theme,
                                onOpen = openWebsite,
                                onCopy = { copyToClipboard(context, "Website", websiteUrl) },
                                rowTestTag = "founder_website_row",
                                copyTestTag = "copy_website_button",
                                modifier = Modifier.weight(1f)
                            )
                            FooterContactLinkItem(
                                leadingIcon = Icons.Rounded.Phone,
                                label = "Phone",
                                value = phoneNumber,
                                theme = theme,
                                onOpen = openPhone,
                                onCopy = { copyToClipboard(context, "Phone", phoneNumber) },
                                rowTestTag = "founder_phone_row",
                                copyTestTag = "copy_phone_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        FooterContactLinkItem(
                            leadingIcon = Icons.Rounded.Email,
                            label = "Email",
                            value = emailId,
                            theme = theme,
                            onOpen = openEmail,
                            onCopy = { copyToClipboard(context, "Email", emailId) },
                            rowTestTag = "founder_email_row",
                            copyTestTag = "copy_email_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(dividerColor)
            )

            // Minimal Website-Footer Bottom Legal Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AirKey • ${DeveloperIdentity.TAGLINE}",
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.textSecondary.copy(alpha = 0.80f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = copyrightLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.textSecondary.copy(alpha = 0.80f),
                    maxLines = 1,
                    modifier = Modifier.testTag("founder_copyright_text")
                )
            }
            }
        }
    }
}

@Composable
private fun QubitMonogramBadge(
    theme: AirKeyThemeStyle,
    modifier: Modifier = Modifier
) {
    val accent = theme.accentPrimary
    val secondary = theme.accentSecondary
    val shape = remember { RoundedCornerShape(8.dp) }
    val bgBrush = remember(theme.id) {
        Brush.linearGradient(
            colors = listOf(
                accent.copy(alpha = 0.24f),
                secondary.copy(alpha = 0.14f)
            )
        )
    }
    val rimBrush = remember(theme.id) {
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.55f), accent.copy(alpha = 0.45f), Color.Black.copy(alpha = 0.65f))
        )
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(bgBrush)
            .border(1.2.dp, rimBrush, shape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val strokePx = 1.9.dp.toPx()
            val radius = size.minDimension * 0.36f
            val center = Offset(size.width * 0.48f, size.height * 0.48f)
            drawCircle(
                color = accent,
                radius = radius,
                center = center,
                style = Stroke(width = strokePx)
            )
            drawLine(
                color = secondary,
                start = Offset(center.x + radius * 0.25f, center.y + radius * 0.25f),
                end = Offset(size.width * 0.88f, size.height * 0.88f),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = accent,
                radius = 1.5.dp.toPx(),
                center = center
            )
        }
    }
}

@Composable
private fun FooterContactLinkItem(
    leadingIcon: ImageVector,
    label: String,
    value: String,
    theme: AirKeyThemeStyle,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    rowTestTag: String,
    copyTestTag: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shape = remember { RoundedCornerShape(10.dp) }
    val bgBrush = remember(theme.id, pressed) {
        Brush.verticalGradient(
            if (pressed) {
                listOf(
                    theme.textPrimary.copy(alpha = 0.03f),
                    theme.accentPrimary.copy(alpha = 0.12f)
                )
            } else {
                listOf(
                    theme.textPrimary.copy(alpha = if (theme.isLight) 0.06f else 0.09f),
                    theme.textPrimary.copy(alpha = if (theme.isLight) 0.03f else 0.04f)
                )
            }
        )
    }
    val rimBrush = remember(theme.id, pressed) {
        Brush.verticalGradient(
            if (pressed) {
                listOf(Color.Black.copy(alpha = 0.65f), theme.accentPrimary.copy(alpha = 0.5f))
            } else {
                listOf(theme.glassSpecularTop.copy(alpha = 0.45f), Color.Black.copy(alpha = 0.52f))
            }
        )
    }

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .graphicsLayer {
                translationY = if (pressed) 1.dp.toPx() else 0f
            }
            .clip(shape)
            .background(bgBrush)
            .border(width = 1.dp, brush = rimBrush, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onOpen
            )
            .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp)
            .testTag(rowTestTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = leadingIcon,
            contentDescription = label,
            tint = theme.accentPrimary,
            modifier = Modifier.size(18.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = theme.textSecondary,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = theme.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(
            onClick = onCopy,
            modifier = Modifier
                .size(48.dp)
                .testTag(copyTestTag)
        ) {
            Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = "Copy $label",
                tint = theme.textSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

private fun manualIconFor(category: ManualCategory): ImageVector = when (category) {
    ManualCategory.TOUCHPAD -> Icons.Default.TouchApp
    ManualCategory.SHORTCUTS -> Icons.Default.RocketLaunch
    ManualCategory.KEYBOARD -> Icons.Default.Keyboard
    ManualCategory.CONNECTION -> Icons.Default.Wifi
    ManualCategory.PC_SETUP -> Icons.Default.Computer
}

private fun launchSafeIntent(context: Context, intent: Intent): Boolean {
    return try {
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        false
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    try {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "Copied $label", Toast.LENGTH_SHORT).show()
    } catch (_: Exception) {
    }
}
