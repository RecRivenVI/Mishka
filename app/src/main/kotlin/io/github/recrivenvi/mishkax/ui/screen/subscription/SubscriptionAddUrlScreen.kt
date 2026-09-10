package io.github.recrivenvi.mishkax.ui.screen.subscription

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.recrivenvi.mishkax.R
import io.github.recrivenvi.mishkax.domain.model.ProfileType
import io.github.recrivenvi.mishkax.ui.component.AdaptiveTopAppBar
import io.github.recrivenvi.mishkax.ui.component.BackNavigationIcon
import io.github.recrivenvi.mishkax.ui.component.HintCard
import io.github.recrivenvi.mishkax.ui.component.blur.BlurredBar
import io.github.recrivenvi.mishkax.ui.component.blur.PageBackdropBox
import io.github.recrivenvi.mishkax.ui.component.blur.rememberBlurBackdrop
import io.github.recrivenvi.mishkax.ui.component.overScrollVertical
import io.github.recrivenvi.mishkax.ui.util.horizontalCutoutPadding
import io.github.recrivenvi.mishkax.viewmodel.SubscriptionViewModel
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

private val DigitsOnlyTransformation = InputTransformation {
    if (asCharSequence().any { !it.isDigit() }) revertAllChanges()
}

/**
 * URL 导入配置页面
 */
@Composable
fun SubscriptionAddUrlScreen(
    viewModel: SubscriptionViewModel,
    initialUrl: String = "",
    initialName: String = "",
    initialIntervalMinutes: Long = 0,
    ninja: Boolean = false,
    onBack: () -> Unit = {},
    onSaved: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = MiuixScrollBehavior()
    val nameState = rememberTextFieldState(initialText = initialName)
    val urlState = rememberTextFieldState(initialText = initialUrl)
    val userAgentState = rememberTextFieldState(initialText = if (ninja) ProfileType.NINJA_USER_AGENT else "")
    val ageSecretKeyState = rememberTextFieldState()
    val intervalState = rememberTextFieldState(
        initialText = if (initialIntervalMinutes > 0) initialIntervalMinutes.toString() else "",
    )

    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null

    PageBackdropBox {
        Scaffold(
            popupHost = {},
            topBar = {
                BlurredBar(backdrop = backdrop, blurActive = blurActive) {
                    AdaptiveTopAppBar(
                        title = stringResource(R.string.subscription_config),
                        scrollBehavior = scrollBehavior,
                        navigationIcon = { BackNavigationIcon(onBack) },
                    )
                }
            },
        ) { innerPadding ->
            LazyColumn(
                overscrollEffect = null,
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)
                    .horizontalCutoutPadding()
                    .scrollEndHaptic()
                    .overScrollVertical(scrollBehavior)
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding(),
                ),
            ) {
                item(key = "hint") {
                    HintCard(
                        text = stringResource(R.string.subscription_url_hint),
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
                item(key = "name_title") {
                    SmallTitle(text = stringResource(R.string.subscription_name))
                }
                item(key = "name_field") {
                    TextField(
                        state = nameState,
                        lineLimits = TextFieldLineLimits.SingleLine,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 6.dp),
                        label = stringResource(R.string.subscription_name_auto_placeholder),
                        useLabelAsPlaceholder = true,
                    )
                }
                item(key = "url_title") {
                    SmallTitle(text = stringResource(R.string.subscription_url_label))
                }
                item(key = "url_field") {
                    TextField(
                        state = urlState,
                        lineLimits = TextFieldLineLimits.SingleLine,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 6.dp),
                        label = stringResource(R.string.subscription_url_placeholder),
                        useLabelAsPlaceholder = true,
                    )
                }
                item(key = "user_agent_title") {
                    SmallTitle(text = stringResource(R.string.subscription_user_agent))
                }
                item(key = "user_agent_field") {
                    TextField(
                        state = userAgentState,
                        lineLimits = TextFieldLineLimits.SingleLine,
                        enabled = !ninja,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 6.dp),
                        label = stringResource(R.string.subscription_user_agent_placeholder),
                        useLabelAsPlaceholder = true,
                    )
                }
                if (!ninja) {
                    item(key = "age_secret_key_title") {
                        SmallTitle(text = stringResource(R.string.subscription_age_secret_key))
                    }
                    item(key = "age_secret_key_field") {
                        TextField(
                            state = ageSecretKeyState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .padding(bottom = 6.dp),
                            label = stringResource(R.string.subscription_age_secret_key_placeholder),
                            useLabelAsPlaceholder = true,
                        )
                    }
                }
                item(key = "interval_field") {
                    SmallTitle(text = stringResource(R.string.subscription_auto_update))
                    TextField(
                        state = intervalState,
                        lineLimits = TextFieldLineLimits.SingleLine,
                        inputTransformation = DigitsOnlyTransformation,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = stringResource(R.string.subscription_auto_update_placeholder),
                        useLabelAsPlaceholder = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 12.dp),
                    )
                }
                item(key = "save") {
                    TextButton(
                        text = stringResource(R.string.common_save),
                        onClick = {
                            val intervalMs = (intervalState.text.toString().toLongOrNull() ?: 0) * 60000
                            viewModel.addSubscription(
                                name = nameState.text.toString().trim(),
                                url = urlState.text.toString(),
                                interval = intervalMs,
                                ninja = ninja,
                                userAgent = userAgentState.text.toString().trim(),
                                ageSecretKey = if (ninja) "" else ageSecretKeyState.text.toString().trim(),
                                onComplete = onSaved,
                            )
                        },
                        enabled = urlState.text.isNotBlank() && !uiState.isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 12.dp),
                        colors = ButtonDefaults.textButtonColorsPrimary(),
                    )
                }
                if (uiState.error.isNotEmpty()) {
                    item(key = "error") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            insideMargin = PaddingValues(16.dp),
                        ) {
                            Text(
                                text = uiState.error,
                                fontSize = 14.sp,
                                color = MiuixTheme.colorScheme.primary,
                            )
                        }
                    }
                }
                item(key = "bottom_spacer") {
                    Spacer(
                        Modifier
                            .height(24.dp)
                            .navigationBarsPadding()
                    )
                }
            }
        }

        ImportProgressDialog(
            show = uiState.isLoading,
            step = uiState.importProgress?.let { importStepLabel(it) } ?: stringResource(R.string.common_processing),
            onCancel = { viewModel.cancelCurrentUpdate() },
        )
    }
}
