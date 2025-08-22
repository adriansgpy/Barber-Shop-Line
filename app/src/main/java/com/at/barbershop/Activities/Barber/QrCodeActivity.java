package com.at.barbershop.Activities.Barber;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.at.barbershop.R;

public class QrCodeActivity extends AppCompatActivity {

    private TextView barberId, barberName;
    private Button close;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_qr_code);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        barberName = findViewById(R.id.barbershopName);
        barberId = findViewById(R.id.barbershopId);
        close = findViewById(R.id.back);
        Toast.makeText(this, getSharedPreferences("INFO", MODE_PRIVATE).getString("id", ""), Toast.LENGTH_SHORT).show();
        barberId.setText("ID: " + getSharedPreferences("INFO", MODE_PRIVATE).getString("id", ""));
        barberName.setText(getSharedPreferences("INFO", MODE_PRIVATE).getString("barbersNAME", ""));
        close.setOnClickListener(View->{
            finish();
            startActivity(new Intent(getApplicationContext(), MainActivityBarber.class));
        });

    }
}