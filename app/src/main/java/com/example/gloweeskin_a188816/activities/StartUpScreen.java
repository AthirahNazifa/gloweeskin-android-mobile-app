package com.example.gloweeskin_a188816.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import com.example.gloweeskin_a188816.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class StartUpScreen extends AppCompatActivity {

    private static final int SPLASH_DISPLAY_LENGTH = 2500; // Duration to display the startup screen (in milliseconds)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start_up_screen);

        // Using a Handler to delay the next activity launch
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Check if user is signed in
                FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                Intent intent;
                if (currentUser != null) {
                    // User is signed in, navigate to MainActivity
                    intent = new Intent(StartUpScreen.this, MainActivity.class);
                } else {
                    // User is not signed in, navigate to LogMasuk activity
                    intent = new Intent(StartUpScreen.this, LogMasuk.class);
                }
                startActivity(intent);
                finish();
            }
        }, SPLASH_DISPLAY_LENGTH);
    }
}
