package io.github.recrivenvi.mishkax.di

import android.util.Log
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import io.github.recrivenvi.mishkax.R
import io.github.recrivenvi.mishkax.data.api.MihomoConnectionManager
import io.github.recrivenvi.mishkax.data.api.RuleLatencyTester
import io.github.recrivenvi.mishkax.data.database.AppDatabase
import io.github.recrivenvi.mishkax.data.repository.OverrideJsonStore
import io.github.recrivenvi.mishkax.data.repository.OverrideProfileRepositoryImpl
import io.github.recrivenvi.mishkax.data.repository.ProfileProcessor
import io.github.recrivenvi.mishkax.data.repository.SubscriptionProxyResolver
import io.github.recrivenvi.mishkax.data.repository.SubscriptionRepositoryImpl
import io.github.recrivenvi.mishkax.data.store.OverrideProfileStore
import io.github.recrivenvi.mishkax.data.store.ProfileTransformWriter
import io.github.recrivenvi.mishkax.domain.repository.OverrideProfileRepository
import io.github.recrivenvi.mishkax.domain.repository.SubscriptionRepository

/**
 * data 层 Koin 装配：仓库 / 存储 / 处理器。
 * Android 单例（AppDatabase / PlatformStorage / 各控制器）由 `androidPlatformModule` 提供；
 * ProfileFileManager 实现由 `androidAppModule` 绑定。
 */
val dataModule = module {
    // SupervisorJob 只隔离兄弟协程，救不了协程自己：未捕获异常会冒到默认 handler 打崩进程。
    // 各消费方仍要在 collect 体内自行兜住副作用（见 SubscriptionRepositoryImpl），这里是最后一道网
    single<CoroutineScope> {
        val handler = CoroutineExceptionHandler { _, e ->
            Log.e("AppScope", "uncaught in shared scope", e)
        }
        CoroutineScope(SupervisorJob() + Dispatchers.Default + handler)
    }

    single { get<AppDatabase>().importedDao() }
    single { get<AppDatabase>().pendingDao() }
    single { get<AppDatabase>().selectionDao() }

    single { OverrideJsonStore(get(), get()) }
    single { OverrideProfileStore(get()) }
    single { ProfileTransformWriter(get(), get()) }
    single { SubscriptionProxyResolver(get(), get()) }
    single<OverrideProfileRepository> {
        OverrideProfileRepositoryImpl(get(), get(), get(), get(), get(), get())
    }
    single { RuleLatencyTester(get()) }
    single { MihomoConnectionManager(get()) }

    single { SubscriptionRepositoryImpl(get(), get(), get(), get(), getOrNull(), get(), get()) }
    single<SubscriptionRepository> { get<SubscriptionRepositoryImpl>() }

    factory {
        ProfileProcessor(
            repo = get(),
            fileManager = get(),
            defaultProfileName = androidContext().getString(R.string.subscription_default_name),
            proxyResolver = get(),
        )
    }
}
