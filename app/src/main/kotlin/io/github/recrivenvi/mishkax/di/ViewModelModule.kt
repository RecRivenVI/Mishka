package io.github.recrivenvi.mishkax.di

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import io.github.recrivenvi.mishkax.domain.repository.SubscriptionRepository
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

/**
 * ViewModel 装配。单 Activity 应用，ViewModel 生命周期与进程一致，用 single；
 * 组合根（MainActivity）从 Koin 取图后透传给 App，屏幕保持参数化，无需 koinViewModel。
 */
val viewModelModule = module {
    single {
        HomeViewModel(
            serviceController = get(),
            overrideStore = get(),
            connectionManager = get(),
            latencyTester = get(),
            systemInfo = get(),
            getActiveSubscriptionId = { get<SubscriptionRepository>().getActive()?.id },
            activeSubscription = get<SubscriptionRepository>().activeSubscription,
            onLiveProviderInfo = get<SubscriptionRepository>()::setLiveProviderInfo,
        )
    }
    single { SubscriptionViewModel(get(), get(), get(), get(), androidContext()) }
    single { OverrideProfileViewModel(get(), get(), get(), androidContext()) }
    single {
        ProxyViewModel(
            selectionDao = get(),
            getActiveUuid = { get<SubscriptionRepository>().getActive()?.id },
            storage = get(),
        )
    }
    single { AppProxyViewModel(get(), get(), get()) }
    single { NetworkSettingsViewModel(get()) }
    single { NotificationSettingsViewModel(get(), get()) }
    single { MetaSettingsViewModel(get()) }
    single { ExternalControlViewModel(get()) }
    single { AutomationViewModel(get()) }
    single { LogViewModel() }
    single { ProviderViewModel() }
    single { ConnectionViewModel() }
    single { DnsQueryViewModel() }
    single { BackupViewModel(get(), get(), androidContext()) }
}
