package com.cynora.luna.feature.profile

import androidx.compose.ui.res.stringResource
import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.cynora.luna.core.ui.ads.AdManager
import com.cynora.luna.core.database.datastore.JournalEntry
import com.cynora.luna.core.ui.theme.LunaColors
import com.cynora.luna.core.ui.theme.LunaEditorialFont
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import timber.log.Timber

// The language picker is hidden until the UI strings are translated; switching languages
// currently changes nothing visible because most screens still use English text.
private const val LANGUAGE_SWITCHER_ENABLED = true

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onIntent(ProfileIntent.RefreshNotificationPermission)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        rememberPermissionState(Manifest.permission.POST_NOTIFICATIONS) { granted ->
            val activity = context.findActivity()
            val permanentlyDenied = !granted && activity != null &&
                !ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.POST_NOTIFICATIONS
                )
            viewModel.onPermissionResult(granted, permanentlyDenied)
        }
    } else null

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ProfileEffect.RequestPermission -> {
                    notificationPermission?.launchPermissionRequest()
                }
                is ProfileEffect.OpenSettings -> {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    context.startActivity(intent)
                }
                is ProfileEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showClearDataDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedJournalEntry by remember { mutableStateOf<JournalEntry?>(null) }
    val versionName = remember {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    if (state.showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onIntent(ProfileIntent.DismissPermissionDialog) },
            title = { Text(stringResource(R.string.ui_profile_perm_title)) },
            text = { Text(stringResource(R.string.ui_profile_perm_body)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.onIntent(ProfileIntent.DismissPermissionDialog)
                    notificationPermission?.launchPermissionRequest()
                }) {
                    Text(stringResource(R.string.ui_profile_allow), color = LunaColors.Gold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onIntent(ProfileIntent.DismissPermissionDialog) }) {
                    Text(stringResource(R.string.ui_profile_cancel), color = Color.White.copy(alpha = 0.6f))
                }
            }
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(stringResource(R.string.ui_profile_select_language)) },
            text = {
                Column {
                    SupportedLanguages.forEach { (displayName, code) ->
                        TextButton(onClick = {
                            viewModel.onIntent(ProfileIntent.ChangeLanguage(displayName, code))
                            showLanguageDialog = false
                        }) {
                            Text(displayName, color = Color.White)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(stringResource(R.string.ui_profile_cancel), color = LunaColors.Gold)
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text(stringResource(R.string.ui_profile_about_title)) },
            text = {
                Column {
                    Text(
                        text = stringResource(R.string.ui_profile_about_version, versionName),
                        fontWeight = FontWeight.Bold,
                        color = LunaColors.Gold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.ui_profile_about_body),
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.ui_profile_about_copyright),
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text(stringResource(R.string.ui_profile_close), color = LunaColors.Gold)
                }
            }
        )
    }

    selectedJournalEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { selectedJournalEntry = null },
            containerColor = LunaColors.SurfaceDark,
            title = {
                Text(
                    text = entry.title,
                    fontFamily = LunaEditorialFont,
                    color = LunaColors.Gold,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Text(
                    text = entry.body,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp,
                    lineHeight = 22.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { selectedJournalEntry = null }) {
                    Text(stringResource(R.string.ui_profile_close), color = LunaColors.Gold)
                }
            }
        )
    }

    if (showClearDataDialog) {
        AlertDialog(
            onDismissRequest = { showClearDataDialog = false },
            title = { Text(stringResource(R.string.ui_profile_clear_data_title)) },
            text = { Text(stringResource(R.string.ui_profile_clear_data_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDataDialog = false
                        viewModel.onIntent(ProfileIntent.ClearLocalData)
                    },
                    enabled = !state.isClearingData
                ) {
                    Text(stringResource(R.string.ui_profile_clear_data_confirm), color = LunaColors.Gold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDataDialog = false }) {
                    Text(stringResource(R.string.ui_profile_cancel), color = Color.White.copy(alpha = 0.6f))
                }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.ui_profile_delete_title)) },
            text = {
                Text(
                    stringResource(R.string.ui_profile_delete_body)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.onIntent(ProfileIntent.DeleteAccount)
                    },
                    enabled = !state.isDeletingAccount
                ) {
                    Text(stringResource(R.string.ui_profile_delete), color = Color(0xFFEF5350))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.ui_profile_cancel), color = Color.White.copy(alpha = 0.6f))
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        contentWindowInsets = WindowInsets(0)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                
                .verticalScroll(rememberScrollState())
        ) {
            // Profil ve Burç Başlığı
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(LunaColors.Gold, LunaColors.MysticPurple))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = state.zodiacSymbol, fontSize = 36.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = state.zodiacName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStat(stringResource(R.string.ui_profile_stat_fortunes), state.fortuneCount.toString())
                        ProfileStat(stringResource(R.string.ui_profile_stat_streak), stringResource(R.string.ui_profile_stat_days, state.streak))
                        ProfileStat(stringResource(R.string.ui_profile_stat_rare), state.rareCards.toString())
                    }
                }
            }

            // Google Hesabı Kartı
            Text(
                text = stringResource(R.string.ui_profile_account),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = LunaColors.Gold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = LunaColors.GlassFill),
        border = LunaColors.GlassBorder,
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val user = state.currentUser
                    if (user != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (!user.photoUrl.isNullOrEmpty()) {
                                AsyncImage(
                                    model = user.photoUrl,
                                    contentDescription = stringResource(R.string.ui_profile_avatar),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(LunaColors.Gold.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccountCircle,
                                        contentDescription = null,
                                        tint = LunaColors.Gold,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.displayName ?: stringResource(R.string.ui_profile_traveler),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = user.email ?: "",
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                            }

                            TextButton(
                                onClick = { viewModel.onIntent(ProfileIntent.SignOut) }
                            ) {
                                Text(stringResource(R.string.ui_profile_sign_out), color = LunaColors.Gold, fontSize = 13.sp)
                            }
                        }
                    } else {
                        Column {
                            Text(
                                text = stringResource(R.string.ui_profile_sync_title),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.ui_profile_sync_body),
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            if (state.isAuthLoading) {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = LunaColors.Gold,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            } else {
                                Button(
                                    onClick = {
                                        triggerGoogleSignIn(
                                            context = context,
                                            coroutineScope = coroutineScope,
                                            onIdTokenReceived = { idToken ->
                                                viewModel.onIntent(ProfileIntent.SignInWithGoogleToken(idToken))
                                            },
                                            onError = { errorMsg ->
                                                viewModel.onIntent(ProfileIntent.SetAuthError(errorMsg))
                                            }
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LunaColors.Gold
                                    ),
                                    shape = RoundedCornerShape(24.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.ui_profile_sign_in_google),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Kozmik Günlük (Son Okumalar)
            Text(
                text = stringResource(R.string.ui_profile_journal_title),
                fontFamily = LunaEditorialFont,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                color = LunaColors.Gold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            SettingsSection {
                if (state.journalEntries.isEmpty()) {
                    Text(
                        text = stringResource(R.string.ui_profile_journal_empty),
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    state.journalEntries.take(5).forEach { entry ->
                        SettingsClickItem(
                            icon = Icons.Default.Star,
                            title = entry.title,
                            subtitle = entry.body.take(72),
                            onClick = { selectedJournalEntry = entry }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Ayarlar Bölümü
            Text(
                text = stringResource(R.string.ui_profile_settings),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = LunaColors.Gold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            SettingsSection {
                SettingsToggleItem(
                    icon = Icons.Default.Notifications,
                    title = stringResource(R.string.ui_profile_notif_daily),
                    isChecked = state.notificationsEnabled,
                    onCheckedChange = { viewModel.onIntent(ProfileIntent.ToggleNotifications(it)) }
                )

                SettingsToggleItem(
                    icon = Icons.Default.Star,
                    title = stringResource(R.string.ui_profile_notif_hourly),
                    isChecked = state.hourlyNotificationsEnabled,
                    onCheckedChange = { viewModel.onIntent(ProfileIntent.ToggleHourlyNotifications(it)) }
                )

                SettingsToggleItem(
                    icon = Icons.Default.Lock,
                    title = stringResource(R.string.ui_profile_notif_quiet),
                    isChecked = state.quietHoursEnabled,
                    onCheckedChange = { viewModel.onIntent(ProfileIntent.ToggleQuietHours(it)) }
                )

                SettingsToggleItem(
                    icon = Icons.Default.Settings,
                    title = stringResource(R.string.ui_profile_dark_mode),
                    isChecked = state.darkModeEnabled,
                    onCheckedChange = { viewModel.onIntent(ProfileIntent.ToggleDarkMode(it)) }
                )

                if (LANGUAGE_SWITCHER_ENABLED) {
                    SettingsClickItem(
                        icon = Icons.Default.Info,
                        title = stringResource(R.string.ui_profile_language),
                        subtitle = state.language,
                        onClick = { showLanguageDialog = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Invite a friend
            Text(
                text = stringResource(R.string.ui_profile_invite_title),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = LunaColors.Gold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            SettingsSection {
                SettingsClickItem(
                    icon = Icons.Default.Share,
                    title = stringResource(R.string.ui_profile_invite_share),
                    subtitle = when {
                        state.inviteCode == null -> stringResource(R.string.ui_profile_invite_preparing)
                        state.invitePerk -> stringResource(R.string.ui_profile_invite_perk)
                        else -> stringResource(R.string.ui_profile_invite_pending)
                    },
                    onClick = {
                        state.inviteCode?.let { com.cynora.luna.core.utils.ShareUtils.shareInvite(context, it) }
                    }
                )
                if (state.invitedCount > 0) {
                    SettingsInfoItem(
                        icon = Icons.Default.Star,
                        title = stringResource(R.string.ui_profile_friends_joined),
                        subtitle = state.invitedCount.toString()
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Hakkında Bölümü
            Text(
                text = stringResource(R.string.ui_profile_about),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = LunaColors.Gold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            SettingsSection {
                SettingsClickItem(
                    icon = Icons.Default.Lock,
                    title = stringResource(R.string.ui_profile_privacy),
                    onClick = {
                        try {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://cynorra.github.io/luna/privacy-policy.html")
                            )
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Timber.e(e, "Could not open privacy policy URL")
                        }
                    }
                )

                val adActivity = context.findActivity()
                if (adActivity != null && AdManager.isPrivacyOptionsRequired(context)) {
                    SettingsClickItem(
                        icon = Icons.Default.Settings,
                        title = stringResource(R.string.ui_profile_ad_privacy),
                        onClick = { AdManager.showPrivacyOptions(adActivity) }
                    )
                }

                SettingsClickItem(
                    icon = Icons.Default.Delete,
                    title = stringResource(R.string.ui_profile_clear_data),
                    subtitle = if (state.isClearingData) stringResource(R.string.ui_profile_deleting) else null,
                    onClick = { showClearDataDialog = true }
                )

                SettingsClickItem(
                    icon = Icons.Default.Delete,
                    title = stringResource(R.string.ui_profile_delete_account),
                    subtitle = if (state.isDeletingAccount) stringResource(R.string.ui_profile_deleting) else null,
                    onClick = { showDeleteDialog = true }
                )

                SettingsClickItem(
                    icon = Icons.Default.Info,
                    title = stringResource(R.string.ui_profile_about_app),
                    onClick = { showAboutDialog = true }
                )

                SettingsInfoItem(
                    icon = Icons.Default.Star,
                    title = stringResource(R.string.ui_profile_version),
                    subtitle = versionName
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun triggerGoogleSignIn(
    context: Context,
    coroutineScope: CoroutineScope,
    onIdTokenReceived: (String) -> Unit,
    onError: (String) -> Unit
) {
    val credentialManager = CredentialManager.create(context)

    // Firebase google-services tarafından üretilen default_web_client_id aranır
    val webClientIdResId = context.resources.getIdentifier(
        "default_web_client_id",
        "string",
        context.packageName
    )

    if (webClientIdResId == 0) {
        onError(context.getString(R.string.ui_profile_client_id_missing))
        return
    }

    val serverClientId = context.getString(webClientIdResId)

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId(serverClientId)
        .setAutoSelectEnabled(false)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    coroutineScope.launch {
        try {
            val response: GetCredentialResponse = credentialManager.getCredential(
                context = context,
                request = request
            )

            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                onIdTokenReceived(googleIdTokenCredential.idToken)
            } else {
                onError(context.getString(R.string.ui_profile_unexpected_cred))
            }
        } catch (e: GetCredentialCancellationException) {
            // Kullanıcı seçimi iptal etti
            Timber.d("Google Sign-In was cancelled by user")
        } catch (e: GetCredentialException) {
            Timber.e(e, "Google Sign-In Credential error")
            onError(e.message ?: context.getString(R.string.ui_profile_signin_error))
        } catch (e: Exception) {
            Timber.e(e, "Google Sign-In failed")
            onError(e.message ?: context.getString(R.string.ui_profile_signin_error))
        }
    }
}

@Composable
private fun ProfileStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = LunaColors.Gold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
    }
}

@Composable
private fun SettingsSection(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = LunaColors.GlassFill),
        border = LunaColors.GlassBorder,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column { content() }
    }
}

@Composable
private fun SettingsToggleItem(
    icon: ImageVector,
    title: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!isChecked) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = LunaColors.Gold, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, fontSize = 16.sp, color = Color.White, modifier = Modifier.weight(1f))
        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = LunaColors.Gold,
                checkedTrackColor = LunaColors.Gold.copy(alpha = 0.3f)
            )
        )
    }
}

@Composable
private fun SettingsClickItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = LunaColors.Gold, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 16.sp, color = Color.White)
            subtitle?.let {
                Text(text = it, fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.3f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsInfoItem(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = LunaColors.Gold, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, fontSize = 16.sp, color = Color.White, modifier = Modifier.weight(1f))
        Text(text = subtitle, fontSize = 14.sp, color = Color.White.copy(alpha = 0.5f))
    }
}
