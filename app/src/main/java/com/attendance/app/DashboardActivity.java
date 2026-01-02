package com.attendance.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        Button markAttendanceBtn = findViewById(R.id.markAttendanceBtn);
        Button manageDataBtn = findViewById(R.id.manageDataBtn);
        Button viewReportsBtn = findViewById(R.id.viewReportsBtn);
        Button logoutBtn = findViewById(R.id.logoutBtn);

        markAttendanceBtn.setOnClickListener(v -> startActivity(new Intent(this, MarkAttendanceActivity.class)));
        manageDataBtn.setOnClickListener(v -> startActivity(new Intent(this, ManageDataActivity.class)));
        viewReportsBtn.setOnClickListener(v -> startActivity(new Intent(this, ReportsActivity.class)));

        logoutBtn.setOnClickListener(v -> {
            FirebaseHelper.getInstance().logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
