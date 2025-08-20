package com.at.barbershop.Activities.Client;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.at.barbershop.Activities.ClientOrBarber;
import com.at.barbershop.Dialog.DialogCreatingAccount;
import com.at.barbershop.Models.SimpleUser;
import com.at.barbershop.R;

import java.text.SimpleDateFormat;
import java.util.Date;

public class CreatingClientAcc extends AppCompatActivity implements DialogCreatingAccount.onAccountCreationFinished {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_creating_client_acc);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText name, pass, email, passConfirmation;
        Button create, back;
        ProgressBar loading;

        name  = findViewById(R.id.name_creating_acc_client);
        /*passConfirmation  = findViewById(R.id.password_confirmation_creating_acc_client);
        pass  = findViewById(R.id.password_creating_acc_client);*/
        //email = findViewById(R.id.email_creating_acc_client);
        create = findViewById(R.id.create_creating_acc_client);
        back = findViewById(R.id.back_creating_acc_client);

        back.setOnClickListener(View->{
            startActivity(new Intent(getApplicationContext(), ClientOrBarber.class));
            finish();
        });

        create.setOnClickListener(View->{

            if (!name.getText().toString().isEmpty() /*&& !pass.getText().toString().isEmpty() && !passConfirmation.getText().toString().isEmpty()*/){

                SimpleUser user = new SimpleUser();

                user.setName(name.getText().toString());
                //user.setPassword(pass.getText().toString());
                user.setDataCreation(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
                //user.setEmail(email.getText().toString());
                user.setType("Client");


                DialogCreatingAccount dialogCreatingAccount = new DialogCreatingAccount(user);
                dialogCreatingAccount.setCancelable(false);
                dialogCreatingAccount.setOnAccountCreated(this);
                dialogCreatingAccount.show(getSupportFragmentManager(), "");

            } else {

                Toast.makeText(this, "Preencha todos os campos obrigatórios", Toast.LENGTH_SHORT).show();

            }

        });

    }

    @Override
    public void onAccountCreated() {
        Toast.makeText(this, "Conta criada com sucesso!", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(getApplicationContext(), MainActivityClient.class));
    }

    @Override
    public void onAccountCreateFailed() {

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
        startActivity(new Intent(getApplicationContext(), ClientOrBarber.class));
    }

}