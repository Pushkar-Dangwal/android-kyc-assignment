package com.example.android_kyc_assignment.presentation.details

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.android_kyc_assignment.domain.model.BankBranch
import com.example.android_kyc_assignment.domain.model.CustomerAccount
import com.example.android_kyc_assignment.domain.model.KycStatus
import com.example.android_kyc_assignment.presentation.accounts.AccountPhoto
import com.example.android_kyc_assignment.presentation.accounts.StatusBadge
import com.example.android_kyc_assignment.presentation.common.ErrorState
import com.example.android_kyc_assignment.presentation.common.LoadingState
import com.example.android_kyc_assignment.presentation.model.ScreenState
import com.example.android_kyc_assignment.presentation.util.asDisplayDate
import com.example.android_kyc_assignment.presentation.util.asMoney
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.io.File
import java.util.concurrent.Executor

@Composable
fun AccountDetailsRoute(
    accountId: Int,
    onBack: () -> Unit,
    viewModel: AccountDetailsViewModel = koinViewModel(parameters = { parametersOf(accountId) })
) {
    val state by viewModel.uiState.collectAsState()
    var cameraOpen by remember { mutableStateOf(false) }

    if (cameraOpen) {
        SelfieCameraScreen(
            onClose = { cameraOpen = false },
            onCaptured = {
                cameraOpen = false
                viewModel.completeKyc(it)
            }
        )
        return
    }

    AccountDetailsScreen(
        state = state,
        onBack = onBack,
        onRetry = viewModel::load,
        onDoKyc = { cameraOpen = true }
    )
}

