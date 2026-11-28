package com.melisse.smop.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FlashlightOff
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.melisse.smop.domain.model.FoodItem
import com.melisse.smop.domain.model.ScannedProduct
import com.melisse.smop.ui.ScannerUiState
import com.melisse.smop.ui.components.EmptyStateCard
import com.melisse.smop.ui.components.MelisseCard
import com.melisse.smop.ui.components.NovaBadge
import com.melisse.smop.ui.components.NutriScorePill
import com.melisse.smop.ui.components.SectionHeader
import com.melisse.smop.ui.components.SmopScoreBadge
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
  scannerState: ScannerUiState,
  scanHistory: List<ScannedProduct>,
  foodsCatalog: List<FoodItem>,
  onManualBarcodeChange: (String) -> Unit,
  onBarcodeLookup: (String) -> Unit,
  onOpenHistoryProduct: (ScannedProduct) -> Unit,
  onDeleteHistoryProduct: (String) -> Unit,
  onDismissProduct: () -> Unit,
  onSelectAlternativeFood: (FoodItem) -> Unit,
  modifier: Modifier = Modifier,
  showLiveCamera: Boolean = true
) {
  val context = LocalContext.current
  var hasCameraPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
    )
  }
  val permissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { granted ->
    hasCameraPermission = granted
  }
  var torchEnabled by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Column {
        Text(
          text = "Scanner un produit",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground
        )
        Text(
          text = "Code-barres ou QR via Open Food Facts, noté selon les critères SMOP",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    item {
      if (showLiveCamera && hasCameraPermission) {
        CameraBarcodeScannerBox(
          torchEnabled = torchEnabled,
          isPaused = scannerState.isLoading || scannerState.activeProduct != null,
          onToggleTorch = { torchEnabled = !torchEnabled },
          onBarcodeDetected = onBarcodeLookup
        )
      } else {
        EmptyStateCard(
          icon = Icons.Outlined.CameraAlt,
          title = "Activer la caméra pour scanner",
          description = "Scannez le code-barres d'un produit en magasin pour lire son Nutri-Score, son groupe NOVA, ses sucres cachés et son score SMOP.",
          actionLabel = "Autoriser la caméra",
          onAction = { permissionLauncher.launch(Manifest.permission.CAMERA) }
        )
      }
    }

    item {
      MelisseCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Saisie manuelle du code-barres",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedTextField(
              value = scannerState.manualBarcode,
              onValueChange = onManualBarcodeChange,
              placeholder = { Text("Ex. 3017624010701") },
              shape = RoundedCornerShape(14.dp),
              singleLine = true,
              keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Search
              ),
              keyboardActions = KeyboardActions(
                onSearch = { onBarcodeLookup(scannerState.manualBarcode) }
              ),
              modifier = Modifier.weight(1f)
            )
            Button(
              onClick = { onBarcodeLookup(scannerState.manualBarcode) },
              enabled = !scannerState.isLoading && scannerState.manualBarcode.length >= 4,
              modifier = Modifier.height(54.dp)
            ) {
              if (scannerState.isLoading) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  strokeWidth = 2.dp,
                  color = MaterialTheme.colorScheme.onPrimary
                )
              } else {
                Icon(Icons.Outlined.Search, contentDescription = "Analyser", modifier = Modifier.size(18.dp))
              }
            }
          }

          if (!scannerState.errorMessage.isNullOrBlank()) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.errorContainer
            ) {
              Text(
                text = scannerState.errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(10.dp)
              )
            }
          }
        }
      }
    }

    item {
      SectionHeader(
        title = "Historique des scans",
        subtitle = "${scanHistory.size} produit(s) enregistré(s) sur l'appareil"
      )
    }

    if (scanHistory.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Outlined.QrCodeScanner,
          title = "Aucun produit scanné",
          description = "Vos analyses restent stockées localement sur votre téléphone pour comparer rapidement deux produits en rayon."
        )
      }
    } else {
      items(scanHistory, key = { it.barcode }) { item ->
        ScannedHistoryRow(
          product = item,
          onClick = { onOpenHistoryProduct(item) },
          onDelete = { onDeleteHistoryProduct(item.barcode) }
        )
      }
    }
  }

  val active = scannerState.activeProduct
  if (active != null) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val alternativeFoods = remember(active, foodsCatalog) {
      foodsCatalog
        .filter { it.smopScore >= 85 && it.antiInflammatory }
        .take(3)
    }
    ModalBottomSheet(
      onDismissRequest = onDismissProduct,
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface
    ) {
      ProductAnalysisContent(
        product = active,
        alternativeFoods = alternativeFoods,
        onClose = onDismissProduct,
        onSelectAlternativeFood = { food ->
          onDismissProduct()
          onSelectAlternativeFood(food)
        }
      )
    }
  }
}

