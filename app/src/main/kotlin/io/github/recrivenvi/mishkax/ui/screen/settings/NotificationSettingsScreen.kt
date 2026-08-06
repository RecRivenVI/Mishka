package io.github.recrivenvi.mishkax.ui.screen.settings

import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import io.github.recrivenvi.mishkax.R
import io.github.recrivenvi.mishkax.platform.VpnNotificationStyle
import io.github.recrivenvi.mishkax.platform.privileged.Authorizer
import io.github.recrivenvi.mishkax.platform.privileged.RootMode
import io.github.recrivenvi.mishkax.platform.privileged.ShizukuMode
import io.github.recrivenvi.mishkax.platform.privileged.ShizukuPermissionResult
import io.github.recrivenvi.mishkax.platform.resolveEffectiveStyle
import io.github.recrivenvi.mishkax.ui.component.AdaptiveTopAppBar
import io.github.recrivenvi.mishkax.ui.component.BackNavigationIcon
import io.github.recrivenvi.mishkax.ui.component.CardItem
import io.github.recrivenvi.mishkax.ui.component.CardSegment
import io.github.recrivenvi.mishkax.ui.component.GlassDialogTextButton
import io.github.recrivenvi.mishkax.ui.component.blur.BlurredBar
import io.github.recrivenvi.mishkax.ui.component.blur.LocalPageBackdrop
import io.github.recrivenvi.mishkax.ui.component.blur.PageBackdropBox
import io.github.recrivenvi.mishkax.ui.component.blur.rememberBlurBackdrop
import io.github.recrivenvi.mishkax.ui.component.groupedCardItems
import io.github.recrivenvi.mishkax.ui.component.overScrollVertical
import io.github.recrivenvi.mishkax.ui.util.horizontalCutoutPadding
import io.github.recrivenvi.mishkax.viewmodel.NotificationSettingsUiState
import io.github.recrivenvi.mishkax.viewmodel.NotificationSettingsViewModel
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.SnackbarDuration
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.RadioButtonLocation
import top.yukonga.miuix.kmp.preference.RadioButtonPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

