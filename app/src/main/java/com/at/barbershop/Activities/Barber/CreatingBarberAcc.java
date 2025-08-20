package com.at.barbershop.Activities.Barber;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.at.barbershop.Adapters.AdapterWorkDaysCreatingAccBarber;
import com.at.barbershop.Models.BarberShopModel;
import com.at.barbershop.Models.WorkWeekDay;
import com.at.barbershop.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Query;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;

public class CreatingBarberAcc extends AppCompatActivity implements AdapterWorkDaysCreatingAccBarber.OnDaysSetted {

    RecyclerView rv;
    ArrayList<WorkWeekDay> workDays;
    EditText barberName, barberDescription,barberEmail, barberPassword, barberShopName, barberShopAddress, barberShopDescription, passConfirmation, pix;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_creating_barber_acc);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        startComponents();



        Button create;
        create = findViewById(R.id.create);
        create.setOnClickListener(View->{

            if(barberName.getText().toString().isEmpty() ||
                    barberPassword.getText().toString().isEmpty() || barberShopName.getText().toString().isEmpty() ||
                    barberShopAddress.getText().toString().isEmpty() || passConfirmation.getText().toString().isEmpty()){


                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle("Atenção");
                builder.setMessage("Preencha todos os campos para continuar!");
                builder.setPositiveButton("Ok", null);
                builder.setCancelable(false);
                builder.create().show();

            }else{

                if(barberPassword.getText().toString().length() < 8 || passConfirmation.getText().toString().length() < 8){

                    Toast.makeText(this, "A senha deve conter no mínimo 8 dígitos", Toast.LENGTH_SHORT).show();

                }else{


                    if(passConfirmation.getText().toString().equals(barberPassword.getText().toString())) {

                        boolean atleastOneSelected = false;

                        for(WorkWeekDay w : workDays) {
                            if (w.isSelected()) {
                                atleastOneSelected = true;
                                break;
                            }
                        }

                        if(!atleastOneSelected){

                            AlertDialog.Builder builder = new AlertDialog.Builder(this);
                            builder.setTitle("Atenção");
                            builder.setMessage("Selecione pelo menos um da semana em que a sua barbearia irá abrir.");
                            builder.setPositiveButton("Ok", null);
                            builder.setCancelable(false);
                            builder.create().show();

                        }else{

                            boolean createAcc = true;

                            for(WorkWeekDay w : workDays) {

                                if (w.isSelected()) {

                                    if ((w.getClosing().isEmpty() || w.getOpening().isEmpty())) {

                                        AlertDialog.Builder builder = new AlertDialog.Builder(this);
                                        builder.setTitle("Atenção");
                                        builder.setMessage("Selecione todos os horários dos dias da semana que estão marcados corretamente!");
                                        builder.setPositiveButton("Ok", null);
                                        builder.setCancelable(false);
                                        builder.create().show();

                                        createAcc = false;

                                    } else {
                                        if(w.isBreakTime() && (w.getSt_bt().isEmpty() || w.getEnd_bt().isEmpty())){

                                            Log.d("teste workdays", String.valueOf(w.isBreakTime()));
                                            Log.d("teste workdays", String.valueOf(w.getEnd_bt().isEmpty() || w.getSt_bt().isEmpty()));

                                            AlertDialog.Builder builder = new AlertDialog.Builder(this);
                                            builder.setTitle("Atenção");
                                            builder.setMessage("Selecione todos os horários dos dias da semana que estão marcados corretamente!");
                                            builder.setPositiveButton("Ok", null);
                                            builder.setCancelable(false);
                                            builder.create().show();

                                            createAcc = false;

                                        }
                                    }
                                }
                            }

                            if(createAcc){
                                calculateNextId();
                            }

                        }

                    }else{

                        AlertDialog.Builder builder = new AlertDialog.Builder(this);
                        builder.setTitle("Atenção");
                        builder.setMessage("As senhas não coincidem! Tente novamente.");
                        builder.setPositiveButton("Ok", null);
                        builder.setCancelable(false);
                        builder.create().show();

                    }
                }
            }
        });
    }

    private void startComponents() {

        rv = findViewById(R.id.rv_days_work);
        passConfirmation  = findViewById(R.id.password_confirmation_creating_acc_barber);

        barberName = findViewById(R.id.name_creating_acc_barber);
        barberEmail = findViewById(R.id.email_creating_acc_barber);
        barberPassword = findViewById(R.id.password_creating_acc_barber);
        barberDescription = findViewById(R.id.barber_infos);

        barberShopAddress = findViewById(R.id.address_creating_acc_barber);
        barberShopDescription = findViewById(R.id.barbershop_infos);
        barberShopName = findViewById(R.id.name_barbershop_creating_acc_barber);

        rv = findViewById(R.id.rv_days_work);
        rv = findViewById(R.id.rv_days_work);

        workDays = new ArrayList<>();
        workDays.add(new WorkWeekDay("Segunda-feira", "", "", "",""));
        workDays.add(new WorkWeekDay("Terça-feira", "", "", "", ""));
        workDays.add(new WorkWeekDay("Quarta-feira", "", "", "", ""));
        workDays.add(new WorkWeekDay("Quinta-feira", "", "", "", ""));
        workDays.add(new WorkWeekDay("Sexta-feira", "", "", "", ""));
        workDays.add(new WorkWeekDay("Sábado", "", "", "", ""));
        workDays.add(new WorkWeekDay("Domingo", "", "", "", ""));

        AdapterWorkDaysCreatingAccBarber adapter = new AdapterWorkDaysCreatingAccBarber(this, workDays);
        adapter.enable(true);
        adapter.setListener(this);
        rv.setAdapter(adapter);

    }

    private void calculateNextId() {

        Log.d("teste criar conta", "calculando");

        final ArrayList<Integer> ids = new ArrayList<>();

        DatabaseReference clients = FirebaseDatabase.getInstance().getReference("Users").child("Client");
        DatabaseReference barbers = FirebaseDatabase.getInstance().getReference("Users").child("Barber");

        clients.orderByKey().addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot pid : snapshot.getChildren()) {
                        for (DataSnapshot id : pid.getChildren()) {
                            ids.add(Integer.valueOf(id.getKey()));
                        }
                    }
                }

                barbers.orderByKey().addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            for (DataSnapshot pid : snapshot.getChildren()) {
                                for (DataSnapshot id : pid.getChildren()) {
                                    ids.add(Integer.valueOf(id.getKey()));
                                }
                            }
                        }

                        int maxId = ids.isEmpty() ? 0 : Collections.max(ids);
                        onIdCalculated(maxId + 1);

                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }


    private void onIdCalculated(int nextId) {

        Log.d("teste criar conta", String.valueOf(nextId));

        BarberShopModel bsm = new BarberShopModel();

        bsm.setWorkDays(workDays);
        bsm.setAddress(barberShopAddress.getText().toString());
        bsm.setBarberDescription(barberShopDescription.getText().toString());
        bsm.setBarberName(barberName.getText().toString());
        bsm.setBarbershopName(barberShopName.getText().toString());
        bsm.setBarbershopDescription(barberShopDescription.getText().toString());
        bsm.setBarberEmail(barberEmail.getText().toString());
        bsm.setPassword(barberPassword.getText().toString());

        DatabaseReference barbersRef = FirebaseDatabase.getInstance().getReference("Users").child("Barber");
        String pushId = barbersRef.push().getKey();
        FirebaseDatabase.getInstance().getReference("Users").child("Barber").child(pushId).child(String.valueOf(nextId)).setValue(bsm)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {

                        SharedPreferences s = getSharedPreferences("INFO", Context.MODE_PRIVATE);
                        SharedPreferences.Editor e = s.edit();
                        e.putString("id", String.valueOf(nextId));
                        e.putString("pushId", pushId);
                        e.putString("password", bsm.getPassword());
                        e.putString("barbersNAME", bsm.getBarbershopName());
                        e.putString("type", "Barber");
                        e.apply();

                        startActivity(new Intent(getApplicationContext(), MainActivityBarber.class));
                        finish();

                    } else {

                        Log.d("Erro", "Falha ao criar conta do barbeiro: " + task.getException().getMessage());

                    }
                });


    }

    @Override
    public void setOnDaysSetted(ArrayList<WorkWeekDay> array) {
        workDays = array;
    }
}