package com.dummy.healthapp.ui;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

import com.dummy.healthapp.data.PatientRepository;
import com.dummy.healthapp.model.Patient;
import com.dummy.healthapp.util.CryptoUtils;

public class PatientRecordActivity extends Activity {

    private PatientRepository patientRepository;
    private TextView recordView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        recordView = new TextView(this);

        try {
            patientRepository = new PatientRepository(CryptoUtils.generateAes256Key());
        } catch (Exception e) {
            recordView.setText("Unable to initialise secure storage");
        }
    }

    private void loadPatient(String patientId, String currentUserId, String currentUserRole) {
        try {
            Patient patient = patientRepository.getPatientById(patientId, currentUserId, currentUserRole);
            if (patient != null) {
                recordView.setText(patient.getFullName());
            }
        } catch (SecurityException denied) {
            recordView.setText("Access denied");
        } catch (Exception e) {
            recordView.setText("Unable to load patient record");
        }
    }
}
