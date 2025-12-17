package com.example.electricitybillcalculator;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class AboutActivity extends AppCompatActivity {

    private TextView textViewName, textViewStudentId, textViewCourseCode, textViewCourseName;
    private TextView textViewGitHub;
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
        textViewName.setText("Your Full Name");
        textViewStudentId.setText("Your Student ID");
        textViewCourseCode.setText("ICT602");
        textViewCourseName.setText("Mobile Technology");

        // GitHub link click listener
        textViewGitHub.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGitHubLink();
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

    private void initViews() {
        textViewName = findViewById(R.id.textViewName);
        textViewStudentId = findViewById(R.id.textViewStudentId);
        textViewCourseCode = findViewById(R.id.textViewCourseCode);
        textViewCourseName = findViewById(R.id.textViewCourseName);
        textViewGitHub = findViewById(R.id.textViewGitHub);
        buttonBackAbout = findViewById(R.id.buttonBackAbout);
    }

    private void openGitHubLink() {
        try {
            // Replace with your actual GitHub URL
            String githubUrl = "https://github.com/yourusername/electricity-bill-calculator";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(githubUrl));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Cannot open link", Toast.LENGTH_SHORT).show();
        }
    }
}