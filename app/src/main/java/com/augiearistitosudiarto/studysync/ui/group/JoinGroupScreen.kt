package com.augiearistitosudiarto.studysync.ui.group

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.augiearistitosudiarto.studysync.core.ui.components.AppButton
import com.augiearistitosudiarto.studysync.core.ui.components.InviteCodeInput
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
    var inviteCode by remember { mutableStateOf("") }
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
            InviteCodeInput(
                code = inviteCode,
                onCodeChange = { inviteCode = it },
                modifier = Modifier.fillMaxWidth(),
            )
            joinState.error?.let {
                Spacer(modifier = Modifier.height(Dimens.sectionGap))
                Text(
                    text = it,
                    color = colors.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(modifier = Modifier.height(Dimens.sectionGapLarge))
            AppButton(
                text = "Gabung",
                onClick = { viewModel.joinGroup(inviteCode) },
                enabled = inviteCode.length == 6 && !joinState.isLoading,
            )
            LoadingOverlay(isLoading = joinState.isLoading)
        }
    }
}
