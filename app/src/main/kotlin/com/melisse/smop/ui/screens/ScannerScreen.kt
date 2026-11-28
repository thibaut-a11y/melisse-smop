package com.melisse.smop.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Size
import androidx.activity.compose.BackHandler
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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FlashlightOff
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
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
import com.melisse.smop.ui.components.ScannerHeroIllustration
import com.melisse.smop.ui.components.SectionHeader
import com.melisse.smop.ui.components.SmopScoreBadge
import com.melisse.smop.ui.theme.LocalSmopColors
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
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
  showLiveCamera: Boolean = true
) {
  val context = LocalContext.current
  val smop = LocalSmopColors.current
  var hasCameraPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
    )
  }
  var isCameraOpen by rememberSaveable { mutableStateOf(false) }
  var torchEnabled by remember { mutableStateOf(false) }

  val permissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { granted ->
    hasCameraPermission = granted
    if (granted) {
      isCameraOpen = true
    }
  }

  BackHandler(enabled = isCameraOpen) {
    isCameraOpen = false
    torchEnabled = false
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Scanner un produit",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onOpenSettings, modifier = Modifier.size(48.dp)) {
          Icon(Icons.Outlined.Settings, contentDescription = "Paramètres")
        }
      }
    }

    item {
      AnimatedContent(
        targetState = isCameraOpen && showLiveCamera && hasCameraPermission,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "scannerCameraState"
      ) { cameraActive ->
        if (cameraActive) {
          CameraBarcodeScannerBox(
            torchEnabled = torchEnabled,
            isPaused = scannerState.isLoading || scannerState.activeProduct != null,
            onToggleTorch = { torchEnabled = !torchEnabled },
            onCloseCamera = {
              isCameraOpen = false
              torchEnabled = false
            },
            onBarcodeDetected = { code ->
              isCameraOpen = false
              torchEnabled = false
              onBarcodeLookup(code)
            }
          )
        } else {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = smop.heroBottom
          ) {
            Box(modifier = Modifier.fillMaxWidth()) {
              Canvas(modifier = Modifier.matchParentSize()) {
                drawRect(
                  brush = Brush.verticalGradient(
                    colors = listOf(smop.heroTop, smop.heroBottom)
                  )
                )
                drawCircle(
                  color = smop.heroBlobA.copy(alpha = 0.45f),
                  radius = size.width * 0.35f,
                  center = Offset(size.width * 0.90f, size.height * 0.18f)
                )
                drawCircle(
                  color = smop.heroBlobB.copy(alpha = 0.40f),
                  radius = size.width * 0.28f,
                  center = Offset(size.width * 0.08f, size.height * 0.85f)
                )
              }

              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                ScannerHeroIllustration()
                Text(
                  text = "Code-barres ou QR alimentaire",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "Obtenez le score SMOP, le Nutri-Score, le groupe NOVA et les sucres cachés en magasin.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                  onClick = {
                    if (hasCameraPermission) {
                      isCameraOpen = true
                    } else {
                      permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                  },
                  shape = RoundedCornerShape(999.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                ) {
                  Icon(Icons.Outlined.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(8.dp))
                  Text("Lancer le scanner")
                }
              }
            }
          }
        }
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
              shape = RoundedCornerShape(16.dp),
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
              shape = RoundedCornerShape(16.dp),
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
              shape = RoundedCornerShape(12.dp),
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
        subtitle = "${scanHistory.size} produit(s) enregistré(s)"
      )
    }

    if (scanHistory.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Outlined.QrCodeScanner,
          title = "Aucun produit scanné",
          description = "Vos analyses restent stockées localement sur votre téléphone."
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScannedHistoryRow(
  product: ScannedProduct,
  onClick: () -> Unit,
  onDelete: () -> Unit
) {
  val smop = LocalSmopColors.current
  MelisseCard(
    onClick = onClick,
    cornerRadius = 20.dp,
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 12.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Surface(
        shape = CircleShape,
        color = smop.cardTintSage,
        modifier = Modifier.size(40.dp)
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            Icons.Outlined.QrCodeScanner,
            contentDescription = null,
            tint = smop.onCardTintSage,
            modifier = Modifier.size(20.dp)
          )
        }
      }
      Spacer(Modifier.width(12.dp))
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
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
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
  onCloseCamera: () -> Unit,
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
      .height(280.dp)
      .clip(RoundedCornerShape(22.dp))
  ) {
    AndroidView(
      factory = { previewView },
      modifier = Modifier.fillMaxSize()
    )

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

      drawLine(frameColor, Offset(left, top), Offset(left + corner, top), stroke, StrokeCap.Round)
      drawLine(frameColor, Offset(left, top), Offset(left, top + corner), stroke, StrokeCap.Round)
      drawLine(frameColor, Offset(right - corner, top), Offset(right, top), stroke, StrokeCap.Round)
      drawLine(frameColor, Offset(right, top), Offset(right, top + corner), stroke, StrokeCap.Round)
      drawLine(frameColor, Offset(left, bottom - corner), Offset(left, bottom), stroke, StrokeCap.Round)
      drawLine(frameColor, Offset(left, bottom), Offset(left + corner, bottom), stroke, StrokeCap.Round)
      drawLine(frameColor, Offset(right - corner, bottom), Offset(right, bottom), stroke, StrokeCap.Round)
      drawLine(frameColor, Offset(right, bottom - corner), Offset(right, bottom), stroke, StrokeCap.Round)
    }

    FilledTonalIconButton(
      onClick = onCloseCamera,
      colors = IconButtonDefaults.filledTonalIconButtonColors(
        containerColor = Color.Black.copy(alpha = 0.55f),
        contentColor = Color.White
      ),
      modifier = Modifier
        .align(Alignment.TopStart)
        .padding(10.dp)
        .size(48.dp)
    ) {
      Icon(Icons.Outlined.Close, contentDescription = "Fermer le scanner")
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

    Surface(
      shape = RoundedCornerShape(999.dp),
      color = Color.Black.copy(alpha = 0.55f),
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(12.dp)
    ) {
      Text(
        text = if (isPaused) "Analyse en cours..." else "Visez un code-barres alimentaire",
        style = MaterialTheme.typography.labelMedium,
        color = Color.White,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
      )
    }
  }
}
