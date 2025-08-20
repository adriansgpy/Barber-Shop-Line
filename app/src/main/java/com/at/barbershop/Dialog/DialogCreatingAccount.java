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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.at.barbershop.Activities.Client.MainActivityClient;
import com.at.barbershop.Models.SimpleUser;
import com.at.barbershop.R;
import com.google.android.gms.tasks.OnCanceledListener;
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

public class DialogCreatingAccount extends DialogFragment {

    SimpleUser user;

    public DialogCreatingAccount(SimpleUser user){

        this.user = user;

    }

    public interface onAccountCreationFinished{

        void onAccountCreated();
        void onAccountCreateFailed();

    }

    public void setOnAccountCreated(onAccountCreationFinished listener){
        this.listener = listener;
    }

    private onAccountCreationFinished listener;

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

        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_creating_account, null);

        calculateNextId();

        return view;

    }


    private void calculateNextId() {
        final DatabaseReference clientsRef = FirebaseDatabase.getInstance().getReference("Users").child("Client");
        final DatabaseReference barbersRef = FirebaseDatabase.getInstance().getReference("Users").child("Barber");


        clientsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot clientSnapshot) {
                ArrayList<Integer> ids = new ArrayList<>();

                if (clientSnapshot.exists()) {
                    for (DataSnapshot pid : clientSnapshot.getChildren()) {
                        for (DataSnapshot id : pid.getChildren()) {
                            ids.add(Integer.valueOf(id.getKey()));
                        }
                    }
                }


                barbersRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot barberSnapshot) {
                        if (barberSnapshot.exists()) {
                            for (DataSnapshot pid : barberSnapshot.getChildren()) {
                                for (DataSnapshot id : pid.getChildren()) {

                                    Log.d("teste pid", id.getKey().toString());

                                    ids.add(Integer.valueOf(id.getKey()));

                                }
                            }
                        }


                        int maxId = ids.isEmpty() ? 0 : Collections.max(ids);
                        int nextId = maxId + 1;


                        String pid = barbersRef.push().getKey();
                        onIdCalculated(nextId, pid);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Lidar com erro
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Lidar com erro
            }
        });
    }


    private void onIdCalculated(int nextId, String pid) {

        Toast.makeText(requireActivity(), "calculated", Toast.LENGTH_SHORT).show();

        FirebaseDatabase.getInstance().getReference("Users").child("Client").child(pid)
                .child(String.valueOf(nextId)).setValue(user).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {

                        SharedPreferences s = requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE);
                        SharedPreferences.Editor e = s.edit();

                        e.putString("name", user.getName());
                        e.putString("id", String.valueOf(nextId));
                        e.putString("pushId", pid);
                        e.putString("password", user.getPassword());
                        e.putString("type", "Client");
                        e.apply();

                        startActivity(new Intent(requireContext(), MainActivityClient.class));
                        requireActivity().finish();

                    }
                });

    }

}
