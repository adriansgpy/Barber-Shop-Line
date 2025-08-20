package com.at.barbershop.Dialog;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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
import androidx.fragment.app.DialogFragment;

import com.at.barbershop.Activities.Client.QueueClientActivity;
import com.at.barbershop.Models.ItemBarberVQ;
import com.at.barbershop.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Comparator;

public class DialogSearchingBarbershop extends DialogFragment {

    String nameS;
    int countI;
    String pushID;
    String id;


    public DialogSearchingBarbershop(String name, int count, String id, String pushID) {
        this.countI = count;
        this.nameS = name;
        this.id = id;
        this.pushID = pushID;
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

        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_searching_barbershop, null);

        TextView name = view.findViewById(R.id.barbershop_name);
        TextView count = view.findViewById(R.id.queue_count);
        TextView info = view.findViewById(R.id.queue_user_position);

        Button cancel, enter;

        name.setText(nameS);
        count.setText(countI + " pessoas na fila de espera");
        info.setText("Você será o cliente n°" + (countI + 1) + " na fila de espera.");

        cancel = view.findViewById(R.id.cancel);
        enter = view.findViewById(R.id.enter_queue);

        cancel.setOnClickListener(View -> {
            this.dismiss();
        });


        enter.setOnClickListener(View -> {

            DatabaseReference queueRef = FirebaseDatabase.getInstance().getReference("Users")
                    .child("Barber")
                    .child(pushID)
                    .child(id);

            queueRef.child("queueCount").runTransaction(new Transaction.Handler() {
                @NonNull
                @Override
                public Transaction.Result doTransaction(@NonNull MutableData mutableData) {
                    Long currentCount = mutableData.getValue(Long.class);
                    if (currentCount == null) {
                        mutableData.setValue(1);
                    } else {
                        mutableData.setValue(currentCount + 1);
                    }
                    return Transaction.success(mutableData);
                }

                @Override
                public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot currentData) {
                    if (error != null) {
                        Toast.makeText(requireActivity(), "Erro ao atualizar a fila: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.wtf("erro att fila", error.getMessage());
                        return;
                    }

                    if (committed) {

                        ItemBarberVQ client = new ItemBarberVQ();

                        queueRef.child("maxUser").runTransaction(new Transaction.Handler() {
                            @NonNull
                            @Override
                            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                                Long currentMax = currentData.getValue(Long.class);
                                if (currentMax == null) {

                                    currentMax = 1L;
                                    currentData.setValue(1);
                                } else {

                                    currentMax += 1;
                                    client.setNumber(String.valueOf(currentMax));

                                    currentData.setValue(currentMax);

                                }

                                return null;

                            }

                            @Override
                            public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot currentData) {

                                client.setId(requireActivity().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", ""));
                                client.setNumber(String.valueOf(currentData.getValue(Long.class)));
                                client.setStatus("Em espera");
                                client.setTimer("---");

                                queueRef.child("queue").child(client.getNumber()).setValue(client).addOnCompleteListener(task -> {

                                    if (task.isSuccessful()) {

                                        SharedPreferences s = requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE);
                                        SharedPreferences.Editor e = s.edit();
                                        e.putInt("qNumber", currentData.getValue(Long.class).intValue());
                                        e.putString("barberPUSHID", pushID);
                                        e.putString("barberID", id);
                                        e.putString("barberSNAME", nameS);
                                        e.apply();

                                        Toast.makeText(requireActivity(), "Local alocado!", Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(requireActivity(), QueueClientActivity.class));

                                        requireActivity().finish();

                                    } else {

                                        Toast.makeText(requireActivity(), "Erro ao adicionar cliente à fila.", Toast.LENGTH_SHORT).show();

                                    }
                                });

                            }
                        });



                    }
                }
            });


        });

        return view;

    }

}
