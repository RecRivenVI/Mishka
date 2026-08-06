package io.github.recrivenvi.mishkax

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import io.github.recrivenvi.mishkax.platform.BootStartManager
import io.github.recrivenvi.mishkax.platform.FilePicker
import io.github.recrivenvi.mishkax.platform.PlatformStorage
import io.github.recrivenvi.mishkax.platform.WifiPolicyController
import io.github.recrivenvi.mishkax.ui.component.blur.LocalBlurEnabled
import io.github.recrivenvi.mishkax.ui.component.blur.LocalTopBarBlurStyle
import io.github.recrivenvi.mishkax.ui.navigation.AppNavigation
import io.github.recrivenvi.mishkax.ui.theme.LocalAppDarkMode
import io.github.recrivenvi.mishkax.ui.theme.LocalAppMonetEnabled
import io.github.recrivenvi.mishkax.ui.theme.LocalContainerSize
import io.github.recrivenvi.mishkax.ui.theme.LocalPlatformDensity
import io.github.recrivenvi.mishkax.ui.theme.ThemeAccentColor
import io.github.recrivenvi.mishkax.ui.theme.ThemeConfig
import io.github.recrivenvi.mishkax.ui.theme.resolveIsDark
import io.github.recrivenvi.mishkax.viewmodel.AppProxyViewModel
import io.github.recrivenvi.mishkax.viewmodel.AutomationViewModel
import io.github.recrivenvi.mishkax.viewmodel.BackupViewModel
import io.github.recrivenvi.mishkax.viewmodel.ConnectionViewModel
import io.github.recrivenvi.mishkax.viewmodel.DnsQueryViewModel
import io.github.recrivenvi.mishkax.viewmodel.ExternalControlViewModel
import io.github.recrivenvi.mishkax.viewmodel.HomeViewModel
import io.github.recrivenvi.mishkax.viewmodel.LogViewModel
import io.github.recrivenvi.mishkax.viewmodel.MetaSettingsViewModel
import io.github.recrivenvi.mishkax.viewmodel.NetworkSettingsViewModel
import io.github.recrivenvi.mishkax.viewmodel.NotificationSettingsViewModel
import io.github.recrivenvi.mishkax.viewmodel.OverrideProfileViewModel
import io.github.recrivenvi.mishkax.viewmodel.ProviderViewModel
import io.github.recrivenvi.mishkax.viewmodel.ProxyViewModel
import io.github.recrivenvi.mishkax.viewmodel.SubscriptionViewModel
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.platformDynamicColors

