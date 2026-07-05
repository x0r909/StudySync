package com.augiearistitosudiarto.studysync.ui.task

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.augiearistitosudiarto.studysync.core.ui.components.AppButton
import com.augiearistitosudiarto.studysync.core.ui.components.AppButtonVariant
import com.augiearistitosudiarto.studysync.core.ui.components.AppTextField
import com.augiearistitosudiarto.studysync.core.ui.components.AssigneePicker
import com.augiearistitosudiarto.studysync.core.ui.components.AvatarImage
import com.augiearistitosudiarto.studysync.core.ui.components.CollectSnackbarError
import com.augiearistitosudiarto.studysync.core.ui.components.EmptyState
import com.augiearistitosudiarto.studysync.core.ui.components.LoadingOverlay
import com.augiearistitosudiarto.studysync.core.ui.theme.Dimens
import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.core.utils.toDisplayDate
import com.augiearistitosudiarto.studysync.data.model.Task
import com.augiearistitosudiarto.studysync.data.model.TaskPriority
import com.augiearistitosudiarto.studysync.data.model.User
import com.google.firebase.Timestamp
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: TaskViewModel = hiltViewModel(),
) {
    val taskState by viewModel.task.collectAsStateWithLifecycle()
    val members by viewModel.members.collectAsStateWithLifecycle()
    val uploadProgress by viewModel.uploadProgress.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var editableTask by remember { mutableStateOf<Task?>(null) }
    var isFormDirty by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        uri?.let {
            val filename = "attachment_${System.currentTimeMillis()}"
            viewModel.uploadAttachment(it, filename)
        }
    }

    LaunchedEffect((taskState as? Resource.Success)?.data?.id) {
        (taskState as? Resource.Success)?.data?.let { loaded ->
            if (!isFormDirty) {
                editableTask = loaded
            }
        }
    }

    CollectSnackbarError(
        errorMessage = error,
        snackbarHostState = snackbarHostState,
        onDismiss = viewModel::clearError,
    )

    LaunchedEffect(Unit) {
        viewModel.deleted.collect { onNavigateBack() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Tugas") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {},
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        when (val state = taskState) {
            is Resource.Loading -> LoadingOverlay(isLoading = true)
            is Resource.Error -> {
                EmptyState(
                    icon = Icons.Default.InsertDriveFile,
                    title = "Gagal memuat tugas",
                    subtitle = state.message,
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize(),
                    action = {
                        AppButton(text = "Coba Lagi", onClick = viewModel::reload)
                    },
                )
            }
            is Resource.Success -> {
                editableTask?.let { task ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .verticalScroll(rememberScrollState())
                            .padding(Dimens.contentPadding),
                    ) {
                        AppTextField(
                            value = task.title,
                            onValueChange = {
                                isFormDirty = true
                                editableTask = task.copy(title = it)
                            },
                            label = "Judul",
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        AppTextField(
                            value = task.description,
                            onValueChange = {
                                isFormDirty = true
                                editableTask = task.copy(description = it)
                            },
                            label = "Deskripsi",
                            singleLine = false,
                            minLines = 3,
                        )
                        Spacer(modifier = Modifier.height(Dimens.sectionGap))
                        Text("Assignee", style = MaterialTheme.typography.titleMedium)
                        AssigneePicker(
                            members = members,
                            selectedUid = task.assignedTo,
                            onSelect = {
                                isFormDirty = true
                                editableTask = task.copy(assignedTo = it)
                            },
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Prioritas", style = MaterialTheme.typography.titleMedium)
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            TaskPriority.entries.forEachIndexed { index, p ->
                                SegmentedButton(
                                    selected = task.priority == p,
                                    onClick = {
                                        isFormDirty = true
                                        editableTask = task.copy(priority = p)
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(index, TaskPriority.entries.size),
                                ) {
                                    Text(
                                        when (p) {
                                            TaskPriority.LOW -> "Rendah"
                                            TaskPriority.MEDIUM -> "Sedang"
                                            TaskPriority.HIGH -> "Tinggi"
                                        },
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Deadline", style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showDatePicker = true }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(task.deadline?.toDisplayDate() ?: "Pilih tanggal")
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Lampiran", style = MaterialTheme.typography.titleMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(task.attachments) { url ->
                                AttachmentThumbnail(url = url, onClick = {
                                    context.startActivity(openAttachmentIntent(url))
                                })
                            }
                            item {
                                OutlinedButton(onClick = { filePicker.launch("*/*") }) {
                                    Icon(Icons.Default.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Tambah")
                                }
                            }
                        }
                        uploadProgress?.let { progress ->
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                        }
                        Spacer(modifier = Modifier.height(Dimens.sectionGapLarge))
                        AppButton(
                            text = "Simpan",
                            onClick = { viewModel.updateTask(task) },
                        )
                        Spacer(modifier = Modifier.height(Dimens.sectionGapLarge))
                        Divider()
                        Spacer(modifier = Modifier.height(Dimens.contentPadding))
                        AppButton(
                            text = "Hapus Tugas",
                            onClick = { showDeleteDialog = true },
                            variant = AppButtonVariant.Destructive,
                        )
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Tugas") },
            text = { Text("Yakin ingin menghapus tugas ini?") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteTask()
                }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") }
            },
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = editableTask?.deadline?.toDate()?.time,
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        editableTask = editableTask?.copy(deadline = Timestamp(Date(millis)))
                        isFormDirty = true
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun AttachmentThumbnail(url: String, onClick: () -> Unit) {
    val isImage = url.contains(Regex("\\.(jpg|jpeg|png|gif|webp)", RegexOption.IGNORE_CASE))
    Card(
        modifier = Modifier
            .size(80.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
    ) {
        if (isImage) {
            AsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Default.InsertDriveFile, contentDescription = null)
                Text(
                    text = url.substringAfterLast("/").take(8),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}
