package com.dummy.healthapp.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import com.dummy.healthapp.util.SessionManager;

public class MainActivity extends Activity {

    private final SessionManager sessionManager = new SessionManager();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Button openRecordsButton = new Button(this);
        openRecordsButton.setOnClickListener(v -> openPatientRecords());
    }

    private void openPatientRecords() {
        if (!sessionManager.isSessionValid()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        sessionManager.recordActivity();
        startActivity(new Intent(this, PatientRecordActivity.class));
    }
}
