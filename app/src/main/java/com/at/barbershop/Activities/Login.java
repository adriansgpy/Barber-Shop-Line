package com.at.barbershop.Activities;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.at.barbershop.Activities.Barber.MainActivityBarber;
import com.at.barbershop.Activities.Client.MainActivityClient;
import com.at.barbershop.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class Login extends AppCompatActivity {
    Button create;
    EditText id, pass;
    ProgressBar loading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        id = findViewById(R.id.id);
        create = findViewById(R.id.create_acc);
        pass = findViewById(R.id.pass);
        loading = findViewById(R.id.loading);
        Button enter = findViewById(R.id.enter);

        create.setOnClickListener(View->{
            startActivity(new Intent(getApplicationContext(), ClientOrBarber.class));
            finish();
        });

        enter.setOnClickListener(View->{

            if(id.getText().toString().isEmpty() || pass.getText().toString().isEmpty()){

                Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();

            }else{

                loading.setVisibility(View.VISIBLE);

                id.setEnabled(false);
                pass.setEnabled(false);

                Query q = FirebaseDatabase.getInstance().getReference("Users");
                q.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        boolean userExists = false;

                        if(snapshot.exists()){
                            for(DataSnapshot users : snapshot.getChildren()){
                                for(DataSnapshot pushID : users.getChildren()){
                                    for(DataSnapshot personalID : pushID.getChildren()){
                                        if(personalID.getKey().toString().equals(id.getText().toString())){

                                            userExists = true;

                                            if(personalID.child("password").getValue().toString().equals(pass.getText().toString())){

                                                if(personalID.child("logged").exists()){

                                                    AlertDialog.Builder builder = new AlertDialog.Builder(Login.this);
                                                    builder.setTitle("Atenção");
                                                    builder.setMessage("Já existe um dispositivo utilizando essa conta. Para logar na conta, entre em contato com o utilizador. Caso você esteja utilizando essa conta em outro dispositivo, realize logoff para encerrar a sessão no outro dispositivo e tente novamente.");
                                                    builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                                        @Override
                                                        public void onClick(DialogInterface dialog, int which) {

                                                            id.setText("");
                                                            pass.setText("");
                                                            id.setEnabled(true);
                                                            pass.setEnabled(true);
                                                            loading.setVisibility(View.GONE);
                                                            enter.setVisibility(View.VISIBLE);

                                                        }
                                                    });
                                                    builder.setCancelable(false);
                                                    builder.create().show();

                                                }else{
                                                    SharedPreferences s = getSharedPreferences("INFO", Context.MODE_PRIVATE);
                                                    SharedPreferences.Editor e = s.edit();

                                                    e.putString("id", id.getText().toString());
                                                    e.putString("pushId", pushID.getKey().toString());
                                                    e.putString("password", pass.getText().toString());

                                                    if(users.getKey().toString().equals("Barber")){

                                                        e.putString("type", "Barber");
                                                        e.putString("barbersNAME", personalID.child("barbershopName").getValue().toString());
                                                        e.apply();

                                                        FirebaseDatabase.getInstance().getReference("Users").child("Barber").child(pushID.getKey().toString()).child(personalID.getKey().toString()).child("logged").setValue(true)
                                                                .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                                    @Override
                                                                    public void onComplete(@NonNull Task<Void> task) {

                                                                        if (task.isComplete()){

                                                                            startActivity(new Intent(getApplicationContext(), MainActivityBarber.class));

                                                                        }

                                                                    }
                                                                });


                                                    }else if(users.getKey().toString().equals("Client")){

                                                        e.putString("type", "Client");
                                                        e.putString("name", personalID.child("name").getValue().toString());
                                                        e.apply();

                                                        startActivity(new Intent(getApplicationContext(), MainActivityClient.class));

                                                    }

                                                    finish();
                                                }



                                            }else{

                                                Toast.makeText(Login.this, "Credenciais inválidos", Toast.LENGTH_SHORT).show();

                                                id.setEnabled(true);
                                                pass.setEnabled(true);
                                                loading.setVisibility(android.view.View.VISIBLE);
                                                userExists = false;

                                            }



                                            break;

                                        }
                                    }
                                }
                            }

                            if(!userExists){
                                id.setEnabled(true);
                                pass.setEnabled(true);
                                loading.setVisibility(android.view.View.GONE);
                                Toast.makeText(Login.this, "Credenciais inválidos", Toast.LENGTH_SHORT).show();
                            }

                        }else{


                            Toast.makeText(Login.this, "Credenciais inválidos!", Toast.LENGTH_SHORT).show();

                            id.setEnabled(true);
                            pass.setEnabled(true);
                            loading.setVisibility(android.view.View.GONE);
                            userExists = false;
                        }

                        if(!userExists){

                            Toast.makeText(Login.this, "Credenciais inválidos", Toast.LENGTH_SHORT).show();
                            id.setEnabled(true);
                            pass.setEnabled(true);
                            loading.setVisibility(android.view.View.GONE);
                            userExists = false;

                        }

                    }

                    @Override public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(Login.this, "Erro", Toast.LENGTH_SHORT).show();
                        id.setEnabled(true);
                        pass.setEnabled(true);
                        loading.setVisibility(android.view.View.VISIBLE);

                    }

                });
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
        startActivity(new Intent(getApplicationContext(), LoginOrCreate.class));
    }
}