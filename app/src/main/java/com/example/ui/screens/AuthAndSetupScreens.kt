package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.BuildConfig
import com.example.R
import com.example.data.onGoogleSignInClicked
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.ui.components.GlowCard
import com.example.ui.components.NightArenaBackground
import com.example.ui.components.PrimaryRedButton
import com.example.ui.theme.BrushDisplayFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBorder
import com.example.ui.theme.HotRed
import com.example.ui.theme.MutedText
import com.example.ui.theme.NightBgBottom
import com.example.ui.theme.PrizeGold
import com.example.ui.theme.PureWhite

@Composable
fun AuthScreen(
    lang: AppLanguage,
    onToggleLang: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(NightBgBottom)) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_banner),
            contentDescription = AppStrings.BRAND_NAME,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x6605060F),
                            Color(0xCC05060F),
                            Color(0xF7000000)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CardSurface.copy(alpha = 0.85f),
                    onClick = onToggleLang,
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("auth_lang_toggle")
                ) {
                    Text(
                        text = lang.toggleLabel,
                        color = PureWhite,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Text(
                text = AppStrings.BRAND_NAME,
                fontFamily = BrushDisplayFont,
                fontSize = 38.sp,
                color = PureWhite,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = AppStrings.TAGLINE,
                style = MaterialTheme.typography.titleMedium,
                color = PrizeGold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = AppStrings.str(
                    lang,
                    "ফ্রি ফায়ার কাস্টম টুর্নামেন্টে অংশ নিন, খেলুন এবং জিতুন রিয়েল পুরস্কার!",
                    "Join Free Fire custom tournaments, play smart, and win real prizes!"
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = PureWhite.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            if (errorMsg != null) {
                GlowCard(borderColor = HotRed, modifier = Modifier.padding(bottom = 12.dp)) {
                    Text(text = errorMsg!!, color = HotRed, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Button(
                onClick = {
                    errorMsg = null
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
                            errorMsg = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                        }
                    )
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HotRed,
                    contentColor = PureWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = PureWhite,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = AppStrings.signInWithGoogle(lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            Text(
                text = "v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.labelSmall,
                color = MutedText
            )
        }
    }
}

@Composable
fun ProfileSetupScreen(
    lang: AppLanguage,
    defaultEmail: String,
    defaultName: String,
    isBusy: Boolean,
    onSubmit: (username: String, phone: String, inGameName: String) -> Unit
) {
    var username by remember { mutableStateOf(defaultName.ifBlank { "Player" }) }
    var phone by remember { mutableStateOf("+8801") }
    var ign by remember { mutableStateOf("") }
    var termsAccepted by remember { mutableStateOf(true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    NightArenaBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = AppStrings.BRAND_NAME,
                fontFamily = BrushDisplayFont,
                fontSize = 28.sp,
                color = PureWhite
            )
            Text(
                text = AppStrings.completeProfileTitle(lang),
                style = MaterialTheme.typography.headlineSmall,
                color = PrizeGold
            )
            Text(
                text = defaultEmail,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedText
            )

            GlowCard {
                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricBlue,
                    unfocusedBorderColor = ElectricBlueBorder,
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    focusedLabelColor = ElectricBlue,
                    unfocusedLabelColor = MutedText
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(AppStrings.usernameLabel(lang)) },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = ElectricBlue) },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("setup_username_input")
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(AppStrings.phoneLabel(lang)) },
                    leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = ElectricBlue) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("setup_phone_input")
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = ign,
                    onValueChange = { ign = it },
                    label = { Text(AppStrings.ignLabel(lang)) },
                    leadingIcon = { Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = PrizeGold) },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("setup_ign_input")
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = termsAccepted,
                        onCheckedChange = { termsAccepted = it },
                        colors = CheckboxDefaults.colors(checkedColor = ElectricBlue)
                    )
                    Text(
                        text = AppStrings.acceptTerms(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite
                    )
                }
            }

            if (validationError != null) {
                Text(text = validationError!!, color = HotRed, style = MaterialTheme.typography.bodyMedium)
            }

            PrimaryRedButton(
                text = if (isBusy) "..." else AppStrings.saveAndContinue(lang),
                enabled = !isBusy,
                testTag = "profile_setup_submit",
                onClick = {
                    val cleanName = username.trim()
                    val cleanPhone = phone.trim()
                    if (cleanName.length < 2) {
                        validationError = AppStrings.str(lang, "কমপক্ষে ২ অক্ষরের ইউজারনেম দিন", "Username must be at least 2 characters")
                    } else if (!cleanPhone.startsWith("+88") || cleanPhone.length < 11) {
                        validationError = AppStrings.str(lang, "+88 সহ সঠিক ফোন নাম্বার দিন", "Enter valid +88 phone number")
                    } else if (!termsAccepted) {
                        validationError = AppStrings.str(lang, "শর্তাবলী গ্রহণ করুন", "Please accept the terms")
                    } else {
                        validationError = null
                        onSubmit(cleanName, cleanPhone, ign.trim().ifBlank { cleanName })
                    }
                }
            )

            Spacer(Modifier.height(16.dp))
            Text(
                text = "v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.labelSmall,
                color = MutedText,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}
