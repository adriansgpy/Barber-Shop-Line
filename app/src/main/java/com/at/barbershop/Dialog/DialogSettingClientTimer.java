package com.at.barbershop.Dialog;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.compose.material3.AlertDialogDefaults;
import androidx.fragment.app.DialogFragment;

import com.at.barbershop.Activities.Barber.MainActivityBarber;
import com.at.barbershop.Models.ItemBarberVQ;
import com.at.barbershop.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class DialogSettingClientTimer extends DialogFragment  {

    TextView timerTxt;
    Button plus, minus, close, start;
    ItemBarberVQ c;
    int timerValue = 15;

    public DialogSettingClientTimer(ItemBarberVQ c){
        this.c = c;
    }

    private onTimerSetted listener;

    public interface onTimerSetted{
        void onTimerSet(ItemBarberVQ i, boolean cancelled);
    }

    public void setOnTimerSettedListener(onTimerSetted listener){
        this.listener = listener;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null) {
            WindowManager.LayoutParams params = getDialog().getWindow().getAttributes();
            params.width = WindowManager.LayoutParams.MATCH_PARENT;
            getDialog().getWindow().setAttributes(params);
        }
    }

    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_setting_client_timer, null);
        plus = view.findViewById(R.id.plus_timer);
        timerTxt = view.findViewById(R.id.timer_txt);
        minus = view.findViewById(R.id.minus_timer);
        close = view.findViewById(R.id.cancel);
        start = view.findViewById(R.id.start);

        timerTxt.setText(timerValue + "min");

        plus.setOnClickListener(View->{

            if(timerValue == 120){
                Toast.makeText(requireContext(), "Tempo máximo atingido", Toast.LENGTH_SHORT).show();
            }else{
                timerValue+=5;
                timerTxt.setText(timerValue + "min");
            }

        });

        minus.setOnClickListener(View->{

            if(timerValue == 5){
                Toast.makeText(requireContext(), "Tempo mínimo atingido", Toast.LENGTH_SHORT).show();
            }else{
                timerValue-=5;
                timerTxt.setText(timerValue + "min");
            }

        });

        close.setOnClickListener(View->{

            dismiss();

            if(listener!=null){
                listener.onTimerSet(c,true);
            }

        });

        start.setOnClickListener(View -> {

            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.MINUTE, timerValue);
            String updatedTime = new SimpleDateFormat("HH:mm").format(calendar.getTime());
            String timerValueForCurrentClient = new SimpleDateFormat("dd/MM/yyyy").format(new Date()) + " " + updatedTime;
            String pushID = requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", "");
            String userID = requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", "");

            FirebaseDatabase.getInstance().getReference("Users")
                    .child("Barber")
                    .child(pushID)
                    .child(userID)
                    .child("queue")
                    .child(c.getNumber())
                    .child("timer")
                    .setValue(timerValueForCurrentClient)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Log.d("DialogSettingClientTimer", "Timer do cliente atual atualizado com sucesso.");
                        } else {
                            Log.e("DialogSettingClientTimer", "Erro ao atualizar o timer do cliente atual.");
                        }
                    });

            updateStatus("Em atendimento");

            FirebaseDatabase.getInstance().getReference("Users")
                    .child("Barber")
                    .child(pushID)
                    .child(userID)
                    .child("queue")
                    .orderByKey() // Ordena pela chave (número do cliente)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                            int currentPosition = Integer.parseInt(c.getNumber());

                            Log.d("teste timer", String.valueOf(currentPosition + 1));
                            Log.d("teste timer", String.valueOf(currentPosition));
                            Log.d("teste timer","---");
                            Log.d("teste timer", String.valueOf(currentPosition + 2));
                            Log.d("teste timer", String.valueOf(currentPosition));

                            if(dataSnapshot.child(String.valueOf(currentPosition+1)).exists()){
                                Toast.makeText(requireContext(), "cp+1: " + currentPosition+1, Toast.LENGTH_SHORT).show();
                                Toast.makeText(requireContext(), "cp: " + currentPosition, Toast.LENGTH_SHORT).show();

                                int firstPos = currentPosition + 1;

                                if(dataSnapshot.child(String.valueOf(firstPos)).child("status").getValue(String.class).equals("Em espera")){
                                    Toast.makeText(requireContext(), "p1 é igual", Toast.LENGTH_SHORT).show();

                                    Calendar cktCalendar = Calendar.getInstance();
                                    cktCalendar.add(Calendar.MINUTE, 10);
                                    String cktTime = new SimpleDateFormat("HH:mm").format(cktCalendar.getTime());
                                    String cktValue = new SimpleDateFormat("dd/MM/yyyy").format(new Date()) + " " + cktTime;
                                    updateNextClient(String.valueOf(currentPosition+1), cktValue, "Aguardando check-in");
                                }
                            }

                            if(dataSnapshot.child(String.valueOf(currentPosition+2)).exists()){
                                int secPos = currentPosition + 2;

                                if(dataSnapshot.child(String.valueOf(secPos)).child("status").getValue(String.class).equals("Em espera")){
                                    Toast.makeText(requireContext(), "p2 é igual", Toast.LENGTH_SHORT).show();

                                    Calendar cktCalendar = Calendar.getInstance();
                                    cktCalendar.add(Calendar.MINUTE, 10);
                                    String cktTime = new SimpleDateFormat("HH:mm").format(cktCalendar.getTime());
                                    String cktValue = new SimpleDateFormat("dd/MM/yyyy").format(new Date()) + " " + cktTime;
                                    updateNextClient(String.valueOf(currentPosition+2), cktValue, "Aguardando check-in");
                                }
                            }

                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {

                        }
                    });

        });

        return view;

    }


    private void updateNextClient(String clientId, String checkInTime, String status) {
        String pushID = requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", "");
        String userID = requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", "");

        FirebaseDatabase.getInstance().getReference("Users")
                .child("Barber")
                .child(pushID)
                .child(userID)
                .child("queue")
                .child(clientId)
                .child("ckt")
                .setValue(checkInTime)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            FirebaseDatabase.getInstance().getReference("Users")
                                    .child("Barber")
                                    .child(pushID)
                                    .child(userID)
                                    .child("queue")
                                    .child(clientId)
                                    .child("status")
                                    .setValue(status)
                                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task) {
                                            if (task.isSuccessful()) {
                                                if(listener!=null){
                                                    listener.onTimerSet(c, false);
                                                }

                                                dismissNow();


                                            } else {

                                            }
                                        }
                                    });
                        } else {

                        }
                    }
                });
    }


    private void updateStatus(String status) {
        String pushID = requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", "");
        String userID = requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", "");

        FirebaseDatabase.getInstance().getReference("Users")
                .child("Barber")
                .child(pushID)
                .child(userID)
                .child("queue")
                .child(c.getNumber())
                .child("status")
                .setValue(status)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {

                            dismissNow();

                        }
                    }
                });
    }
}
