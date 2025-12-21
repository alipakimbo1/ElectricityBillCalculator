package com.example.electricitybillcalculator;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class AboutActivity extends AppCompatActivity {

    private TextView textViewName, textViewStudentId, textViewCourseCode, textViewCourseName;
    private TextView textViewGitHub;
    private ImageView imageViewStudent;
    private Button buttonBackAbout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Set custom title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("About");
        }

        // Initialize views
        initViews();

        // Set your personal information
        setPersonalInformation();

        // Set up click listeners
        setupClickListeners();
    }

    private void initViews() {
        textViewName = findViewById(R.id.textViewName);
        textViewStudentId = findViewById(R.id.textViewStudentId);
        textViewCourseCode = findViewById(R.id.textViewCourseCode);
        textViewCourseName = findViewById(R.id.textViewCourseName);
        textViewGitHub = findViewById(R.id.textViewGitHub);
        imageViewStudent = findViewById(R.id.imageViewStudent);
        buttonBackAbout = findViewById(R.id.buttonBackAbout);
    }

    private void setPersonalInformation() {
        // UPDATE THESE VALUES WITH YOUR ACTUAL INFORMATION
        textViewName.setText("MUHAMMAD ALIF HAKIM BIN AWANG AHMAD");
        textViewStudentId.setText("2023680702");
        textViewCourseCode.setText("ICT602");
        textViewCourseName.setText("Mobile Technology");
    }

    private void setupClickListeners() {
        // GitHub link click listener
        textViewGitHub.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGitHubLink();
            }
        });

        // Student photo click listener (optional)
        imageViewStudent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(AboutActivity.this, "Student Photo", Toast.LENGTH_SHORT).show();
            }
        });

        // Back button
        buttonBackAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void openGitHubLink() {
        String githubUrl = "https://github.com/alipakimbo1/ElectricityBillCalculator";

        // Try to open URL
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(githubUrl));

        // Verify that there's an app to handle this intent
        PackageManager packageManager = getPackageManager();
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent);
        } else {
            // No browser found - show dialog with link
            showNoBrowserDialog();
        }
    }

    private void showNoBrowserDialog() {
        new AlertDialog.Builder(this)
                .setTitle("No Browser App Found")
                .setMessage("Please install a web browser (like Chrome) or manually visit:\n\n" +
                        "https://github.com/alipakimbo1/ElectricityBillCalculator\n\n" +
                        "Click 'Copy Link' to copy to clipboard.")
                .setPositiveButton("Copy Link", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        copyToClipboard("https://github.com/alipakimbo1/ElectricityBillCalculator");
                    }
                })
                .setNegativeButton("OK", null)
                .show();
    }

    private void copyToClipboard(String text) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("GitHub URL", text);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Link copied to clipboard", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}