package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Source
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import com.example.data.SourceRepo
import com.example.data.ThemePreference
import com.example.ui.components.CompanyListCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.TagPill
import com.example.ui.components.openExternalUrl
import com.example.ui.viewmodel.CatalogLoadState
import com.example.ui.viewmodel.MainUiState

@Composable
fun SavedScreen(
    uiState: MainUiState,
    onSelectCompany: (CompanyProfile) -> Unit,
    onToggleCompanySaved: (String) -> Unit,
    onToggleJobSaved: (String) -> Unit,
    onToggleBoardSaved: (String) -> Unit,
    onToggleResourceSaved: (String) -> Unit,
    onThemeChange: (ThemePreference) -> Unit,
    onOpenSources: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ready = uiState.loadState as? CatalogLoadState.Ready ?: return
    val prefs = uiState.preferences

    val savedCompanies = ready.companies.filter { it.id in prefs.savedCompanyIds }
    val savedJobs = ready.jobs.filter { it.id in prefs.savedJobIds }
    val savedBoards = ready.boards.filter { it.id in prefs.savedBoardIds }
    val savedResources = ready.resources.filter { it.id in prefs.savedResourceIds }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Appearance",
                            style = MaterialTheme.typography.titleMedium
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            ThemePreference.entries.forEachIndexed { index, pref ->
                                val (label, icon) = when (pref) {
                                    ThemePreference.SYSTEM -> "System" to Icons.Filled.SettingsBrightness
                                    ThemePreference.LIGHT -> "Light" to Icons.Filled.LightMode
                                    ThemePreference.DARK -> "Dark" to Icons.Filled.DarkMode
                                }
                                SegmentedButton(
                                    selected = prefs.themePreference == pref,
                                    onClick = { onThemeChange(pref) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = ThemePreference.entries.size
                                    ),
                                    icon = {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("theme_btn_${pref.name.lowercase()}")
                                ) {
                                    Text(label)
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenSources,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_sources_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Source,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Source Catalog & Licenses (${ready.sources.size} repos)")
                        }
                    }
                }
            }

            if (prefs.totalSavedCount == 0) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Filled.Bookmark,
                        title = "Nothing saved yet",
                        subtitle = "Tap the bookmark icon on any company, job posting, job board, or nomad guide to keep it handy offline."
                    )
                }
            } else {
                if (savedCompanies.isNotEmpty()) {
                    item {
                        Text(
                            text = "Saved Companies (${savedCompanies.size})",
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                    items(savedCompanies, key = { "sc_${it.id}" }) { company ->
                        CompanyListCard(
                            company = company,
                            isSaved = true,
                            onBookmarkToggle = { onToggleCompanySaved(company.id) },
                            onClick = { onSelectCompany(company) }
                        )
                    }
                }

                if (savedJobs.isNotEmpty()) {
                    item {
                        Text(
                            text = "Saved Jobs (${savedJobs.size})",
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                    items(savedJobs, key = { "sj_${it.id}" }) { job ->
                        JobPostingCard(
                            job = job,
                            isSaved = true,
                            onBookmarkToggle = { onToggleJobSaved(job.id) },
                            onOpenPosting = { openExternalUrl(context, job.url) }
                        )
                    }
                }

                if (savedBoards.isNotEmpty()) {
                    item {
                        Text(
                            text = "Saved Job Boards (${savedBoards.size})",
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                    items(savedBoards, key = { "sb_${it.id}" }) { board ->
                        BoardCard(
                            board = board,
                            isSaved = true,
                            onBookmarkToggle = { onToggleBoardSaved(board.id) },
                            onClick = { openExternalUrl(context, board.url) }
                        )
                    }
                }

                if (savedResources.isNotEmpty()) {
                    item {
                        Text(
                            text = "Saved Guides & Tools (${savedResources.size})",
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                    items(savedResources, key = { "sr_${it.id}" }) { item ->
                        ResourceCard(
                            item = item,
                            isSaved = true,
                            onBookmarkToggle = { onToggleResourceSaved(item.id) },
                            onClick = { openExternalUrl(context, item.url) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourcesCatalogScreen(
    sources: List<SourceRepo>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Source Catalog & Licenses") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("sources_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Remote Work Sources — 19 Repositories",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Original upstream repositories remain authoritative. Five repositories declare OSI/Creative Commons licenses (Apache-2.0, MIT, CC-BY-SA-4.0); others were included with maintainer permission. Tap any entry to inspect upstream.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                items(sources, key = { it.name }) { repo ->
                    Card(
                        onClick = { openExternalUrl(context, repo.upstreamUrl) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("source_repo_${repo.name}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = repo.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = "Open ${repo.upstreamName}",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Upstream: ${repo.upstreamName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val hasDeclaredLicense = !repo.license.contains("No license", ignoreCase = true)
                                TagPill(
                                    text = repo.license,
                                    containerColor = if (hasDeclaredLicense) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    contentColor = if (hasDeclaredLicense) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                if (repo.includedInBundle) {
                                    TagPill(
                                        text = "Indexed in App",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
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
