package com.example.smarthome;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvHint;

    // Лаунчер для запуска BrightnessActivity и получения результата
    private ActivityResultLauncher<Intent> brightnessLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Получаем имя пользователя из Intent (пришло из LoginActivity)
        String userName = getIntent().getStringExtra("USER_NAME");

        TextView tvScreenTitle  = findViewById(R.id.tvScreenTitle);
        TextView tvDeviceStatus = findViewById(R.id.tvDeviceStatus);
        tvHint = findViewById(R.id.tvHint);

        if (userName != null && !userName.isEmpty()) {
            tvScreenTitle.setText("Привет, " + userName + "!");
            tvDeviceStatus.setText("Подключено · Гостиная · " + userName);
        }
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        int savedBrightness  = dbHelper.getBrightness();
        int savedTemperature = dbHelper.getTemperature();
        tvHint.setText("Яркость: " + savedBrightness + "%   ·   Температура: " + savedTemperature + "°C");

        // --- Регистрируем лаунчер ДО использования (обязательно в onCreate) ---
        brightnessLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        int brightness  = data.getIntExtra("BRIGHTNESS", 70);
                        int temperature = data.getIntExtra("TEMPERATURE", 22);

                        tvHint.setText("Яркость: " + brightness + "%   ·   Температура: "
                                + temperature + "°C");
                    }
                });

        // --- Кнопка 1: Настроить яркость ---
        Button btnBrightness = findViewById(R.id.btnBrightness);
        btnBrightness.setOnClickListener(v -> {
            Toast.makeText(this, "Открываем настройки яркости", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, BrightnessActivity.class);
            brightnessLauncher.launch(intent);   // запуск через лаунчер
        });

        // --- Кнопка 2: Расписание ---
        Button btnSchedule = findViewById(R.id.btnSchedule);
        btnSchedule.setOnClickListener(v ->
                Toast.makeText(this, "Расписание (в разработке)", Toast.LENGTH_SHORT).show());

        // --- Кнопка 3: Сбросить настройки ---
        Button btnReset = findViewById(R.id.btnReset);
        btnReset.setOnClickListener(v ->
                Toast.makeText(this, "Настройки сброшены", Toast.LENGTH_SHORT).show());
    }
}