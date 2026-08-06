package io.github.recrivenvi.mishkax.platform.privileged

import android.content.Context
import android.os.Binder
import android.os.IBinder
import android.os.ParcelFileDescriptor
import android.system.Os
import android.util.Log
import androidx.annotation.Keep
import java.io.Closeable
import kotlin.system.exitProcess

/** Root 与 Shizuku 都只暴露通知窗口，不转发任意系统 Binder 事务。 */
@Keep
class NotificationNetworkService @Keep constructor(private val context: Context) :
    INotificationNetwork.Stub(), Closeable {
    private val ownerUid = context.applicationInfo.uid
    private val ownerDeath = IBinder.DeathRecipient { destroy() }
    private var journal: ParcelFileDescriptor.AutoCloseOutputStream? = null

    @Volatile
    private var network: PrivilegedNetworkSession? = null

    @Volatile
    private var closing = false

    @Synchronized
    override fun attachOwner(owner: IBinder, journal: ParcelFileDescriptor, bootCount: Int, authorizer: String) {
        val output = ParcelFileDescriptor.AutoCloseOutputStream(journal)
        try {
            asHelper {
                check(!closing && network == null) { "Notification service already attached or closed" }
                val uid = context.packageManager.getPackageUid(XmsfRecoveryStore.PACKAGE, 0)
                val bytes = ByteArray(XmsfRecoveryStore.SIZE)
                Os.pread(output.fd, bytes, 0, bytes.size, 0)
                val store = XmsfRecoveryStore(uid, bootCount, bytes) { record ->
                    check(Os.pwrite(output.fd, record, 0, record.size, 0) == record.size)
                }
                owner.linkToDeath(ownerDeath, 0)
                this.journal = output
                network = PrivilegedNetworkSession(
                    DefaultPrivilegedService(), store, Authorizer.fromStorage(authorizer),
                )
            }
        } catch (error: Exception) {
            output.close()
            throw error
        }
    }

    override fun beginWindow(): Boolean = asHelper { network?.beginWindow() == true }

    override fun restore(): Boolean = asHelper { network?.restore() == true }

    private inline fun <T> asHelper(action: () -> T): T {
        check(Binder.getCallingUid() == ownerUid) { "Unexpected notification session caller" }
        // 系统服务必须看到辅助进程的身份。
        val identity = Binder.clearCallingIdentity()
        return try {
            action()
        } finally {
            Binder.restoreCallingIdentity(identity)
        }
    }

    override fun finish() = asHelper { close() }

    @Synchronized
    override fun close() {
        if (closing) return
        closing = true
        val identity = Binder.clearCallingIdentity()
        try {
            if (network?.close() == false) Log.e(TAG, "Failed to restore XMSF networking")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to close notification window", e)
        } finally {
            Binder.restoreCallingIdentity(identity)
            journal?.close()
        }
    }

    override fun destroy() {
        try {
            close()
        } finally {
            exitProcess(0)
        }
    }

    private companion object {
        const val TAG = "NotificationNetwork"
    }
}
