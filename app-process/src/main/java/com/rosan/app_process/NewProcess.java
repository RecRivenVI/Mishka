package com.rosan.app_process;

import android.app.ActivityThread;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Looper;
import android.os.Process;
import android.util.Log;

import androidx.annotation.Keep;

import org.lsposed.hiddenapibypass.HiddenApiBypass;

import java.io.Closeable;
import java.io.IOException;

public final class NewProcess {
    private static volatile Closeable service;

    @Keep
    public static void main(String[] args) throws Exception {
        // Binder 送达前客户端也可能退出。stdin 断开后必须先恢复联网，再终止进程。
        Thread watchdog = new Thread(NewProcess::watchParent, "OrphanWatchdog");
        watchdog.setDaemon(true);
        watchdog.start();

        HiddenApiBypass.addHiddenApiExemptions(
                "Landroid/app/ActivityThread;", "Landroid/net/IConnectivityManager;",
                "Landroid/os/ServiceManager;");
        Looper.prepareMainLooper();
        Context system = ActivityThread.systemMain().getSystemContext();
        ComponentName component = ComponentName.unflattenFromString(args[0]);
        Context app = system.createPackageContext(component.getPackageName(),
                Context.CONTEXT_IGNORE_SECURITY | Context.CONTEXT_INCLUDE_CODE);
        Class<?> clazz = app.getClassLoader().loadClass(component.getClassName());
        IInterface remote = (IInterface) clazz.getConstructor(Context.class).newInstance(app);
        service = (Closeable) remote;
        IBinder binder = remote.asBinder();
        Bundle extras = new Bundle();
        extras.putBinder(NewProcessReceiver.EXTRA_NEW_PROCESS, binder);
        extras.putString(NewProcessReceiver.EXTRA_TOKEN, args[1]);
        system.sendBroadcast(new Intent(NewProcessReceiver.ACTION_SEND_NEW_PROCESS)
                .setPackage(component.getPackageName()).putExtras(extras));
        Looper.loop();
    }

    private static void watchParent() {
        try {
            while (System.in.read() != -1) {
                // 只等 EOF。
            }
        } catch (IOException error) {
            Log.w("NewProcess", "Parent connection lost", error);
        } finally {
            try {
                Closeable active = service;
                if (active != null) active.close();
            } catch (IOException error) {
                Log.e("NewProcess", "Failed to close notification service", error);
            } finally {
                Process.killProcess(Process.myPid());
            }
        }
    }
}
