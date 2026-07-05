package com.augiearistitosudiarto.studysync.ui.board

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import com.augiearistitosudiarto.studysync.core.ui.components.CollectSnackbarError
import com.augiearistitosudiarto.studysync.core.ui.components.AppButton
import com.augiearistitosudiarto.studysync.core.ui.components.AppChip
import com.augiearistitosudiarto.studysync.core.ui.components.AvatarImage
import com.augiearistitosudiarto.studysync.core.ui.components.EmptyState
import com.augiearistitosudiarto.studysync.core.ui.components.LoadingOverlay
import com.augiearistitosudiarto.studysync.core.ui.components.PriorityBadge
import com.augiearistitosudiarto.studysync.core.ui.components.color
import com.augiearistitosudiarto.studysync.core.ui.theme.Dimens
import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.core.utils.isOverdue
import com.augiearistitosudiarto.studysync.core.utils.toDisplayDate
import com.augiearistitosudiarto.studysync.data.model.ColumnWithTasks
import com.augiearistitosudiarto.studysync.data.model.Task
import com.augiearistitosudiarto.studysync.data.model.User
import com.augiearistitosudiarto.studysync.ui.task.CreateTaskSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KanbanBoardScreen(
    onNavigateBack: () -> Unit,
    onNavigateToMembers: () -> Unit,
    onNavigateToTaskDetail: (columnId: String, taskId: String) -> Unit,
    viewModel: BoardViewModel = hiltViewModel(),
) {
    val boardState by viewModel.boardState.collectAsStateWithLifecycle()
    val groupState by viewModel.group.collectAsStateWithLifecycle()
    val members by viewModel.members.collectAsStateWithLifecycle()
    val showCreateSheet by viewModel.showCreateTaskSheet.collectAsStateWithLifecycle()
    val isCreatingTask by viewModel.isCreatingTask.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var moveDialogTask by remember { mutableStateOf<Pair<Task, String>?>(null) }
    var showAddColumnDialog by remember { mutableStateOf(false) }
    var newColumnName by remember { mutableStateOf("") }
    var isRefreshing by remember { mutableStateOf(false) }

    val columns = (boardState as? Resource.Success)?.data.orEmpty()

    CollectSnackbarError(
        errorMessage = error,
        snackbarHostState = snackbarHostState,
        onDismiss = viewModel::clearError,
    )

    LaunchedEffect(groupState, boardState) {
        if (groupState !is Resource.Loading && boardState !is Resource.Loading) {
            isRefreshing = false
        }
    }

    val groupName = (groupState as? Resource.Success)?.data?.name ?: "Board"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(groupName, style = MaterialTheme.typography.titleLarge)
                        MemberAvatarRow(members = members)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToMembers) {
                        Icon(Icons.Default.Group, contentDescription = "Anggota")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        when (val state = groupState) {
            is Resource.Loading -> LoadingOverlay(isLoading = true)
            is Resource.Error -> {
                EmptyState(
                    icon = Icons.Default.Group,
                    title = "Gagal memuat board",
                    subtitle = state.message,
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize(),
                    action = {
                        AppButton(text = "Coba Lagi", onClick = viewModel::refresh)
                    },
                )
            }
            is Resource.Success -> {
                when (val board = boardState) {
                    is Resource.Loading -> LoadingOverlay(
                        isLoading = true,
                        modifier = Modifier.padding(padding),
                    )
                    is Resource.Error -> {
                        EmptyState(
                            icon = Icons.Default.Group,
                            title = "Gagal memuat kolom",
                            subtitle = board.message,
                            modifier = Modifier
                                .padding(padding)
                                .fillMaxSize(),
                            action = {
                                AppButton(text = "Coba Lagi", onClick = viewModel::refresh)
                            },
                        )
                    }
                    is Resource.Success -> {
                        PullToRefreshBox(
                            isRefreshing = isRefreshing,
                            onRefresh = {
                                isRefreshing = true
                                viewModel.refresh()
                            },
                            modifier = Modifier
                                .padding(padding)
                                .fillMaxHeight(),
                        ) {
                            LazyRow(
                                contentPadding = PaddingValues(
                                    horizontal = Dimens.contentPadding,
                                    vertical = Dimens.itemGap,
                                ),
                                horizontalArrangement = Arrangement.spacedBy(Dimens.contentPadding),
                            ) {
                                items(board.data, key = { it.column.id }) { columnWithTasks ->
                                    ColumnCard(
                                        columnWithTasks = columnWithTasks,
                                        members = members,
                                        onAddTask = { viewModel.openCreateTaskSheet(columnWithTasks.column.id) },
                                        onTaskClick = { task ->
                                            onNavigateToTaskDetail(columnWithTasks.column.id, task.id)
                                        },
                                        onTaskLongClick = { task ->
                                            moveDialogTask = task to columnWithTasks.column.id
                                        },
                                        onDeleteColumn = { viewModel.deleteColumn(columnWithTasks.column.id) },
                                    )
                                }
                                item {
                                    OutlinedCard(
                                        modifier = Modifier
                                            .width(Dimens.kanbanColumnWidth)
                                            .height(200.dp)
                                            .clickable { showAddColumnDialog = true },
                                        shape = MaterialTheme.shapes.large,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(Dimens.contentPadding),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Add, contentDescription = null)
                                                Spacer(modifier = Modifier.width(Dimens.itemGap))
                                                Text("Tambah Kolom")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    showCreateSheet?.let { columnId ->
        CreateTaskSheet(
            members = members,
            isLoading = isCreatingTask,
            errorMessage = error,
            onDismiss = { viewModel.closeCreateTaskSheet() },
            onCreate = { title, description, assignee, priority, deadline ->
                viewModel.createTask(columnId, title, description, assignee, priority, deadline)
            },
        )
    }

    moveDialogTask?.let { (task, fromColumnId) ->
        AlertDialog(
            onDismissRequest = { moveDialogTask = null },
            title = { Text("Pindahkan ke kolom") },
            text = {
                Column {
                    columns.filter { it.column.id != fromColumnId }.forEach { col ->
                        TextButton(
                            onClick = {
                                viewModel.moveTask(task, fromColumnId, col.column.id)
                                moveDialogTask = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(col.column.name)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { moveDialogTask = null }) { Text("Batal") }
            },
        )
    }

    if (showAddColumnDialog) {
        AlertDialog(
            onDismissRequest = { showAddColumnDialog = false },
            title = { Text("Tambah Kolom") },
            text = {
                OutlinedTextField(
                    value = newColumnName,
                    onValueChange = { newColumnName = it },
                    label = { Text("Nama Kolom") },
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.addColumn(newColumnName)
                    newColumnName = ""
                    showAddColumnDialog = false
                }) { Text("Tambah") }
            },
            dismissButton = {
                TextButton(onClick = { showAddColumnDialog = false }) { Text("Batal") }
            },
        )
    }
}

@Composable
private fun MemberAvatarRow(members: List<User>) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy((-8).dp),
    ) {
        members.take(4).forEach { member ->
            AvatarImage(
                photoUrl = member.photoUrl,
                name = member.name,
                size = Dimens.avatarSm,
                modifier = Modifier.border(1.dp, colors.surface, CircleShape),
            )
        }
        if (members.size > 4) {
            Text(
                text = "+${members.size - 4}",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}

@Composable
fun ColumnCard(
    columnWithTasks: ColumnWithTasks,
    members: List<User>,
    onAddTask: () -> Unit,
    onTaskClick: (Task) -> Unit,
    onTaskLongClick: (Task) -> Unit,
    onDeleteColumn: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.width(Dimens.kanbanColumnWidth),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
    ) {
        Column(modifier = Modifier.padding(Dimens.sectionGap)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(columnWithTasks.column.name, style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppChip(
                        text = "${columnWithTasks.tasks.size}",
                        color = colors.primary,
                    )
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = null)
                        }
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text("Hapus Kolom") },
                                onClick = {
                                    menuExpanded = false
                                    onDeleteColumn()
                                },
                            )
                        }
                    }
                }
            }
            TextButton(onClick = onAddTask) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Tambah Tugas")
            }
            LazyColumn(
                modifier = Modifier.height(400.dp),
                verticalArrangement = Arrangement.spacedBy(Dimens.itemGap),
            ) {
                if (columnWithTasks.tasks.isEmpty()) {
                    item {
                        Text(
                            text = "Belum ada tugas",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(Dimens.itemGap),
                        )
                    }
                }
                items(columnWithTasks.tasks, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        members = members,
                        onClick = { onTaskClick(task) },
                        onLongClick = { onTaskLongClick(task) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun TaskCard(
    task: Task,
    members: List<User>,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val assignee = members.find { it.uid == task.assignedTo }
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline.copy(alpha = 0.2f)),
    ) {
        Row {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(80.dp)
                    .background(task.priority.color()),
            )
            Column(modifier = Modifier.padding(Dimens.sectionGap)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                )
                Spacer(modifier = Modifier.height(Dimens.itemGap))
                PriorityBadge(priority = task.priority)
                assignee?.let { user ->
                    Spacer(modifier = Modifier.height(Dimens.itemGap))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarImage(photoUrl = user.photoUrl, name = user.name, size = Dimens.avatarSm)
                        Spacer(modifier = Modifier.width(Dimens.itemGap))
                        Text(user.name, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                task.deadline?.let { deadline ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if (deadline.isOverdue()) colors.error
                            else colors.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = deadline.toDisplayDate(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (deadline.isOverdue()) colors.error
                            else colors.onSurfaceVariant,
                        )
                    }
                }
                if (task.attachments.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${task.attachments.size}", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
