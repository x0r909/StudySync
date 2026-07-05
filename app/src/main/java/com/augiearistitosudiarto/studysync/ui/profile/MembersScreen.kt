package com.augiearistitosudiarto.studysync.ui.profile

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.augiearistitosudiarto.studysync.core.ui.components.AppButton
import com.augiearistitosudiarto.studysync.core.ui.components.AppChip
import com.augiearistitosudiarto.studysync.core.ui.components.AvatarImage
import com.augiearistitosudiarto.studysync.core.ui.components.CollectSnackbarError
import com.augiearistitosudiarto.studysync.core.ui.components.EmptyState
import com.augiearistitosudiarto.studysync.core.ui.components.LoadingOverlay
import com.augiearistitosudiarto.studysync.core.ui.theme.Dimens
import com.augiearistitosudiarto.studysync.core.utils.Resource
import com.augiearistitosudiarto.studysync.core.utils.userMessage
import com.augiearistitosudiarto.studysync.data.model.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembersScreen(
    onNavigateBack: () -> Unit,
    viewModel: MembersViewModel = hiltViewModel(),
) {
    val groupState by viewModel.group.collectAsStateWithLifecycle()
    val membersState by viewModel.members.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isCurrentUserAdmin.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme

    CollectSnackbarError(
        errorMessage = error,
        snackbarHostState = snackbarHostState,
        onDismiss = viewModel::clearError,
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Anggota") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        when (val group = groupState) {
            is Resource.Loading -> LoadingOverlay(isLoading = true, modifier = Modifier.padding(padding))
            is Resource.Error -> {
                EmptyState(
                    icon = Icons.Default.Group,
                    title = "Gagal memuat grup",
                    subtitle = group.userMessage("Gagal memuat grup"),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    action = {
                        AppButton(text = "Coba Lagi", onClick = viewModel::refresh)
                    },
                )
            }
            is Resource.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(Dimens.contentPadding),
                ) {
                    val inviteCode = group.data.inviteCode
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Dimens.contentPadding),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Kode Undangan: $inviteCode", style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = {
                                copyToClipboard(context, inviteCode)
                                Toast.makeText(context, "Kode disalin", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Salin")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(Dimens.itemGap))
                    when (val state = membersState) {
                        is Resource.Loading -> LoadingOverlay(isLoading = true)
                        is Resource.Error -> {
                            EmptyState(
                                icon = Icons.Default.Group,
                                title = "Gagal memuat anggota",
                                subtitle = state.userMessage("Gagal memuat anggota"),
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
                                    title = "Belum ada anggota",
                                    subtitle = "Bagikan kode undangan untuk menambah anggota.",
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(Dimens.itemGap)) {
                                    items(state.data, key = { it.uid }) { member ->
                                        MemberRow(
                                            member = member,
                                            isAdmin = group.data.admins.contains(member.uid),
                                            canRemove = isAdmin && member.uid != viewModel.currentUid,
                                            onRemove = { viewModel.removeMember(member.uid) },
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
}

@Composable
private fun MemberRow(
    member: User,
    isAdmin: Boolean,
    canRemove: Boolean,
    onRemove: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.itemGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AvatarImage(photoUrl = member.photoUrl, name = member.name, size = Dimens.avatarLg)
        Spacer(modifier = Modifier.width(Dimens.sectionGap))
        Column(modifier = Modifier.weight(1f)) {
            Text(member.name, style = MaterialTheme.typography.titleMedium)
            Text(member.email, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
        if (isAdmin) {
            AppChip(text = "Admin", color = colors.primary, modifier = Modifier.padding(end = Dimens.itemGap))
        }
        if (canRemove) {
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = colors.error)
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("invite_code", text))
}
