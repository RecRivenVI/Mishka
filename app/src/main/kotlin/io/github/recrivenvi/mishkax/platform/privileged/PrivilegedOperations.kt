package io.github.recrivenvi.mishkax.platform.privileged

internal interface PrivilegedOperations {
    fun isPackageNetworkingEnabled(uid: Int): Boolean?
    fun isPackageFirewallChainEnabled(): Boolean?
    fun setPackageFirewallChainEnabled(enabled: Boolean): Boolean
    fun setPackageNetworkingEnabled(uid: Int, enabled: Boolean): Boolean
}