@Composable
fun AccountDetailsScreen(
    state: ScreenState<AccountDetailsUiState>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onDoKyc: () -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                }
                Text("Account Details", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }

            when (state) {
                ScreenState.Loading -> LoadingState(Modifier.weight(1f))
                is ScreenState.Error -> ErrorState(state.message, onRetry, Modifier.weight(1f))
                is ScreenState.Data -> AccountDetailsContent(
                    state = state.value,
                    onRetry = onRetry,
                    onDoKyc = onDoKyc,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AccountDetailsContent(
    state: AccountDetailsUiState,
    onRetry: () -> Unit,
    onDoKyc: () -> Unit,
    modifier: Modifier = Modifier
) {
    val account = state.account
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(top = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Header(account)
        ProfileSection(account)
        BankSection(account = account, branch = state.branch, onRetry = onRetry)
        KycSelfieSection(account = account, onDoKyc = onDoKyc)
    }
}

@Composable
private fun Header(account: CustomerAccount) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AccountPhoto(account, 58)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(account.name.uppercase(), fontWeight = FontWeight.Black)
                Text("A/C  ${account.maskedAccountNumber}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(4.dp))
                StatusBadge(account.kycStatus)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(account.balance.asMoney(account.currency), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                Text(account.accountType.label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun ProfileSection(account: CustomerAccount) {
    SectionTitle("KYC Profile")
    DetailRow("Date of Birth", account.dateOfBirth.asDisplayDate())
    DetailRow("Nationality", account.nationality)
    DetailRow("Address", account.address)
    DetailRow("Contact", "${account.phone}\n${account.email}")
}

@Composable
private fun BankSection(
    account: CustomerAccount,
    branch: ScreenState<BankBranch>,
    onRetry: () -> Unit
) {
    SectionTitle("Bank Verification")
    DetailRow("IFSC", account.ifsc)
    when (branch) {
        ScreenState.Loading -> Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp))
            Text("Resolving branch", modifier = Modifier.padding(start = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        is ScreenState.Error -> Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
            Text(branch.message, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.End)
            TextButtonWithIcon("Retry IFSC", onRetry)
        }
        is ScreenState.Data -> {
            DetailRow("Bank / Branch", "${branch.value.bank}, ${branch.value.branch}")
            DetailRow("City / State", "${branch.value.city}, ${branch.value.state}")
            branch.value.micr?.takeIf { it.isNotBlank() }?.let { DetailRow("MICR", it) }
        }
    }
}

@Composable
private fun KycSelfieSection(account: CustomerAccount, onDoKyc: () -> Unit) {
    SectionTitle("KYC Selfie")
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val selfie = account.selfiePath?.let { File(it) }
            if (selfie != null) {
                AsyncImage(
                    model = selfie,
                    contentDescription = null,
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (account.kycStatus == KycStatus.Verified) "Captured via in-app camera" else "No selfie captured",
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "CameraX preview is used inside this app.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
    if (account.kycStatus == KycStatus.Pending) {
        Button(modifier = Modifier.fillMaxWidth().height(48.dp), onClick = onDoKyc) {
            Icon(Icons.Outlined.CameraAlt, contentDescription = null)
            Text("Do KYC", modifier = Modifier.padding(start = 8.dp))
        }
    } else {
        OutlinedButton(modifier = Modifier.fillMaxWidth().height(48.dp), onClick = onDoKyc) {
            Icon(Icons.Outlined.CameraAlt, contentDescription = null)
            Text("Re-take Selfie", modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.42f))
        Text(value, textAlign = TextAlign.End, modifier = Modifier.weight(0.58f), fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun TextButtonWithIcon(text: String, onClick: () -> Unit) {
    ElevatedButton(onClick = onClick) {
        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Text(text, modifier = Modifier.padding(start = 6.dp))
    }
}

@Composable
private fun SelfieCameraScreen(
    onClose: () -> Unit,
    onCaptured: (String) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var hasPermission by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    var permissionDenied by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
        permissionDenied = !granted
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) launcher.launch(Manifest.permission.CAMERA)
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when {
            hasPermission -> CameraPreviewCapture(
                onClose = onClose,
                onError = { message = it },
                onCaptured = onCaptured
            )
            permissionDenied -> PermissionDeniedContent(
                canAskAgain = activity?.let { ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA) } == true,
                onRequest = { launcher.launch(Manifest.permission.CAMERA) },
                onClose = onClose
            )
            else -> LoadingState(Modifier.align(Alignment.Center))
        }
        message?.let {
            Surface(
                modifier = Modifier.align(Alignment.TopCenter).padding(18.dp),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Text(it, modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
    }
}

@Composable
private fun PermissionDeniedContent(
    canAskAgain: Boolean,
    onRequest: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Camera permission is needed to complete KYC.", textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        Text(
            text = if (canAskAgain) "Grant permission to capture the selfie inside the app." else "Permission is blocked. Enable camera access from app settings to continue.",
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))
        if (canAskAgain) Button(onClick = onRequest) { Text("Grant Camera Permission") }
        OutlinedButton(onClick = onClose) { Text("Cancel") }
    }
}

@Composable
private fun CameraPreviewCapture(
    onClose: () -> Unit,
    onError: (String) -> Unit,
    onCaptured: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember(context) { ContextCompat.getMainExecutor(context) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    DisposableEffect(Unit) {
        onDispose {
            cameraProviderFuture.get().unbindAll()
        }
    }

    Box(Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { viewContext ->
                PreviewView(viewContext).apply {
                    layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also { it.setSurfaceProvider(surfaceProvider) }
                        imageCapture = ImageCapture.Builder()
                            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                            .build()
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_FRONT_CAMERA,
                            preview,
                            imageCapture
                        )
                    }, executor)
                }
            }
        )
        IconButton(
            onClick = onClose,
            modifier = Modifier.align(Alignment.TopStart).padding(18.dp)
        ) {
            Icon(Icons.Outlined.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onPrimary)
        }
        Button(
            onClick = {
                val capture = imageCapture ?: return@Button
                captureSelfie(context, executor, capture, onCaptured, onError)
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(28.dp)
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Outlined.CameraAlt, contentDescription = null)
            Text("Capture Selfie", modifier = Modifier.padding(start = 8.dp))
        }
    }
}

private fun captureSelfie(
    context: Context,
    executor: Executor,
    imageCapture: ImageCapture,
    onCaptured: (String) -> Unit,
    onError: (String) -> Unit
) {
    val directory = File(context.filesDir, "kyc_selfies").apply { mkdirs() }
    val photoFile = File(directory, "selfie_${System.currentTimeMillis()}.jpg")
    val options = ImageCapture.OutputFileOptions.Builder(photoFile).build()
    imageCapture.takePicture(
        options,
        executor,
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                onCaptured(photoFile.absolutePath)
            }

            override fun onError(exception: ImageCaptureException) {
                onError(exception.message ?: "Unable to capture selfie")
            }
        }
    )
}
