package com.example.blocker;

import android.app.PendingIntent;
import android.app.admin.DeviceAdminService;
import android.app.admin.DevicePolicyManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;

// Android keeps this service running while the app is Device Owner
public class WatchService extends DeviceAdminService {
    private final BroadcastReceiver watcher = new BroadcastReceiver() {
        @Override
        public void onReceive(Context c, Intent i) {
            removeTarget(c);
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        IntentFilter f = new IntentFilter(Intent.ACTION_PACKAGE_ADDED);
        f.addDataScheme("package");
        registerReceiver(watcher, f);
        removeTarget(this); // in case it is already installed
    }

    @Override
    public void onDestroy() {
        unregisterReceiver(watcher);
        super.onDestroy();
    }

    static void removeTarget(Context c) {
        DevicePolicyManager dpm = c.getSystemService(DevicePolicyManager.class);
        if (!dpm.isDeviceOwnerApp(c.getPackageName())) return;

        for (String target : c.getResources().getStringArray(R.array.targets)) {
            try {
                c.getPackageManager().getPackageInfo(target, 0);
            } catch (PackageManager.NameNotFoundException e) {
                continue; // not installed
            }

            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 31) flags |= PendingIntent.FLAG_MUTABLE;
            PendingIntent result = PendingIntent.getBroadcast(c, target.hashCode(),
                    new Intent("com.example.blocker.DONE").setPackage(c.getPackageName()), flags);
            c.getPackageManager().getPackageInstaller()
                    .uninstall(target, result.getIntentSender());
        }
    }
}
