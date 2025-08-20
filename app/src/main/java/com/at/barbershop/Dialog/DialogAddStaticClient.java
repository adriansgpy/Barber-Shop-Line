package com.at.barbershop.Dialog;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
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
import com.google.firebase.database.Query;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;

public class DialogAddStaticClient extends DialogFragment {

    private EditText name;
    private Button add;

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

        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_static_client, null);

        name = view.findViewById(R.id.name);
        add = view.findViewById(R.id.add);

        add.setOnClickListener(View->{

            if(!name.getText().toString().isEmpty()){
                addStaticClient();
            }

        });

        return view;

    }

    private void addStaticClient() {

        Query q = FirebaseDatabase.getInstance().getReference("Users")
                .child("Barber")
                .child(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", ""))
                .child(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", ""))
                .child("queue").orderByKey();

        q.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                boolean exists = false;

                for(DataSnapshot ds : snapshot.getChildren()){

                    if(ds.child("name").exists()){

                        if(ds.child("name").getValue().toString().equals(name.getText().toString())){
                            exists = true;

                            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
                            builder.setTitle("Erro");
                            builder.setMessage("Já existe um cliente chamado " + name.getText().toString() + " na fila.");
                            builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {

                                    dismiss();

                                }
                            });
                            builder.setCancelable(false);
                            builder.create().show();

                            break;
                        }


                    }

                }

                if(!exists){
                    DatabaseReference queueRef =
                            FirebaseDatabase.getInstance().
                                    getReference("Users")
                                    .child("Barber")
                                    .child(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", ""))
                                    .child(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", ""));
                    queueRef.child("queueCount").runTransaction(new Transaction.Handler() {
                        @NonNull
                        @Override
                        public Transaction.Result doTransaction(@NonNull MutableData mutableData) {
                            Long currentCount = mutableData.getValue(Long.class);
                            // Se currentCount for null ou 0, define como 1
                            if (currentCount == null || currentCount == 0) {
                                mutableData.setValue(1);
                            } else {
                                mutableData.setValue(currentCount + 1);
                            }
                            return Transaction.success(mutableData);
                        }

                        @Override
                        public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot currentData) {
                            if (error != null) {
                                Toast.makeText(requireContext(), "Erro ao atualizar a fila: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                                Log.wtf("erro att fila", error.getMessage());
                            } else {
                                queueRef.child("maxCount").runTransaction(new Transaction.Handler() {
                                    @NonNull
                                    @Override
                                    public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                                        Long currentCount = currentData.getValue(Long.class);
                                        // Se currentCount for null, define como 0
                                        if (currentCount == null) {
                                            currentData.setValue(0);
                                        } else {
                                            currentData.setValue(currentCount + 1);
                                        }
                                        return Transaction.success(currentData);
                                    }

                                    @Override
                                    public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot currentData) {
                                        if (error != null) {
                                            Toast.makeText(requireContext(), "Erro ao atualizar maxCount: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                                            return;
                                        }

                                        ItemBarberVQ client = new ItemBarberVQ();
                                        client.setOnline(true);
                                        client.setName(name.getText().toString());
                                        client.setGotNotified(false);
                                        client.setHasChecked(false);
                                        client.setSawNotification(false);
                                        client.setId(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", ""));
                                        client.setNumber(String.valueOf(currentData.getValue(Long.class)));
                                        client.setStatus("Em espera");
                                        client.setTimer("---");

                                        queueRef.child("queue").child(client.getNumber()).setValue(client).addOnCompleteListener(task -> {
                                            if (task.isSuccessful()) {
                                                dismiss();
                                                Toast.makeText(requireContext(), "Cliente adicionado", Toast.LENGTH_SHORT).show();
                                            } else {
                                                Toast.makeText(requireContext(), "Erro ao adicionar cliente à fila.", Toast.LENGTH_SHORT).show();
                                            }
                                        });
                                    }
                                });
                            }
                        }
                    });

                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

    }

}
