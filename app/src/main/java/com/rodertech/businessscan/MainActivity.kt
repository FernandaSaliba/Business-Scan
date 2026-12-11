package com.rodertech.businessscan

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.ads.MobileAds
import com.rodertech.businessscan.auth.AuthManager
import com.rodertech.businessscan.data.UserPreferences
import com.rodertech.businessscan.model.Business
import com.rodertech.businessscan.repository.SecureDocumentRepository
import com.rodertech.businessscan.screens.CnpjSearchScreen
import com.rodertech.businessscan.screens.HomeScreen
import com.rodertech.businessscan.screens.LoginScreen
import com.rodertech.businessscan.screens.OcrScreen
import com.rodertech.businessscan.screens.OnboardingScreen
import com.rodertech.businessscan.screens.PaymentScreen
import com.rodertech.businessscan.screens.PremiumScreen
import com.rodertech.businessscan.screens.SearchScreen
import com.rodertech.businessscan.screens.SettingsScreen
import com.rodertech.businessscan.screens.SignatureCaptureScreen
import com.rodertech.businessscan.screens.SignaturePlacementScreen
import com.rodertech.businessscan.screens.SplashScreen
import com.rodertech.businessscan.ui.theme.BusinessScanTheme
import com.rodertech.businessscan.util.BillingManager
import com.rodertech.businessscan.util.DocumentStamper
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {

    private var billingManagerRef: BillingManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        MobileAds.initialize(this) {}

        val userPreferences = UserPreferences(applicationContext)
        val googleWebClientId =
            "198083510769-287vessuvr02ggtmun2f02r2m5bnmunh.apps.googleusercontent.com"

        setContent {
            BusinessScanTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                ) {
                    val context = LocalContext.current
                    val density = LocalDensity.current
                    val lifecycleOwner = LocalLifecycleOwner.current
                    val scope = rememberCoroutineScope()
                    val authManager = remember { AuthManager(context) }
                    val rememberMeState by userPreferences.rememberMeFlow.collectAsState(initial = false)
                    val hasSeenOnboarding by userPreferences.hasSeenOnboardingFlow.collectAsState(initial = true)

                    val billingManager = remember {
                        BillingManager(applicationContext) { isSubscribed ->
                            scope.launch {
                                userPreferences.setPremiumStatus(isSubscribed)
                            }
                        }.also { billingManagerRef = it }
                    }

                    val isLoggedIn = rememberSaveable { mutableStateOf(false) }
                    val showSplash = rememberSaveable { mutableStateOf(true) }

                    val currentScreen = rememberSaveable { mutableStateOf("search") }
                    val selectedBusinessForPro = remember { mutableStateOf<Business?>(null) }

                    val documentToSignBitmap = remember { mutableStateOf<Bitmap?>(null) }
                    val signatureBitmapToUse = remember { mutableStateOf<Bitmap?>(null) }

                    LaunchedEffect(rememberMeState) {
                        if (rememberMeState || authManager.getCurrentUser() != null) {
                            isLoggedIn.value = true
                        }
                        billingManager.startConnection {
                            billingManager.checkActiveSubscriptions()
                        }
                    }

                    DisposableEffect(lifecycleOwner) {
                        val observer = LifecycleEventObserver { _, event ->
                            if (event == Lifecycle.Event.ON_RESUME) {
                                billingManager.startConnection {
                                    billingManager.checkActiveSubscriptions()
                                }
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose {
                            lifecycleOwner.lifecycle.removeObserver(observer)
                        }
                    }

                    if (showSplash.value) {
                        SplashScreen(onTimeout = {
                            showSplash.value = false
                        })
                    } else if (!hasSeenOnboarding) {
                        OnboardingScreen(
                            onFinishOnboarding = {
                                scope.launch {
                                    userPreferences.setOnboardingSeen(true)
                                }
                            }
                        )
                    } else if (!isLoggedIn.value) {
                        LoginScreen(
                            webClientId = googleWebClientId,
                            onLoginSuccess = { rememberUser, email ->
                                scope.launch {
                                    userPreferences.saveUserSession(rememberUser, email)
                                    isLoggedIn.value = true
                                    billingManager.startConnection {
                                        billingManager.checkActiveSubscriptions()
                                    }
                                }
                            }
                        )
                    } else {
                        when (currentScreen.value) {
                            "home" -> HomeScreen()

                            "document_capture" -> SignatureCaptureScreen(
                                onNavigateBack = { currentScreen.value = "search" },
                                onProceedToPlacement = { signatureBitmap, documentBitmap ->
                                    signatureBitmapToUse.value = signatureBitmap
                                    documentToSignBitmap.value = documentBitmap
                                    currentScreen.value = "signature_placement"
                                }
                            )

                            "ocr" -> OcrScreen(
                                onNavigateBack = { currentScreen.value = "search" }
                            )

                            "signature_placement" -> {
                                val doc = documentToSignBitmap.value
                                val sig = signatureBitmapToUse.value
                                if (doc != null && sig != null) {
                                    SignaturePlacementScreen(
                                        documentBitmap = doc,
                                        signatureBitmap = sig,
                                        onConfirmPosition = { offsetX, offsetY, width, height ->
                                            val visualSigWidthPx = with(density) { 220.dp.toPx() }
                                            val signedBitmap = DocumentStamper.stampSignature(
                                                documentBitmap = doc,
                                                signatureBitmap = sig,
                                                screenOffsetX = offsetX,
                                                screenOffsetY = offsetY,
                                                displayedWidth = width,
                                                displayedHeight = height,
                                                signatureVisualWidthPx = visualSigWidthPx
                                            )

                                            val documentId = "doc_" + System.currentTimeMillis()

                                            SecureDocumentRepository.uploadEncryptedDocumentToFirebase(
                                                documentId = documentId,
                                                signedBitmap = signedBitmap,
                                                onSuccess = {},
                                                onError = {}
                                            )

                                            val cachePath = File(context.cacheDir, "images")
                                            cachePath.mkdirs()
                                            val file = File(cachePath, "documento_assinado_final.png")
                                            FileOutputStream(file).use { stream ->
                                                signedBitmap.compress(
                                                    Bitmap.CompressFormat.PNG,
                                                    100,
                                                    stream
                                                )
                                            }

                                            val uri = FileProvider.getUriForFile(
                                                context,
                                                "${context.packageName}.provider",
                                                file
                                            )

                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "image/png"
                                                putExtra(Intent.EXTRA_STREAM, uri)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(
                                                Intent.createChooser(
                                                    intent,
                                                    "Enviar documento assinado via:"
                                                )
                                            )

                                            documentToSignBitmap.value = null
                                            signatureBitmapToUse.value = null
                                            currentScreen.value = "search"
                                        }
                                    )
                                } else {
                                    currentScreen.value = "document_capture"
                                }
                            }

                            "search" -> SearchScreen(
                                onLogout = {
                                    scope.launch {
                                        userPreferences.clearSession()
                                        authManager.logout()
                                        isLoggedIn.value = false
                                        showSplash.value = true
                                    }
                                },
                                onOpenPremium = { business ->
                                    selectedBusinessForPro.value = business
                                    currentScreen.value = "premium"
                                },
                                onNavigateToSignature = {
                                    currentScreen.value = "document_capture"
                                },
                                onNavigateToOcr = {
                                    currentScreen.value = "ocr"
                                },
                                onNavigateToCnpjSearch = {
                                    currentScreen.value = "cnpj_search"
                                },
                                onNavigateToSettings = {
                                    currentScreen.value = "settings"
                                }
                            )

                            "settings" -> SettingsScreen(
                                onBackClick = { currentScreen.value = "search" },
                                onAccountDeleted = {
                                    scope.launch {
                                        userPreferences.clearSession()
                                        authManager.logout()
                                        isLoggedIn.value = false
                                        showSplash.value = true
                                        currentScreen.value = "search"
                                    }
                                },
                                onOpenPremium = {
                                    selectedBusinessForPro.value = null
                                    currentScreen.value = "premium"
                                }
                            )

                            "cnpj_search" -> CnpjSearchScreen(
                                onBack = { currentScreen.value = "search" },
                                onOpenPremium = { business ->
                                    selectedBusinessForPro.value = business
                                    currentScreen.value = "payment"
                                }
                            )

                            "premium" -> PremiumScreen(
                                business = selectedBusinessForPro.value,
                                onBackClick = {
                                    currentScreen.value = "search"
                                },
                                onSubscribeSuccess = {
                                    currentScreen.value = "search"
                                }
                            )

                            "payment" -> PaymentScreen(
                                empresaDetalhada = selectedBusinessForPro.value,
                                onBack = {
                                    currentScreen.value = "search"
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        billingManagerRef?.endConnection()
        billingManagerRef = null
        super.onDestroy()
    }
}