@Composable
fun App(
    themeConfig: ThemeConfig = ThemeConfig(),
    onThemeConfigChange: (ThemeConfig) -> Unit = {},
    homeViewModel: HomeViewModel? = null,
    subscriptionViewModel: SubscriptionViewModel? = null,
    overrideProfileViewModel: OverrideProfileViewModel? = null,
    proxyViewModel: ProxyViewModel? = null,
    logViewModel: LogViewModel? = null,
    providerViewModel: ProviderViewModel? = null,
    connectionViewModel: ConnectionViewModel? = null,
    dnsQueryViewModel: DnsQueryViewModel? = null,
    networkSettingsViewModel: NetworkSettingsViewModel? = null,
    notificationSettingsViewModel: NotificationSettingsViewModel? = null,
    metaSettingsViewModel: MetaSettingsViewModel? = null,
    externalControlViewModel: ExternalControlViewModel? = null,
    automationViewModel: AutomationViewModel? = null,
    appProxyViewModel: AppProxyViewModel? = null,
    filePicker: FilePicker? = null,
    storage: PlatformStorage? = null,
    bootStartManager: BootStartManager? = null,
    mihomoVersion: String = "",
    onScanQR: ((callback: (String?) -> Unit) -> Unit)? = null,
    wifiPolicyController: WifiPolicyController? = null,
    onRequestWifiPermission: (((Boolean) -> Unit) -> Unit)? = null,
    onPredictiveBackChange: ((Boolean) -> Unit)? = null,
    onHideTaskCardChange: ((Boolean) -> Unit)? = null,
    hasRootPermission: Boolean = false,
    deepLinkImport: DeepLinkImportRequest? = null,
    onDeepLinkImportConsumed: () -> Unit = {},
    backupViewModel: BackupViewModel? = null,
    onRestartApp: () -> Unit = {},
) {
    val isDark = themeConfig.resolveIsDark(isSystemInDarkTheme())
    MishkaXTheme(themeConfig, isDark) {
        val currentDensity = LocalDensity.current
        val appDensity = remember(currentDensity, themeConfig.densityScale) {
            Density(
                density = currentDensity.density * themeConfig.densityScale,
                fontScale = currentDensity.fontScale,
            )
        }
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val containerSize = IntSize(constraints.maxWidth, constraints.maxHeight)
            CompositionLocalProvider(
                LocalAppDarkMode provides isDark,
                LocalAppMonetEnabled provides themeConfig.useMonet,
                LocalPlatformDensity provides currentDensity,
                LocalDensity provides appDensity,
                LocalContainerSize provides containerSize,
                LocalBlurEnabled provides themeConfig.blurEnabled,
                LocalTopBarBlurStyle provides themeConfig.topBarBlurStyle,
            ) {
                AppNavigation(
                    themeConfig = themeConfig,
                    onThemeConfigChange = onThemeConfigChange,
                    homeViewModel = homeViewModel,
                    subscriptionViewModel = subscriptionViewModel,
                    overrideProfileViewModel = overrideProfileViewModel,
                    proxyViewModel = proxyViewModel,
                    logViewModel = logViewModel,
                    providerViewModel = providerViewModel,
                    connectionViewModel = connectionViewModel,
                    dnsQueryViewModel = dnsQueryViewModel,
                    networkSettingsViewModel = networkSettingsViewModel,
                    notificationSettingsViewModel = notificationSettingsViewModel,
                    metaSettingsViewModel = metaSettingsViewModel,
                    externalControlViewModel = externalControlViewModel,
                    automationViewModel = automationViewModel,
                    appProxyViewModel = appProxyViewModel,
                    filePicker = filePicker,
                    storage = storage,
                    bootStartManager = bootStartManager,
                    mihomoVersion = mihomoVersion,
                    onScanQR = onScanQR,
                    wifiPolicyController = wifiPolicyController,
                    onRequestWifiPermission = onRequestWifiPermission,
                    onPredictiveBackChange = onPredictiveBackChange,
                    onHideTaskCardChange = onHideTaskCardChange,
                    hasRootPermission = hasRootPermission,
                    deepLinkImport = deepLinkImport,
                    onDeepLinkImportConsumed = onDeepLinkImportConsumed,
                    backupViewModel = backupViewModel,
                    onRestartApp = onRestartApp,
                )
            }
        }
    }
}

@Composable
private fun MishkaXTheme(themeConfig: ThemeConfig, isDark: Boolean, content: @Composable () -> Unit) {
    val colorSchemeMode = when {
        !themeConfig.useMonet && themeConfig.colorMode == 1 -> ColorSchemeMode.Light
        !themeConfig.useMonet && themeConfig.colorMode == 2 -> ColorSchemeMode.Dark
        !themeConfig.useMonet -> ColorSchemeMode.System
        themeConfig.colorMode == 1 -> ColorSchemeMode.MonetLight
        themeConfig.colorMode == 2 -> ColorSchemeMode.MonetDark
        else -> ColorSchemeMode.MonetSystem
    }
    val systemSeedColor = if (themeConfig.useMonet && themeConfig.accentColor == ThemeAccentColor.Default) {
        platformDynamicColors(isDark).primary
    } else {
        null
    }
    val keyColor = when {
        !themeConfig.useMonet -> null
        themeConfig.accentColor == ThemeAccentColor.Default -> systemSeedColor
        else -> themeConfig.accentColor.seedColor
    }
    val controller = remember(colorSchemeMode, keyColor, themeConfig.paletteStyle, isDark) {
        ThemeController(
            colorSchemeMode = colorSchemeMode,
            keyColor = keyColor,
            colorSpec = ThemeColorSpec.Spec2025,
            paletteStyle = themeConfig.paletteStyle,
            isDark = isDark,
        )
    }
    // 只有 controller 重载会向玻璃组件传递 Monet 模式。内层仅覆盖色板，切换纯黑时保留导航树。
    MiuixTheme(controller = controller) {
        val colors = MiuixTheme.colorScheme
        val palette = if (themeConfig.useMonet && themeConfig.pureBlack && isDark) {
            colors.copy(background = Color.Black, surface = Color.Black)
        } else {
            colors
        }
        MiuixTheme(colors = palette, content = content)
    }
}
