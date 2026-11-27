package com.example.vremea9;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        Button btnOpenWeather = findViewById(R.id.btnOpenWeather);
        btnOpenWeather.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, com.example.vremea9.WeatherActivity.class);
            startActivity(intent);

        });
    }
}