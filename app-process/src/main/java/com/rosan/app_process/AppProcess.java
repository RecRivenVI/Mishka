package com.rosan.app_process;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;

import java.io.Closeable;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class AppProcess implements Closeable {
    private final Process process;
    private final IBinder binder;

    AppProcess(Process process, IBinder binder) {
        this.process = process;
        this.binder = binder;
    }

    public static AppProcess start(Context context, Class<?> service) throws IOException {
        return NewProcessReceiver.start(context, new ComponentName(context, service));
    }

    public IBinder getBinder() {
        return binder;
    }

    static Process launch(Context context, ComponentName component, String token) throws IOException {
        Process process = new ProcessBuilder("su").start();
        String name = context.getPackageName() + ":app_process:notification";
        String command = "exec /system/bin/app_process -Djava.class.path=" + quote(context.getPackageCodePath())
                + " /system/bin --nice-name=" + quote(name) + " " + NewProcess.class.getName()
                + " " + quote(component.flattenToString()) + " " + quote(token) + "\n";
        try {
            OutputStream input = process.getOutputStream();
            input.write(command.getBytes(StandardCharsets.UTF_8));
            input.flush();
            return process;
        } catch (IOException error) {
            process.destroy();
            throw error;
        }
    }

    private static String quote(String arg) {
        return "'" + arg.replace("'", "'\\''") + "'";
    }

    @Override
    public void close() throws IOException {
        // 保持 stdin 到会话结束。父进程意外退出时，辅助进程也能通过 EOF 完成恢复。
        process.getOutputStream().close();
    }
}
