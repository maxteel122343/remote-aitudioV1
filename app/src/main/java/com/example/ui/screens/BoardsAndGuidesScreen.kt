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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.JobBoard
import com.example.data.ResourceItem
import com.example.ui.components.BookmarkIconButton
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.SearchInputBar
import com.example.ui.components.TagPill
import com.example.ui.components.openExternalUrl
import com.example.ui.viewmodel.ExploreSegment
import com.example.ui.viewmodel.MainUiState

@Composable
fun BoardsAndGuidesScreen(
    uiState: MainUiState,
    onSegmentSelect: (ExploreSegment) -> Unit,
    onQueryChange: (String) -> Unit,
    onBoardCategorySelect: (String) -> Unit,
    onResourceCategorySelect: (String) -> Unit,
    onBookmarkBoard: (String) -> Unit,
    onBookmarkResource: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val filters = uiState.exploreFilters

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
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = filters.segment == ExploreSegment.BOARDS,
                        onClick = { onSegmentSelect(ExploreSegment.BOARDS) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("segment_boards")
                    ) {
                        Text("Job Boards (${uiState.filteredBoards.size})")
                    }
                    SegmentedButton(
                        selected = filters.segment == ExploreSegment.RESOURCES,
                        onClick = { onSegmentSelect(ExploreSegment.RESOURCES) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("segment_resources")
                    ) {
                        Text("Playbook & Guides (${uiState.filteredResources.size})")
                    }
                }

                SearchInputBar(
                    query = filters.query,
                    onQueryChange = onQueryChange,
                    placeholder = if (filters.segment == ExploreSegment.BOARDS) {
                        "Search boards, aggregators, freelance…"
                    } else {
                        "Search articles, tools, nomad guides, visas…"
                    },
                    testTag = "explore_search_input"
                )

                val categories = if (filters.segment == ExploreSegment.BOARDS) {
                    uiState.boardCategories
                } else {
                    uiState.resourceCategories
                }
                val selectedCat = if (filters.segment == ExploreSegment.BOARDS) {
                    filters.boardCategory
                } else {
                    filters.resourceCategory
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories, key = { it }) { cat ->
                        FilterChip(
                            selected = selectedCat == cat,
                            onClick = {
                                if (filters.segment == ExploreSegment.BOARDS) {
                                    onBoardCategorySelect(cat)
                                } else {
                                    onResourceCategorySelect(cat)
                                }
                            },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            if (filters.segment == ExploreSegment.BOARDS) {
                if (uiState.filteredBoards.isEmpty()) {
                    EmptyStatePanel(
                        icon = Icons.Filled.Explore,
                        title = "No job boards found",
                        subtitle = "Try another keyword or choose All categories."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.filteredBoards, key = { it.id }) { board ->
                            BoardCard(
                                board = board,
                                isSaved = board.id in uiState.preferences.savedBoardIds,
                                onBookmarkToggle = { onBookmarkBoard(board.id) },
                                onClick = { openExternalUrl(context, board.url) }
                            )
                        }
                    }
                }
            } else {
                if (uiState.filteredResources.isEmpty()) {
                    EmptyStatePanel(
                        icon = Icons.Filled.MenuBook,
                        title = "No guides or tools found",
                        subtitle = "Try another keyword or choose All categories."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.filteredResources, key = { it.id }) { item ->
                            ResourceCard(
                                item = item,
                                isSaved = item.id in uiState.preferences.savedResourceIds,
                                onBookmarkToggle = { onBookmarkResource(item.id) },
                                onClick = { openExternalUrl(context, item.url) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BoardCard(
    board: JobBoard,
    isSaved: Boolean,
    onBookmarkToggle: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("board_card_${board.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = board.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = board.url.removePrefix("https://").removePrefix("http://").removeSuffix("/"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BookmarkIconButton(
                    isSaved = isSaved,
                    onToggle = onBookmarkToggle,
                    itemLabel = board.name,
                    testTag = "bookmark_board_${board.id}"
                )
            }

            if (board.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = board.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    TagPill(
                        text = board.category,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    board.sources.take(2).forEach { src ->
                        TagPill(text = src)
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = "Open ${board.name}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun ResourceCard(
    item: ResourceItem,
    isSaved: Boolean,
    onBookmarkToggle: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("resource_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = item.url.removePrefix("https://").removePrefix("http://").removeSuffix("/"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BookmarkIconButton(
                    isSaved = isSaved,
                    onToggle = onBookmarkToggle,
                    itemLabel = item.title,
                    testTag = "bookmark_resource_${item.id}"
                )
            }

            if (item.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TagPill(
                        text = item.category,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (item.source.isNotBlank()) {
                        TagPill(text = item.source)
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = "Open ${item.title}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
