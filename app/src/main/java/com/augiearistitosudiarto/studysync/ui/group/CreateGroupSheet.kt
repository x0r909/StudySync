package com.augiearistitosudiarto.studysync.ui.group

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.augiearistitosudiarto.studysync.core.ui.components.AppButton
import com.augiearistitosudiarto.studysync.core.ui.components.AppTextField
import com.augiearistitosudiarto.studysync.core.ui.components.LoadingOverlay
import com.augiearistitosudiarto.studysync.core.ui.theme.Dimens
import com.augiearistitosudiarto.studysync.core.ui.theme.GroupColorOptions
import com.augiearistitosudiarto.studysync.core.utils.toComposeColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGroupSheet(
    onDismiss: () -> Unit,
    onGroupCreated: (String) -> Unit,
    viewModel: GroupViewModel = hiltViewModel(),
) {
    val createState by viewModel.createGroupState.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(GroupColorOptions.first()) }
    val sheetState = rememberModalBottomSheetState()
    val colors = MaterialTheme.colorScheme

    LaunchedEffect(createState.successGroup) {
        createState.successGroup?.let { group ->
            viewModel.clearCreateState()
            onGroupCreated(group.id)
            onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.screenPadding)
                .padding(bottom = 32.dp),
        ) {
            Text(
                text = "Buat Grup Baru",
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(modifier = Modifier.height(Dimens.contentPadding))
            AppTextField(
                value = name,
                onValueChange = { name = it },
                label = "Nama Grup",
            )
            Spacer(modifier = Modifier.height(Dimens.sectionGap))
            AppTextField(
                value = description,
                onValueChange = { description = it },
                label = "Deskripsi",
                singleLine = false,
                minLines = 3,
            )
            Spacer(modifier = Modifier.height(Dimens.contentPadding))
            Text(text = "Warna Grup", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(Dimens.itemGap))
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.sectionGap)) {
                GroupColorOptions.forEach { hex ->
                    val color = hex.toComposeColor()
                    val isSelected = selectedColor == hex
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(color)
                            .then(
                                if (isSelected) {
                                    Modifier.border(3.dp, colors.primary, CircleShape)
                                } else {
                                    Modifier
                                },
                            )
                            .clickable { selectedColor = hex },
                    )
                }
            }
            createState.error?.let {
                Spacer(modifier = Modifier.height(Dimens.itemGap))
                Text(text = it, color = colors.error)
            }
            Spacer(modifier = Modifier.height(Dimens.sectionGapLarge))
            AppButton(
                text = "Buat Grup",
                onClick = { viewModel.createGroup(name, description, selectedColor) },
                enabled = name.isNotBlank() && !createState.isLoading,
            )
            LoadingOverlay(isLoading = createState.isLoading)
        }
    }
}
