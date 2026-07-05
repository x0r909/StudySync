package com.augiearistitosudiarto.studysync.ui.task

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.augiearistitosudiarto.studysync.core.ui.components.AppButton
import com.augiearistitosudiarto.studysync.core.ui.components.AppTextField
import com.augiearistitosudiarto.studysync.core.ui.components.AssigneePicker
import com.augiearistitosudiarto.studysync.core.ui.components.LoadingOverlay
import com.augiearistitosudiarto.studysync.core.ui.theme.Dimens
import com.augiearistitosudiarto.studysync.core.utils.toDisplayDate
import com.augiearistitosudiarto.studysync.data.model.TaskPriority
import com.augiearistitosudiarto.studysync.data.model.User
import com.google.firebase.Timestamp
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTaskSheet(
    members: List<User>,
    onDismiss: () -> Unit,
    onCreate: (
        title: String,
        description: String,
        assignedTo: String?,
        priority: TaskPriority,
        deadline: Timestamp?,
    ) -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedAssignee by remember { mutableStateOf<String?>(null) }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var deadline by remember { mutableStateOf<Timestamp?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val colors = MaterialTheme.colorScheme

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.screenPadding)
                .padding(bottom = 32.dp),
        ) {
            Text("Buat Tugas Baru", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(Dimens.contentPadding))
            AppTextField(value = title, onValueChange = { title = it }, label = "Judul")
            Spacer(modifier = Modifier.height(Dimens.sectionGap))
            AppTextField(
                value = description,
                onValueChange = { description = it },
                label = "Deskripsi",
                singleLine = false,
                minLines = 3,
            )
            Spacer(modifier = Modifier.height(Dimens.contentPadding))
            Text("Assignee", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(Dimens.itemGap))
            AssigneePicker(
                members = members,
                selectedUid = selectedAssignee,
                onSelect = { selectedAssignee = it },
            )
            Spacer(modifier = Modifier.height(Dimens.contentPadding))
            Text("Prioritas", style = MaterialTheme.typography.titleMedium)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                TaskPriority.entries.forEachIndexed { index, p ->
                    SegmentedButton(
                        selected = priority == p,
                        onClick = { priority = p },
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
            Spacer(modifier = Modifier.height(Dimens.contentPadding))
            OutlinedButton(onClick = { showDatePicker = true }) {
                Icon(Icons.Default.CalendarToday, contentDescription = null)
                Spacer(modifier = Modifier.width(Dimens.itemGap))
                Text(deadline?.toDisplayDate() ?: "Pilih Deadline")
            }
            errorMessage?.let {
                Spacer(modifier = Modifier.height(Dimens.itemGap))
                Text(text = it, color = colors.error)
            }
            Spacer(modifier = Modifier.height(Dimens.sectionGapLarge))
            AppButton(
                text = "Buat Tugas",
                onClick = { onCreate(title, description, selectedAssignee, priority, deadline) },
                enabled = title.isNotBlank() && !isLoading,
            )
            LoadingOverlay(isLoading = isLoading)
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        deadline = Timestamp(Date(it))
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
