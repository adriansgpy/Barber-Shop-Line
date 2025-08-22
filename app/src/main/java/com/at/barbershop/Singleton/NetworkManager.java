package com.at.barbershop.Singleton;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class NetworkManager extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("INFO", Context.MODE_PRIVATE);
        String pushId = sharedPreferences.getString("pushId", null);
        String userId = sharedPreferences.getString("id", null);

        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        DatabaseReference reference = FirebaseDatabase.getInstance().getReference("Users").child("Barber")
                .child(pushId)
                .child(userId);

        reference.addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(snapshot.exists()){
                    if (activeNetwork != null && activeNetwork.isConnected()) {
                        reference.child("online").setValue(true);
                        Log.d("Firebase", "Dispositivo conectado, definindo online como true.");
                    } else {
                        reference.child("online").setValue(false);
                        Log.d("Firebase", "Dispositivo desconectado, definindo online como false.");
                    }
                }
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {}

        });
    }
}

