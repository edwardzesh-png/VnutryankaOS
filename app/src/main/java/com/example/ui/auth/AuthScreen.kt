package com.example.ui.auth

import android.content.Context
import android.util.Log
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.ui.common.VnutryankaAuthorSignature
import com.example.ui.common.findFragmentActivity
import com.example.ui.theme.LiquidGlassDefaults
import com.example.ui.theme.LiquidGlassFeatureCapsule
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import com.example.ui.theme.VnutryankaFrostedBackdrop
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val activity = context.findFragmentActivity() ?: context
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Конфигурация Google Sign-In не найдена (default_web_client_id)")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
    scope.launch {
        try {
            val activity = context.findFragmentActivity()
                ?: run {
                    onAuthError("Требуется Activity-контекст для входа через Google")
                    return@launch
                }
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Неожиданный тип учётных данных")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Ошибка входа через Google")
        }
    }
}

fun signOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

/**
 * Unified Vnutryanka Workshop — Liquid Glass Start Screen:
 * - VnutryankaFrostedBackdrop (Wet Asphalt / Concrete + Cold Cobalt & Optical Cyan caustics + blurred logo stamp)
 * - Top-left product header ("V.nutryanka.oS" + "от Внутрянка Workshop")
 * - Hero card (LiquidGlassTier.ELEVATED, 28dp) with bespoke generated product artwork
 * - 4 LiquidGlassFeatureCapsules showcasing key launcher capabilities
 * - Primary Google Sign-In glass pill (54dp) + Secondary Offline Mode pill (50dp)
 * - Exact 2-line centered Workshop footer
 */
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onContinueLocalOffline: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val isDark = atelier.isDark
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val primaryTextColor = if (isDark) Color(0xFFF3F6FA) else Color(0xFF0F172A)
    val secondaryTextColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)

    VnutryankaFrostedBackdrop(
        isDark = isDark,
        accentColor = LiquidGlassDefaults.SignatureCobalt,
        showWatermarkLogo = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Top-Left Header: Product Name + Workshop Attribution
                Row(
                    modifier = Modifier.fillMaxWidth().testTag("start_screen_header"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LiquidGlassSurface(
                        tier = LiquidGlassTier.CARD,
                        shape = CircleShape,
                        isDark = isDark,
                        accentColor = LiquidGlassDefaults.SignatureCobalt,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(id = R.drawable.img_vnutryanka_stamp_alpha),
                                contentDescription = stringResource(R.string.app_name),
                                colorFilter = ColorFilter.tint(primaryTextColor),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = primaryTextColor
                        )
                        Text(
                            text = "от Внутрянка Workshop",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) Color(0xFF93C5FD) else LiquidGlassDefaults.SignatureCobalt
                        )
                    }
                }

                // 2. Hero Block (LiquidGlassTier.ELEVATED, 28.dp)
                LiquidGlassSurface(
                    tier = LiquidGlassTier.ELEVATED,
                    shape = RoundedCornerShape(28.dp),
                    isDark = isDark,
                    accentColor = LiquidGlassDefaults.SignatureCobalt,
                    highlighted = true,
                    modifier = Modifier.fillMaxWidth().testTag("start_hero_card"),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_liquid_launcher_1796893341322),
                            contentDescription = "Иллюстрация интерфейса V.nutryanka.oS",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp)
                                .clip(RoundedCornerShape(20.dp))
                        )
                        Text(
                            text = "Авторский лаунчер с оптической глубиной",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = primaryTextColor
                        )
                        Text(
                            text = "Живой Android-лаунчер с плитками Lumia, темами, редактором виджетов и студией кастомизации.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = secondaryTextColor
                        )
                    }
                }

                // 3. Key Feature Capsules (LiquidGlassTier.CARD)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LiquidGlassFeatureCapsule(
                        icon = Icons.Rounded.GridView,
                        title = "3 режима рабочего стола",
                        subtitle = "Плитки Lumia, стиль Material и окна Win Desktop",
                        isDark = isDark,
                        accentColor = LiquidGlassDefaults.SignatureCobalt
                    )
                    LiquidGlassFeatureCapsule(
                        icon = Icons.Rounded.Palette,
                        title = "Редактор тем, шрифтов и виджетов",
                        subtitle = "Палитры, Google Fonts, иконки и форма плиток на лету",
                        isDark = isDark,
                        accentColor = LiquidGlassDefaults.SignatureCobalt
                    )
                    LiquidGlassFeatureCapsule(
                        icon = Icons.Rounded.FolderSpecial,
                        title = "Умные папки и Фотостудия",
                        subtitle = "Авто-категории, Сейф-папки и фильтры обоев",
                        isDark = isDark,
                        accentColor = LiquidGlassDefaults.SignatureCobalt
                    )
                    LiquidGlassFeatureCapsule(
                        icon = Icons.Rounded.CloudSync,
                        title = "Облако Firestore и офлайн-режим",
                        subtitle = "Мгновенная синхронизация снимков или работа без аккаунта",
                        isDark = isDark,
                        accentColor = LiquidGlassDefaults.SignatureCobalt
                    )
                }

                if (errorMessage != null) {
                    LiquidGlassSurface(
                        tier = LiquidGlassTier.SUBTLE,
                        shape = RoundedCornerShape(16.dp),
                        isDark = isDark,
                        accentColor = Color(0xFFEF4444),
                        highlighted = true,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB91C1C)
                        )
                    }
                }

                // 4. Action Block: Google Sign-In (Primary) + Local Offline Mode (Secondary)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassPillButton(
                        text = if (isLoading) "Подключение к Google..." else "Войти через Google",
                        primary = true,
                        icon = if (isLoading) null else Icons.AutoMirrored.Rounded.Login,
                        height = 54.dp,
                        enabled = !isLoading,
                        accentColor = LiquidGlassDefaults.SignatureCobalt,
                        isDark = isDark,
                        trailing = if (isLoading) {
                            {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            }
                        } else null,
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isLoading = false
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("google_sign_in_button")
                    )

                    LiquidGlassPillButton(
                        text = "Продолжить локально (без аккаунта)",
                        primary = false,
                        icon = Icons.Rounded.CloudOff,
                        height = 50.dp,
                        enabled = !isLoading,
                        accentColor = LiquidGlassDefaults.SignatureCobalt,
                        isDark = isDark,
                        onClick = onContinueLocalOffline,
                        modifier = Modifier.fillMaxWidth().testTag("continue_local_offline_button")
                    )
                }

                Spacer(Modifier.height(4.dp))

                // 5. Exact 2-line Centered Author Signature Footer
                LiquidGlassSurface(
                    tier = LiquidGlassTier.SUBTLE,
                    shape = RoundedCornerShape(16.dp),
                    isDark = isDark,
                    accentColor = LiquidGlassDefaults.SignatureCobalt,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    VnutryankaAuthorSignature(
                        color = primaryTextColor.copy(alpha = 0.80f)
                    )
                }
            }
        }
    }
}
