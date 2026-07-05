package com.augiearistitosudiarto.studysync.ui.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.augiearistitosudiarto.studysync.core.ui.components.AppButton
import com.augiearistitosudiarto.studysync.core.ui.components.AppButtonVariant
import com.augiearistitosudiarto.studysync.core.ui.components.AppTextField
import com.augiearistitosudiarto.studysync.core.ui.components.AvatarImage
import com.augiearistitosudiarto.studysync.core.ui.components.CollectSnackbarError
import com.augiearistitosudiarto.studysync.core.ui.components.EmptyState
import com.augiearistitosudiarto.studysync.core.ui.components.LoadingOverlay
import com.augiearistitosudiarto.studysync.core.ui.theme.Dimens
import com.augiearistitosudiarto.studysync.core.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val userState by viewModel.user.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var name by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var profileInitialized by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri -> photoUri = uri }

    LaunchedEffect(userState) {
        if (userState is Resource.Success && !profileInitialized) {
            name = (userState as Resource.Success).data.name
            profileInitialized = true
        }
    }

    CollectSnackbarError(
        errorMessage = error,
        snackbarHostState = snackbarHostState,
        onDismiss = viewModel::clearError,
    )

    LaunchedEffect(Unit) {
        viewModel.loggedOut.collect { onLoggedOut() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profil") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        when (val state = userState) {
            is Resource.Loading -> LoadingOverlay(isLoading = true)
            is Resource.Error -> {
                EmptyState(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    title = "Gagal memuat profil",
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
                val user = state.data
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(Dimens.screenPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AvatarImage(
                        photoUrl = photoUri?.toString() ?: user.photoUrl,
                        name = name.ifBlank { user.name },
                        size = Dimens.avatarXl,
                        modifier = Modifier.clickable { imagePicker.launch("image/*") },
                    )
                    TextButton(onClick = { imagePicker.launch("image/*") }) {
                        Text("Ganti Foto")
                    }
                    Spacer(modifier = Modifier.height(Dimens.sectionGapLarge))
                    AppTextField(value = name, onValueChange = { name = it }, label = "Nama")
                    Spacer(modifier = Modifier.height(Dimens.contentPadding))
                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(Dimens.sectionGapLarge))
                    AppButton(
                        text = "Simpan",
                        onClick = { viewModel.updateProfile(name, photoUri) },
                        enabled = !isSaving,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    AppButton(
                        text = "Keluar",
                        onClick = { viewModel.logout() },
                        variant = AppButtonVariant.Destructive,
                    )
                }
                LoadingOverlay(isLoading = isSaving)
            }
        }
    }
}
