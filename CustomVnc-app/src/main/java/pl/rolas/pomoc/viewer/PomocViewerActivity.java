/*
 * Pomoc Rolas Viewer - Android viewer for the Rolas Electronics remote support system.
 *
 * Copyright (C) 2026 Rolas Electronics
 *
 * This program is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 3 of the License, or
 * (at your option) any later version.
 */
package pl.rolas.pomoc.viewer;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.iiordanov.PomocRolasVnc.BuildConfig;
import com.iiordanov.PomocRolasVnc.R;
import com.iiordanov.bVNC.ConnectionBean;
import com.iiordanov.bVNC.Constants;
import com.iiordanov.bVNC.RemoteCanvasActivity;
import com.iiordanov.bVNC.Utils;

/**
 * Enter a 6-digit ID, connect through the Rolas UltraVNC repeater (Mode II) with
 * SecureVNCPlugin encryption - the same way the UltraVNC viewers on Windows do.
 */
public class PomocViewerActivity extends Activity {

    private static final String PREFS = "pomoc_rolas_viewer";
    private static final String PREF_LAST_ID = "last_id";

    private EditText mId;
    private TextView mStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pomoc_viewer);
        mId = findViewById(R.id.pomoc_viewer_id);
        mStatus = findViewById(R.id.pomoc_viewer_status);
        Button connect = findViewById(R.id.pomoc_viewer_connect);
        Button advanced = findViewById(R.id.pomoc_viewer_advanced);

        mId.setText(getSharedPreferences(PREFS, MODE_PRIVATE).getString(PREF_LAST_ID, ""));
        mId.setSelection(mId.getText().length());
        // Enter = Połącz: on-screen keyboard (Go/Done) and hardware keyboard (Enter, numpad Enter)
        mId.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO || actionId == EditorInfo.IME_ACTION_DONE) {
                connect();
                return true;
            }
            return false;
        });
        mId.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER) {
                if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                    connect();
                }
                return true;   // consume both down and up, so it fires exactly once
            }
            return false;
        });
        connect.setOnClickListener(v -> connect());
        // full bVNC connection list, e.g. for direct connections in the local network
        advanced.setOnClickListener(v -> startActivity(new Intent(this, com.undatech.opaque.ConnectionGridActivity.class)));

        if (!isConfigured()) {
            mStatus.setText(R.string.pomoc_viewer_not_configured);
            connect.setEnabled(false);
        }
    }

    private boolean isConfigured() {
        return !BuildConfig.ROLAS_REPEATER_HOST.isEmpty()
                && BuildConfig.ROLAS_REPEATER_VIEWER_PORT > 0
                && !BuildConfig.ROLAS_ACCESS_PASSWORD.isEmpty();
    }

    private void connect() {
        if (!isConfigured()) {
            mStatus.setText(R.string.pomoc_viewer_not_configured);
            return;
        }
        String id = mId.getText().toString().trim();
        if (!id.matches("\\d{6}")) {
            mStatus.setText(R.string.pomoc_viewer_bad_id);
            return;
        }
        mStatus.setText("");
        SharedPreferences.Editor ed = getSharedPreferences(PREFS, MODE_PRIVATE).edit();
        ed.putString(PREF_LAST_ID, id).apply();

        ConnectionBean c = new ConnectionBean(this);
        c.setConnectionType(Constants.CONN_TYPE_PLAIN);
        c.setNickname("Pomoc Rolas " + id);
        c.setAddress(BuildConfig.ROLAS_REPEATER_HOST);
        c.setPort(BuildConfig.ROLAS_REPEATER_VIEWER_PORT);
        c.setUseRepeater(true);
        c.setRepeaterId("ID:" + id);
        // Same secret as the Windows client: VNC password and SecureVNC passphrase.
        c.setPassword(BuildConfig.ROLAS_ACCESS_PASSWORD);
        c.setKeepPassword(false);
        c.setSvncEnabled(true);
        c.setSvncPassphrase(BuildConfig.ROLAS_ACCESS_PASSWORD);
        c.setKeepSvncPassphrase(false);
        c.setClientAuthEnabled(false);

        Intent intent = new Intent(this, RemoteCanvasActivity.class);
        intent.putExtra(Utils.getConnectionString(this), c.Gen_getValues());
        startActivity(intent);
    }
}
