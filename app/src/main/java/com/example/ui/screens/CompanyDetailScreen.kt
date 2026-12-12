package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Reviews
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CompanyProfile
import com.example.data.LabelMaps
import com.example.ui.components.BookmarkIconButton
import com.example.ui.components.CompanyMonogram
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.TagPill
import com.example.ui.components.openExternalUrl

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CompanyDetailScreen(
    company: CompanyProfile?,
    isSaved: Boolean,
    onBack: () -> Unit,
    onBookmarkToggle: () -> Unit,
    onTechTagClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = company?.name ?: "Company Profile",
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("company_detail_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back"
                        )
                    }
                },
                actions = {
                    if (company != null) {
                        BookmarkIconButton(
                            isSaved = isSaved,
                            onToggle = onBookmarkToggle,
                            itemLabel = company.name,
                            testTag = "company_detail_bookmark"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        if (company == null) {
            EmptyStatePanel(
                icon = Icons.Filled.Apartment,
                title = "Company not found",
                subtitle = "Return to the companies directory to browse profiles.",
                modifier = Modifier.padding(innerPadding)
            )
            return@Scaffold
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CompanyMonogram(
                                    name = company.name,
                                    modifier = Modifier.size(56.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = company.name,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    val domain = company.website
                                        .removePrefix("https://")
                                        .removePrefix("http://")
                                        .removeSuffix("/")
                                    if (domain.isNotBlank()) {
                                        Text(
                                            text = domain,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (company.region.isNotBlank()) {
                                    TagPill(
                                        text = LabelMaps.regionLabel(company.region),
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                }
                                if (company.remotePolicy.isNotBlank()) {
                                    TagPill(
                                        text = LabelMaps.policyLabel(company.remotePolicy),
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                if (company.companySize.isNotBlank()) {
                                    TagPill(text = LabelMaps.sizeLabel(company.companySize))
                                }
                                if (company.globalCompensation == "Competitive") {
                                    TagPill(
                                        text = "Globally-Competitive Pay",
                                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val applyUrl = company.careersUrl.ifBlank { company.website }
                                if (applyUrl.isNotBlank()) {
                                    Button(
                                        onClick = { openExternalUrl(context, applyUrl) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("company_apply_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(if (company.careersUrl.isNotBlank()) "Careers" else "Visit Site")
                                    }
                                }
                                if (company.website.isNotBlank() && company.careersUrl.isNotBlank() && company.website != company.careersUrl) {
                                    OutlinedButton(
                                        onClick = { openExternalUrl(context, company.website) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("company_website_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Language,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Website")
                                    }
                                }
                            }
                        }
                    }
                }

                if (company.blurb.isNotBlank()) {
                    item {
                        DetailSectionCard(title = "About") {
                            Text(
                                text = company.blurb,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (company.remoteStatus.isNotBlank()) {
                    item {
                        DetailSectionCard(title = "Remote Status") {
                            Text(
                                text = company.remoteStatus,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                val hasSignals = company.leadershipProximity.isNotBlank() ||
                    company.hq.isNotBlank() ||
                    company.globalCompensation.isNotBlank() ||
                    company.officeLocations.isNotBlank()
                if (hasSignals) {
                    item {
                        DetailSectionCard(title = "Remote Culture & Signals") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (company.leadershipProximity.isNotBlank()) {
                                    SignalRow(
                                        icon = Icons.Filled.SupervisorAccount,
                                        label = "Remote-Led Proximity (${company.leadershipProximity})",
                                        value = LabelMaps.decodeProximity(company.leadershipProximity)
                                    )
                                }
                                if (company.globalCompensation.isNotBlank()) {
                                    SignalRow(
                                        icon = Icons.Filled.Payments,
                                        label = "Compensation Model",
                                        value = company.globalCompensation
                                    )
                                }
                                if (company.hq.isNotBlank()) {
                                    SignalRow(
                                        icon = Icons.Filled.Public,
                                        label = "Headquarters",
                                        value = buildString {
                                            append(company.hq)
                                            if (company.otherOffices.isNotBlank()) {
                                                append(" (Other offices: ${company.otherOffices})")
                                            }
                                        }
                                    )
                                }
                                if (company.officeLocations.isNotBlank()) {
                                    SignalRow(
                                        icon = Icons.Filled.CheckCircle,
                                        label = "Locations",
                                        value = company.officeLocations
                                    )
                                }
                            }
                        }
                    }
                }

                if (company.technologies.isNotEmpty()) {
                    item {
                        DetailSectionCard(title = "Technologies (Tap to filter)") {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                company.technologies.forEach { tech ->
                                    AssistChip(
                                        onClick = { onTechTagClick(tech) },
                                        label = { Text(LabelMaps.techLabel(tech)) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (company.howToApply.isNotBlank()) {
                    item {
                        DetailSectionCard(title = "How to Apply") {
                            Text(
                                text = company.howToApply,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                val hasExternalLinks = company.glassdoorUrl.isNotBlank() ||
                    company.valuesUrl.isNotBlank() ||
                    company.cultureUrl.isNotBlank()
                if (hasExternalLinks) {
                    item {
                        DetailSectionCard(title = "Culture & Reviews") {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (company.glassdoorUrl.isNotBlank()) {
                                    OutlinedButton(onClick = { openExternalUrl(context, company.glassdoorUrl) }) {
                                        Icon(Icons.Filled.Reviews, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            if (company.glassdoorRating.isNotBlank()) {
                                                "Glassdoor (${company.glassdoorRating})"
                                            } else {
                                                "Glassdoor"
                                            }
                                        )
                                    }
                                }
                                if (company.valuesUrl.isNotBlank()) {
                                    OutlinedButton(onClick = { openExternalUrl(context, company.valuesUrl) }) {
                                        Text("Values")
                                    }
                                }
                                if (company.cultureUrl.isNotBlank()) {
                                    OutlinedButton(onClick = { openExternalUrl(context, company.cultureUrl) }) {
                                        Text("Culture")
                                    }
                                }
                            }
                        }
                    }
                }

                if (company.sources.isNotEmpty()) {
                    item {
                        DetailSectionCard(title = "Source Attribution") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    company.sources.forEach { src ->
                                        TagPill(
                                            text = src,
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                if (company.updatedAt.isNotBlank()) {
                                    Text(
                                        text = "Profile updated: ${company.updatedAt}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun SignalRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
