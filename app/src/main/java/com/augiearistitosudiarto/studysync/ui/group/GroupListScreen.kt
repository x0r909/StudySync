package com.augiearistitosudiarto.studysync.ui.group

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.augiearistitosudiarto.studysync.core.ui.components.AppButton
import com.augiearistitosudiarto.studysync.core.ui.components.AppChip
import com.augiearistitosudiarto.studysync.core.ui.components.AvatarImage
import com.augiearistitosudiarto.studysync.core.ui.components.EmptyState
import com.augiearistitosudiarto.studysync.core.ui.components.LoadingOverlay
import com.augiearistitosudiarto.studysync.core.ui.components.ScreenScaffold
import com.augiearistitosudiarto.studysync.core.ui.theme.Dimens
import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.core.utils.toComposeColor
import com.augiearistitosudiarto.studysync.core.utils.toRelativeString
import com.augiearistitosudiarto.studysync.data.model.Group

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupListScreen(
    onNavigateToBoard: (String) -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToJoinGroup: () -> Unit,
    onShowCreateGroup: () -> Unit,
    viewModel: GroupViewModel = hiltViewModel(),
) {
    val groupsState by viewModel.groups.collectAsStateWithLifecycle()
    val snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() }
    var isRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(groupsState) {
        if (groupsState !is Resource.Loading) {
            isRefreshing = false
        }
    }

    ScreenScaffold(
        title = "StudySync",
        snackbarHostState = snackbarHostState,
        actions = {
            TextButton(onClick = onNavigateToJoinGroup) {
                Text("Gabung Grup")
            }
            IconButton(onClick = onNavigateToProfile) {
                AvatarImage(photoUrl = null, name = "U", size = Dimens.avatarMd)
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onShowCreateGroup) {
                Icon(Icons.Default.Add, contentDescription = "Buat Grup")
            }
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                isRefreshing = true
                viewModel.refresh()
            },
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            when (val state = groupsState) {
                is Resource.Loading -> LoadingOverlay(isLoading = true)
                is Resource.Error -> {
                    EmptyState(
                        icon = Icons.Default.Group,
                        title = "Gagal memuat",
                        subtitle = state.message,
                        modifier = Modifier.fillMaxSize(),
                        action = {
                            AppButton(text = "Coba Lagi", onClick = viewModel::refresh)
                        },
                    )
                }
                is Resource.Success -> {
                    if (state.data.isEmpty()) {
                        EmptyState(
                            icon = Icons.Default.Group,
                            title = "Belum ada grup",
                            subtitle = "Buat atau gabung grup pertamamu!",
                            modifier = Modifier.fillMaxSize(),
                            action = {
                                AppButton(text = "Buat Grup", onClick = onShowCreateGroup)
                            },
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(Dimens.contentPadding),
                            verticalArrangement = Arrangement.spacedBy(Dimens.sectionGap),
                        ) {
                            items(state.data, key = { it.id }) { group ->
                                GroupCard(
                                    group = group,
                                    onClick = { onNavigateToBoard(group.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupCard(
    group: Group,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(100.dp)
                    .background(group.color.toComposeColor()),
            )
            Column(modifier = Modifier.padding(Dimens.contentPadding)) {
                Text(text = group.name, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(Dimens.itemGap / 2))
                Text(
                    text = group.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    color = colors.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(Dimens.itemGap))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Dimens.itemGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppChip(
                        text = "${group.members.size} anggota",
                        color = colors.primary,
                    )
                    Text(
                        text = group.updatedAt.toRelativeString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
