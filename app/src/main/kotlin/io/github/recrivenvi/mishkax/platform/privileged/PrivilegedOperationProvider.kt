package io.github.recrivenvi.mishkax.platform.privileged

import android.content.Context
import android.os.Binder
import android.os.IBinder
import android.os.ParcelFileDescriptor
import com.rosan.app_process.AppProcess
import io.github.recrivenvi.mishkax.platform.BootSession
import java.io.Closeable
import java.io.File

internal class PrivilegedOperationProvider(private val context: Context) {
    private val owner = Binder()
    private val file by lazy { File(context.noBackupFilesDir, "xmsf-window") }
    private val bootCount by lazy { BootSession.bootCount(context) }

    fun pendingAuthorizer(): Authorizer? {
        if (file.length() != XmsfRecoveryStore.SIZE.toLong()) return null
        val boot = bootCount ?: return null
        val uid = context.packageManager.getPackageUid(XmsfRecoveryStore.PACKAGE, 0)
        return XmsfRecoveryStore.decode(file.readBytes(), uid, boot)?.authorizer
    }

    fun openSession(authorizer: Authorizer, onDeath: IBinder.DeathRecipient): DirectPrivilegedSession {
        val boot = checkNotNull(bootCount) { "Boot count unavailable" }
        val handle: Closeable
        val remote: INotificationNetwork
        when (authorizer) {
            Authorizer.Root -> {
                handle = AppProcess.start(context, NotificationNetworkService::class.java)
                remote = INotificationNetwork.Stub.asInterface(handle.binder)
            }
            Authorizer.Shizuku -> {
                handle = ShizukuProcessSession(context).connect()
                remote = handle.remote
            }
            Authorizer.None -> error("No notification authorizer selected")
        }
        try {
            val mode = ParcelFileDescriptor.MODE_CREATE or ParcelFileDescriptor.MODE_READ_WRITE
            ParcelFileDescriptor.open(file, mode).use {
                remote.attachOwner(owner, it, boot, authorizer.storageValue)
            }
            remote.asBinder().linkToDeath(onDeath, 0)
            return DirectPrivilegedSession(authorizer, remote, handle, onDeath)
        } catch (e: Exception) {
            handle.close()
            throw e
        }
    }
}
