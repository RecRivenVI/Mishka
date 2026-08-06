package io.github.recrivenvi.mishkax.platform.privileged

import android.annotation.SuppressLint
import android.content.Context
import android.net.IConnectivityManager
import android.os.ServiceManager
import android.util.Log

@SuppressLint("PrivateApi")
internal class DefaultPrivilegedService : PrivilegedOperations {
    companion object {
        private const val TAG = "PrivilegedService"
        private const val FIREWALL_CHAIN_OEM_DENY_3 = 9
        private const val FIREWALL_RULE_DEFAULT = 0
        private const val FIREWALL_RULE_ALLOW = 1
        private const val FIREWALL_RULE_DENY = 2
    }

    private val connectivityManager: IConnectivityManager by lazy {
        val original = ServiceManager.getService(Context.CONNECTIVITY_SERVICE)
        IConnectivityManager.Stub.asInterface(original)
    }

    override fun isPackageNetworkingEnabled(uid: Int): Boolean? =
        try {
            when (connectivityManager.getUidFirewallRule(FIREWALL_CHAIN_OEM_DENY_3, uid)) {
                FIREWALL_RULE_DEFAULT, FIREWALL_RULE_ALLOW -> true
                FIREWALL_RULE_DENY -> false
                else -> null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to query UID firewall rule", e)
            null
        } catch (_: NoSuchMethodError) {
            null
        }

    override fun isPackageFirewallChainEnabled(): Boolean? =
        try {
            connectivityManager.getFirewallChainEnabled(FIREWALL_CHAIN_OEM_DENY_3)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to query firewall chain", e)
            null
        } catch (_: NoSuchMethodError) {
            null
        }

    override fun setPackageFirewallChainEnabled(enabled: Boolean): Boolean =
        try {
            connectivityManager.setFirewallChainEnabled(FIREWALL_CHAIN_OEM_DENY_3, enabled)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set firewall chain", e)
            false
        }

    override fun setPackageNetworkingEnabled(uid: Int, enabled: Boolean): Boolean =
        try {
            val rule = if (enabled) FIREWALL_RULE_DEFAULT else FIREWALL_RULE_DENY
            connectivityManager.setUidFirewallRule(FIREWALL_CHAIN_OEM_DENY_3, uid, rule)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set networking", e)
            false
        }
}
