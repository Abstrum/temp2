package com.example.blocker;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.admin.DevicePolicyManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        DevicePolicyManager dpm = getSystemService(DevicePolicyManager.class);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 200, 48, 48);
        root.setFitsSystemWindows(true);

        TextView status = new TextView(this);
        boolean owner = dpm.isDeviceOwnerApp(getPackageName());
        status.setText((owner ? "Blocking:\n" : "NOT Device Owner. Targets:\n")
                + String.join("\n", getResources().getStringArray(R.array.targets)));
        root.addView(status);

        Button release = new Button(this);
        release.setText("Stop blocking");
        release.setEnabled(owner);
        release.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setMessage("Release Device Owner?")
                .setPositiveButton("Release", (d, w) -> {
                    dpm.clearDeviceOwnerApp(getPackageName());
                    recreate();
                })
                .setNegativeButton("Cancel", null)
                .show());
        root.addView(release);

        setContentView(root);
        WatchService.removeTarget(this);
    }
}
