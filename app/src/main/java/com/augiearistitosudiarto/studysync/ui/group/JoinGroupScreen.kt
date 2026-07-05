package com.augiearistitosudiarto.studysync.ui.group

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.augiearistitosudiarto.studysync.core.ui.components.AppButton
import com.augiearistitosudiarto.studysync.core.ui.components.AppTextField
import com.augiearistitosudiarto.studysync.core.ui.components.LoadingOverlay
import com.augiearistitosudiarto.studysync.core.ui.theme.Dimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JoinGroupScreen(
    onNavigateBack: () -> Unit,
    onJoined: (String) -> Unit,
    viewModel: GroupViewModel = hiltViewModel(),
) {
    val joinState by viewModel.joinGroupState.collectAsStateWithLifecycle()
    val codeChars = remember { mutableStateOf(List(6) { "" }) }
    val focusRequesters = remember { List(6) { FocusRequester() } }
    val colors = MaterialTheme.colorScheme

    LaunchedEffect(joinState.successGroup) {
        joinState.successGroup?.let { group ->
            viewModel.clearJoinState()
            onJoined(group.id)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gabung Grup") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(Dimens.screenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Masukkan kode undangan 6 karakter",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = colors.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(Dimens.sectionGapLarge))
            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens.itemGap),
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                codeChars.value.forEachIndexed { index, char ->
                    AppTextField(
                        value = char,
                        onValueChange = { value ->
                            val input = value.uppercase().take(1)
                            val newList = codeChars.value.toMutableList()
                            newList[index] = input
                            codeChars.value = newList
                            if (input.isNotEmpty() && index < 5) {
                                focusRequesters[index + 1].requestFocus()
                            }
                        },
                        label = "",
                        modifier = Modifier
                            .width(48.dp)
                            .focusRequester(focusRequesters[index]),
                        singleLine = true,
                        fillMaxWidth = false,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    )
                }
            }
            joinState.error?.let {
                Spacer(modifier = Modifier.height(Dimens.sectionGap))
                Text(text = it, color = colors.error)
            }
            Spacer(modifier = Modifier.height(Dimens.sectionGapLarge))
            val fullCode = codeChars.value.joinToString("")
            AppButton(
                text = "Gabung",
                onClick = { viewModel.joinGroup(fullCode) },
                enabled = fullCode.length == 6 && !joinState.isLoading,
            )
            LoadingOverlay(isLoading = joinState.isLoading)
        }
    }
}
