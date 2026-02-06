
package com.example.safecampus;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText username;
    Button loginBtn, exitBtn, aboutBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        username = findViewById(R.id.editTextText);
        loginBtn = findViewById(R.id.login_btn);
        exitBtn = findViewById(R.id.exit_btn);
        aboutBtn = findViewById(R.id.about_btn);

        loginBtn.setOnClickListener(v -> {
            String user = username.getText().toString().trim();

            if (user.isEmpty()) {
                Toast.makeText(MainActivity.this, "Please enter username", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this, "Welcome " + user, Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, MapActivity.class);
                intent.putExtra("user", user);
                startActivity(intent);
            }
        });

        aboutBtn.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(i);
        });

        exitBtn.setOnClickListener(v -> {
            finish();
            System.exit(0);
        });
    }
}
