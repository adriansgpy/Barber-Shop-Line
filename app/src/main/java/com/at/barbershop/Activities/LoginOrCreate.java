package com.at.barbershop.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.at.barbershop.Activities.Barber.CreatingBarberAcc;
import com.at.barbershop.R;

public class LoginOrCreate extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login_or_create);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });


        Button create, login, back;
        create = findViewById(R.id.createAcc);
        login = findViewById(R.id.loginAcc);
        back = findViewById(R.id.back);

        create.setOnClickListener(View->{
            startActivity(new Intent(getApplicationContext(), CreatingBarberAcc.class));
            finish();
        });

        login.setOnClickListener(View->{
            startActivity(new Intent(getApplicationContext(), Login.class));
            finish();
        });

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
        startActivity(new Intent(getApplicationContext(), ClientOrBarber.class));
    }
}