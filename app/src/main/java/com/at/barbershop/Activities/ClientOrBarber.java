package com.at.barbershop.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.at.barbershop.Activities.Barber.CreatingBarberAcc;
import com.at.barbershop.Activities.Client.CreatingClientAcc;
import com.at.barbershop.R;

public class ClientOrBarber extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_client_or_barber);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        LinearLayout barber, client;
        Button back;
        //back = findViewById(R.id.back);
        barber = findViewById(R.id.barber);
        client = findViewById(R.id.client);


        /*back.setOnClickListener(View->{
            startActivity(new Intent(getApplicationContext(), LoginOrCreate.class));
            finish();
        });*/

        barber.setOnClickListener(View->{
            startActivity(new Intent(getApplicationContext(), LoginOrCreate.class));
            finish();
        });

        client.setOnClickListener(View->{
            startActivity(new Intent(getApplicationContext(), CreatingClientAcc.class));
            finish();
        });

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
        finishAffinity();
    }
}