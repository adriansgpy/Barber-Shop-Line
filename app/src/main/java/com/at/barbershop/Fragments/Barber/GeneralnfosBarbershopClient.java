package com.at.barbershop.Fragments.Barber;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.at.barbershop.Activities.Client.MainActivityClient;
import com.at.barbershop.Activities.Client.QueueClientActivity;
import com.at.barbershop.Adapters.AdapterVP;
import com.at.barbershop.Models.BarberShopDialogModel;
import com.at.barbershop.Models.ItemBarberVQ;
import com.at.barbershop.R;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Query;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;

public class GeneralnfosBarbershopClient extends Fragment {


    Button enter;
    TextView address;
    TextView desc;
    TextView opened;
    TextView closed, name, count, info;
    BarberShopDialogModel s;

    public GeneralnfosBarbershopClient(BarberShopDialogModel s) {
        this.s = s;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.infos_barbershop_client, container, false);

        name = v.findViewById(R.id.barbershop_name);
        count = v.findViewById(R.id.queue_count);
        info = v.findViewById(R.id.queue_user_position);
        address = v.findViewById(R.id.address);
        desc = v.findViewById(R.id.description);
        opened = v.findViewById(R.id.opened);
        closed = v.findViewById(R.id.closed);

        watchStatus(s);

        address.setText(s.getAddress());
        desc.setText(s.getDesc());

        name.setText(s.getName());
        count.setText("Clientes: " + s.getCount());
        info.setText("Você será o cliente n°" + (s.getCount() + 1) + " na fila de espera.");



        enter = v.findViewById(R.id.enter_queue);
        enter.setOnClickListener(View -> {
            DatabaseReference queueRef = FirebaseDatabase.getInstance().getReference("Users").child("Barber").child(s.getPid()).child(s.getId());

            // Atualiza a contagem da fila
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
                        // Atualiza maxCount após a contagem da fila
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
                                client.setGotNotified(false);
                                client.setHasChecked(false);
                                client.setSawNotification(false);
                                client.setId(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", ""));
                                client.setNumber(String.valueOf(currentData.getValue(Long.class)));
                                client.setStatus("Em espera");
                                client.setTimer("---");

                                queueRef.child("queue").child(client.getNumber()).setValue(client).addOnCompleteListener(task -> {
                                    if (task.isSuccessful()) {
                                        SharedPreferences sp =requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE);
                                        SharedPreferences.Editor e = sp.edit();
                                        e.putString("qNumber", String.valueOf(currentData.getValue(Long.class).intValue()));
                                        e.putString("barberPUSHID", s.getPid());
                                        e.putString("barberID", s.getId());
                                        e.putString("barberSNAME", s.getName());
                                        e.apply();

                                        startActivity(new Intent(requireContext(), QueueClientActivity.class));
                                        requireActivity().finish();
                                    } else {
                                        Toast.makeText(requireContext(), "Erro ao adicionar cliente à fila.", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }
                        });
                    }
                }
            });
        });

        return v;

    }

    private void watchStatus(BarberShopDialogModel s) {

        Query q = FirebaseDatabase.getInstance().getReference("Users").child("Barber").child(s.getPid()).child(s.getId()).child("open");
        q.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {


                if(!snapshot.getValue(Boolean.class)){

                    enter.setVisibility(View.GONE);
                    info.setVisibility(View.GONE);
                    opened.setVisibility(View.GONE);
                    closed.setVisibility(View.VISIBLE);
                    count.setVisibility(View.GONE);

                }

                if(snapshot.getValue(Boolean.class)){


                    enter.setVisibility(View.VISIBLE);
                    info.setVisibility(View.VISIBLE);
                    opened.setVisibility(View.VISIBLE);
                    closed.setVisibility(View.GONE);
                    count.setVisibility(View.VISIBLE);

                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

}