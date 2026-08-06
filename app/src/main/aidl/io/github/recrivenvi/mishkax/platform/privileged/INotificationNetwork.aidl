package io.github.recrivenvi.mishkax.platform.privileged;

import android.os.ParcelFileDescriptor;

interface INotificationNetwork {
    void destroy() = 16777114;
    void attachOwner(IBinder owner, in ParcelFileDescriptor journal, int bootCount, String authorizer) = 1;
    boolean beginWindow() = 2;
    boolean restore() = 3;
    void finish() = 4;
}
