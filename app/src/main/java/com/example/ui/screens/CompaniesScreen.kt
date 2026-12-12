package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CompanyProfile
import com.example.data.LabelMaps
import com.example.ui.components.CompanyListCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.SearchInputBar
import com.example.ui.viewmodel.MainUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CompaniesScreen(
    uiState: MainUiState,
    onQueryChange: (String) -> Unit,
    onRegionToggle: (String?) -> Unit,
    onPolicyToggle: (String?) -> Unit,
    onTechToggle: (String?) -> Unit,
    onSizeToggle: (String?) -> Unit,
    onToggleRemoteLed: () -> Unit,
    onToggleGlobalPay: () -> Unit,
    onClearFilters: () -> Unit,
    onBookmarkToggle: (String) -> Unit,
    onSelectCompany: (CompanyProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    var showFilterSheet by remember { mutableStateOf(false) }
    val filters = uiState.companyFilters

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SearchInputBar(
                        query = filters.query,
                        onQueryChange = onQueryChange,
                        placeholder = "Search companies, stacks, HQ…",
                        testTag = "companies_search_input",
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = { showFilterSheet = true },
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("companies_filter_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FilterList,
                            contentDescription = "Open company filters",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (filters.activeFilterCount > 0) {
                                "Filters (${filters.activeFilterCount})"
                            } else {
                                "Filter"
                            }
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = filters.onlyRemoteLed,
                            onClick = onToggleRemoteLed,
                            label = { Text("Remote-Led") },
                            modifier = Modifier.testTag("filter_remote_led")
                        )
                    }
                    item {
                        FilterChip(
                            selected = filters.onlyGlobalPay,
                            onClick = onToggleGlobalPay,
                            label = { Text("Global Pay") },
                            modifier = Modifier.testTag("filter_global_pay")
                        )
                    }
                    items(LabelMaps.remotePolicies.entries.toList(), key = { it.key }) { (key, label) ->
                        FilterChip(
                            selected = filters.remotePolicy == key,
                            onClick = { onPolicyToggle(key) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("filter_policy_$key")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = buildString {
                            append("${uiState.filteredCompanies.size} companies")
                            if (filters.technology != null) {
                                append(" · ${LabelMaps.techLabel(filters.technology)}")
                            }
                            if (filters.region != null) {
                                append(" · ${LabelMaps.regionLabel(filters.region)}")
                            }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (filters.activeFilterCount > 0 || filters.query.isNotEmpty()) {
                        TextButton(
                            onClick = onClearFilters,
                            modifier = Modifier.testTag("clear_company_filters")
                        ) {
                            Text("Reset")
                        }
                    }
                }
            }

            if (uiState.filteredCompanies.isEmpty()) {
                EmptyStatePanel(
                    icon = Icons.Filled.Apartment,
                    title = "No matching companies",
                    subtitle = "Try clearing a region, policy, or tech stack filter."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.filteredCompanies, key = { it.id }) { company ->
                        CompanyListCard(
                            company = company,
                            isSaved = company.id in uiState.preferences.savedCompanyIds,
                            onBookmarkToggle = { onBookmarkToggle(company.id) },
                            onClick = { onSelectCompany(company) }
                        )
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(onDismissRequest = { showFilterSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Filter Companies", style = MaterialTheme.typography.headlineSmall)
                    TextButton(onClick = onClearFilters) { Text("Reset all") }
                }

                Text("Region", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LabelMaps.regions.forEach { (key, label) ->
                        FilterChip(
                            selected = filters.region == key,
                            onClick = { onRegionToggle(key) },
                            label = { Text(label) }
                        )
                    }
                }

                Text("Remote Policy", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LabelMaps.remotePolicies.forEach { (key, label) ->
                        FilterChip(
                            selected = filters.remotePolicy == key,
                            onClick = { onPolicyToggle(key) },
                            label = { Text(label) }
                        )
                    }
                }

                Text("Company Size", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LabelMaps.companySizes.forEach { (key, label) ->
                        FilterChip(
                            selected = filters.companySize == key,
                            onClick = { onSizeToggle(key) },
                            label = { Text(label) }
                        )
                    }
                }

                Text("Technology Stack", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LabelMaps.technologies.forEach { (key, label) ->
                        FilterChip(
                            selected = filters.technology == key,
                            onClick = { onTechToggle(key) },
                            label = { Text(label) }
                        )
                    }
                }

                Button(
                    onClick = { showFilterSheet = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Text("Show ${uiState.filteredCompanies.size} Companies")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