@Composable
private fun ScannedHistoryRow(
  product: ScannedProduct,
  onClick: () -> Unit,
  onDelete: () -> Unit
) {
  MelisseCard(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = product.name,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = product.brand,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          SmopScoreBadge(score = product.smopScore, verdict = product.verdict, compact = true)
          NutriScorePill(product.nutriscoreGrade)
          NovaBadge(product.novaGroup)
        }
      }
      IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
        Icon(
          Icons.Outlined.DeleteOutline,
          contentDescription = "Retirer de l'historique",
          tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
@Composable
private fun CameraBarcodeScannerBox(
  torchEnabled: Boolean,
  isPaused: Boolean,
  onToggleTorch: () -> Unit,
  onBarcodeDetected: (String) -> Unit
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
  val previewView = remember { PreviewView(context) }
  var boundCamera by remember { mutableStateOf<Camera?>(null) }
  var lastDetectedCode by remember { mutableStateOf("") }
  var lastDetectedAt by remember { mutableLongStateOf(0L) }

  val scanner = remember {
    val options = BarcodeScannerOptions.Builder()
      .setBarcodeFormats(
        Barcode.FORMAT_EAN_13,
        Barcode.FORMAT_EAN_8,
        Barcode.FORMAT_UPC_A,
        Barcode.FORMAT_UPC_E,
        Barcode.FORMAT_CODE_128,
        Barcode.FORMAT_QR_CODE
      )
      .build()
    BarcodeScanning.getClient(options)
  }

  DisposableEffect(boundCamera, torchEnabled) {
    boundCamera?.cameraControl?.enableTorch(torchEnabled)
    onDispose { }
  }

  DisposableEffect(lifecycleOwner) {
    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
    val mainExecutor = ContextCompat.getMainExecutor(context)
    var providerRef: ProcessCameraProvider? = null

    cameraProviderFuture.addListener({
      val cameraProvider = cameraProviderFuture.get()
      providerRef = cameraProvider

      val preview = Preview.Builder().build().also {
        it.surfaceProvider = previewView.surfaceProvider
      }

      val resolutionSelector = ResolutionSelector.Builder()
        .setResolutionStrategy(
          ResolutionStrategy(
            Size(1280, 720),
            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
          )
        )
        .build()

      val analysis = ImageAnalysis.Builder()
        .setResolutionSelector(resolutionSelector)
        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
        .build()

      analysis.setAnalyzer(cameraExecutor) { imageProxy ->
        val mediaImage = imageProxy.image
        if (mediaImage != null && !isPaused) {
          val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
          scanner.process(image)
            .addOnSuccessListener { barcodes ->
              val hit = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue?.trim()
              if (hit != null) {
                val now = System.currentTimeMillis()
                if (hit != lastDetectedCode || now - lastDetectedAt > 3500L) {
                  lastDetectedCode = hit
                  lastDetectedAt = now
                  onBarcodeDetected(hit)
                }
              }
            }
            .addOnCompleteListener {
              imageProxy.close()
            }
        } else {
          imageProxy.close()
        }
      }

      runCatching {
        cameraProvider.unbindAll()
        boundCamera = cameraProvider.bindToLifecycle(
          lifecycleOwner,
          CameraSelector.DEFAULT_BACK_CAMERA,
          preview,
          analysis
        )
      }
    }, mainExecutor)

    onDispose {
      providerRef?.unbindAll()
      cameraExecutor.shutdown()
      scanner.close()
    }
  }

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(250.dp)
      .clip(RoundedCornerShape(18.dp))
  ) {
    AndroidView(
      factory = { previewView },
      modifier = Modifier.fillMaxSize()
    )

    // Viewfinder corner brackets
    val frameColor = Color.White.copy(alpha = 0.88f)
    Canvas(modifier = Modifier.fillMaxSize()) {
      val boxW = size.width * 0.68f
      val boxH = size.height * 0.56f
      val left = (size.width - boxW) / 2f
      val top = (size.height - boxH) / 2f
      val right = left + boxW
      val bottom = top + boxH
      val corner = 24.dp.toPx()
      val stroke = 3.dp.toPx()

      // Top-left
      drawLine(frameColor, Offset(left, top), Offset(left + corner, top), stroke, StrokeCap.Round)
      drawLine(frameColor, Offset(left, top), Offset(left, top + corner), stroke, StrokeCap.Round)
      // Top-right
      drawLine(frameColor, Offset(right - corner, top), Offset(right, top), stroke, StrokeCap.Round)
      drawLine(frameColor, Offset(right, top), Offset(right, top + corner), stroke, StrokeCap.Round)
      // Bottom-left
      drawLine(frameColor, Offset(left, bottom - corner), Offset(left, bottom), stroke, StrokeCap.Round)
      drawLine(frameColor, Offset(left, bottom), Offset(left + corner, bottom), stroke, StrokeCap.Round)
      // Bottom-right
      drawLine(frameColor, Offset(right - corner, bottom), Offset(right, bottom), stroke, StrokeCap.Round)
      drawLine(frameColor, Offset(right, bottom - corner), Offset(right, bottom), stroke, StrokeCap.Round)
    }

    Surface(
      shape = RoundedCornerShape(999.dp),
      color = Color.Black.copy(alpha = 0.55f),
      modifier = Modifier
        .align(Alignment.BottomStart)
        .padding(12.dp)
    ) {
      Text(
        text = if (isPaused) "Analyse en cours..." else "Visez un code-barres alimentaire",
        style = MaterialTheme.typography.labelMedium,
        color = Color.White,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
      )
    }

    FilledTonalIconButton(
      onClick = onToggleTorch,
      colors = IconButtonDefaults.filledTonalIconButtonColors(
        containerColor = Color.Black.copy(alpha = 0.55f),
        contentColor = Color.White
      ),
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(10.dp)
        .size(48.dp)
    ) {
      Icon(
        imageVector = if (torchEnabled) Icons.Outlined.FlashlightOn else Icons.Outlined.FlashlightOff,
        contentDescription = if (torchEnabled) "Éteindre le flash" else "Allumer le flash"
      )
    }
  }
}
