package io.github.recrivenvi.mishkax.di

import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module
import io.github.recrivenvi.mishkax.data.backup.BackupManager
import io.github.recrivenvi.mishkax.data.database.getAppDatabase
import io.github.recrivenvi.mishkax.platform.AppListProvider
import io.github.recrivenvi.mishkax.platform.BootStartManager
import io.github.recrivenvi.mishkax.platform.PlatformStorage
import io.github.recrivenvi.mishkax.platform.PlatformSystemInfo
import io.github.recrivenvi.mishkax.platform.ProxyServiceController
import io.github.recrivenvi.mishkax.platform.WifiPolicyController
import io.github.recrivenvi.mishkax.platform.privileged.DeviceCapabilityProvider
import io.github.recrivenvi.mishkax.platform.privileged.DeviceCapabilityProviderImpl
import io.github.recrivenvi.mishkax.service.ProfileUpdateScheduler
import io.github.recrivenvi.mishkax.service.VpnNotificationPublisher

/**
 * Android 平台单例：均绑定 application Context（`androidContext()`）。
 * 需 Activity 上下文的资源（FilePicker / VPN 授权 launcher）由 MainActivity 直接持有，不入 Koin。
 */
val androidPlatformModule: Module = module {
    single { getAppDatabase(androidContext()) }
    single { PlatformStorage(androidContext()) }
    single { PlatformSystemInfo(androidContext()) }
    single<DeviceCapabilityProvider> { DeviceCapabilityProviderImpl(androidContext()) }
    // 启动时检查上次进程退出时未完成的联网恢复。
    single(createdAtStart = true) { VpnNotificationPublisher(androidContext(), get(), get(), get()) }
    single { ProxyServiceController(androidContext()) }
    single { AppListProvider(androidContext()) }
    single { WifiPolicyController(androidContext()) }
    single { BootStartManager(androidContext()) }
    single { BackupManager(androidContext(), get(), get(), get(), get()) }
    single { ProfileUpdateScheduler(androidContext(), get(), get()) }
}