@Composable
fun NotificationSettingsScreen(
    viewModel: NotificationSettingsViewModel,
    onBack: () -> Unit = {},
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null
    val snackbarHostState = remember { SnackbarHostState() }
    val shizukuNotRunningMessage =
        stringResource(R.string.notification_shizuku_not_running_snackbar)
    val shizukuNotGrantedMessage =
        stringResource(R.string.notification_shizuku_not_granted_snackbar)

    LaunchedEffect(Unit) {
        viewModel.refreshCapability()
    }
    LaunchedEffect(viewModel, shizukuNotRunningMessage, shizukuNotGrantedMessage) {
        viewModel.shizukuPermissionFailures.collect { failure ->
            // showSnackbar 会挂起到该条结束；每条独立启动才能交给 miuix Host 并发堆叠。
            launch {
                snackbarHostState.showSnackbar(
                    message = if (failure == ShizukuPermissionResult.NotRunning) {
                        shizukuNotRunningMessage
                    } else {
                        shizukuNotGrantedMessage
                    },
                    withDismissAction = true,
                    duration = SnackbarDuration.Long,
                )
            }
        }
    }

    val styleOptions = buildStyleOptions(uiState)
    val styleItems = styleOptions.map { it.label }
    val effectiveStyle = resolveEffectiveStyle(
        selectedStyle = uiState.style,
        miIslandAvailable = uiState.miIslandAvailable,
        liveActivityAvailable = uiState.liveActivityAvailable,
    )
    val styleIndex =
        styleOptions.indexOfFirst { it.style == effectiveStyle }.takeIf { it >= 0 } ?: 0
    val styleSelectionEnabled = styleOptions.size > 1
    val showMiIslandOptions = effectiveStyle == VpnNotificationStyle.MiIsland
    var showAuthorizerDialog by remember(showMiIslandOptions) { mutableStateOf(false) }
    val selectAuthorizer by rememberUpdatedState(viewModel::selectBypassAuthorizer)

    val selectedBypassAuthorizer = uiState.authorizer.takeIf {
        uiState.miIslandBypassRestriction
    } ?: Authorizer.None
    val rootManager = rootManagerName(uiState.rootMode)
    val selectedAuthorizerAvailable = when (selectedBypassAuthorizer) {
        Authorizer.None -> false
        Authorizer.Shizuku -> uiState.shizukuMode == ShizukuMode.Authorized
        Authorizer.Root -> uiState.rootMode != RootMode.None
    }
    val authorizerOptions = listOf(
        AuthorizerOption(
            Authorizer.None,
            stringResource(R.string.notification_authorizer_none),
            true,
        ),
        AuthorizerOption(
            Authorizer.Shizuku,
            stringResource(R.string.notification_authorizer_shizuku),
            true,
        ),
        AuthorizerOption(
            Authorizer.Root,
            if (rootManager == null) {
                stringResource(R.string.notification_authorizer_root)
            } else {
                stringResource(R.string.notification_authorizer_root_with_manager, rootManager)
            },
            uiState.rootMode != RootMode.None,
        ),
    )
    val selectedAuthorizer = authorizerOptions.first { it.authorizer == selectedBypassAuthorizer }

    PageBackdropBox {
        Scaffold(
            popupHost = {},
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                BlurredBar(backdrop = backdrop, blurActive = blurActive) {
                    AdaptiveTopAppBar(
                        title = stringResource(R.string.notification_settings),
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
                contentPadding = PaddingValues(top = innerPadding.calculateTopPadding()),
            ) {
                item(key = "notification_style:picker") {
                    val bottomCornerRadius by animateDpAsState(
                        targetValue = if (showMiIslandOptions) 0.dp else 16.dp,
                        animationSpec = tween(300),
                        label = "notification-style-bottom-corner",
                    )
                    CardSegment(
                        isFirst = true,
                        isLast = false,
                        outerBottomPadding = 0.dp,
                        bottomCornerRadius = bottomCornerRadius,
                    ) {
                        GlassDropdownPreference(
                            backdrop = LocalPageBackdrop.current,
                            items = styleItems,
                            selectedIndex = styleIndex,
                            title = stringResource(R.string.notification_style),
                            summary = if (styleSelectionEnabled) null else {
                                stringResource(
                                    if (uiState.miIslandProtocolSupported || uiState.liveActivityPlatformSupported) {
                                        R.string.notification_style_permission_required_desc
                                    } else {
                                        R.string.notification_style_unsupported_desc
                                    },
                                )
                            },
                            enabled = styleSelectionEnabled,
                            onSelectedIndexChange = { index ->
                                styleOptions.getOrNull(index)?.style?.let(viewModel::setStyle)
                            },
                        )
                    }
                }
                item(key = "notification_style:bypass") {
                    CapturedAnimatedVisibility(
                        visible = showMiIslandOptions,
                        enter = fadeIn(tween(300)) + expandVertically(tween(300)),
                        exit = fadeOut(tween(300)) + shrinkVertically(tween(300)),
                    ) {
                        CardSegment(isFirst = false, isLast = false) {
                            ArrowPreference(
                                title = stringResource(R.string.notification_mi_island_bypass),
                                summary = stringResource(
                                    if (selectedAuthorizerAvailable) {
                                        R.string.notification_mi_island_bypass_summary
                                    } else {
                                        R.string.notification_mi_island_bypass_summary_no_privilege
                                    },
                                ),
                                onClick = { showAuthorizerDialog = true },
                                holdDownState = showAuthorizerDialog,
                                endActions = {
                                    Text(
                                        text = selectedAuthorizer.label,
                                        style = MiuixTheme.textStyles.body2,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                            )
                        }
                    }
                }
                item(key = "notification_style:outerGlow") {
                    CapturedAnimatedVisibility(
                        visible = showMiIslandOptions,
                        enter = fadeIn(tween(300)) + expandVertically(tween(300)),
                        exit = fadeOut(tween(300)) + shrinkVertically(tween(300)),
                    ) {
                        CardSegment(isFirst = false, isLast = true) {
                            SwitchPreference(
                                title = stringResource(R.string.notification_mi_island_outer_glow),
                                summary = stringResource(R.string.notification_mi_island_outer_glow_summary),
                                checked = uiState.miIslandOuterGlow,
                                onCheckedChange = viewModel::setMiIslandOuterGlow,
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }

                item { SmallTitle(text = stringResource(R.string.notification_section_preferences)) }
                groupedCardItems(
                    keyPrefix = "notification_preferences",
                    outerBottomPadding = 12.dp,
                    items = listOf(
                        CardItem("dynamicNotification") {
                            SwitchPreference(
                                title = stringResource(R.string.settings_dynamic_notification),
                                summary = stringResource(
                                    if (uiState.isVpnMode) {
                                        R.string.settings_dynamic_notification_summary
                                    } else {
                                        R.string.settings_dynamic_notification_summary_root_unsupported
                                    },
                                ),
                                checked = uiState.dynamicNotification && uiState.isVpnMode,
                                enabled = uiState.isVpnMode,
                                onCheckedChange = viewModel::setDynamicNotification,
                            )
                        },
                    ),
                )
                item {
                    Spacer(
                        Modifier
                            .height(24.dp)
                            .navigationBarsPadding(),
                    )
                }
            }
        }

        GlassDialog(
            show = showAuthorizerDialog,
            backdrop = LocalPageBackdrop.current,
            title = stringResource(R.string.notification_mi_island_bypass),
            summary = stringResource(R.string.notification_mi_island_network_notice),
            onDismissRequest = { showAuthorizerDialog = false },
        ) {
            Column(modifier = Modifier.heightIn(max = 500.dp)) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                ) {
                    authorizerOptions.forEach { option ->
                        val selected = option.authorizer == selectedBypassAuthorizer
                        RadioButtonPreference(
                            title = option.label,
                            selected = selected,
                            enabled = option.enabled,
                            radioButtonLocation = RadioButtonLocation.End,
                            onClick = {
                                showAuthorizerDialog = false
                                // 已选但未授权的 Shizuku 仍需允许重试授权。
                                if (!selected || option.authorizer == Authorizer.Shizuku && !selectedAuthorizerAvailable) {
                                    selectAuthorizer(option.authorizer)
                                }
                            },
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                GlassDialogTextButton(
                    text = stringResource(R.string.common_cancel),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { showAuthorizerDialog = false },
                )
            }
        }
    }
}

private data class StyleOption(
    val style: VpnNotificationStyle,
    val label: String,
)

private data class AuthorizerOption(
    val authorizer: Authorizer,
    val label: String,
    val enabled: Boolean,
)

@Composable
private fun buildStyleOptions(uiState: NotificationSettingsUiState): List<StyleOption> =
    buildList {
        add(
            StyleOption(
                VpnNotificationStyle.Standard,
                stringResource(R.string.notification_style_standard)
            )
        )
        if (uiState.liveActivityAvailable) {
            add(
                StyleOption(
                    VpnNotificationStyle.LiveActivity,
                    stringResource(R.string.notification_style_live_activity)
                )
            )
        }
        if (uiState.miIslandAvailable) {
            add(
                StyleOption(
                    VpnNotificationStyle.MiIsland,
                    stringResource(R.string.notification_style_mi_island)
                )
            )
        }
    }

private fun rootManagerName(rootMode: RootMode): String? = when (rootMode) {
    RootMode.None, RootMode.Other -> null
    RootMode.Magisk -> "Magisk"
    RootMode.KernelSU -> "KernelSU"
    RootMode.APatch -> "APatch"
}
