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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.at.barbershop.Activities.Client.MainActivityClient;
import com.at.barbershop.Activities.Client.QueueClientActivity;
import com.at.barbershop.Adapters.AdapterSimpleWorkdayClient;
import com.at.barbershop.Models.BarberShopDialogModel;
import com.at.barbershop.Models.ItemBarberVQ;
import com.at.barbershop.Models.SimpleWeekdayModel;
import com.at.barbershop.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Query;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class ScheduleBarbershopDialogClient extends Fragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    RecyclerView rv;

    BarberShopDialogModel s;
    public ScheduleBarbershopDialogClient(BarberShopDialogModel s) {
        this.s = s;
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.schedule_infos_barbershop_client, container, false);

        rv = v.findViewById(R.id.rv_wd_infos_client);

        loadSchedule();

        return v;

    }

    private void loadSchedule() {

        Query q = FirebaseDatabase.getInstance().getReference("Users").child("Barber").child(s.getPid()).child(s.getId()).child("workDays");
        q.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                ArrayList<SimpleWeekdayModel> arrayList = new ArrayList<>();

                for(DataSnapshot day : snapshot.getChildren()){

                    SimpleWeekdayModel model;

                    if(day.child("selected").getValue(Boolean.class)){

                        model = new SimpleWeekdayModel();

                        model.setWd(day.child("weekDay").getValue(String.class));
                        model.setClo(day.child("closing").getValue(String.class));
                        model.setOp(day.child("opening").getValue(String.class));
                        model.setBtst(day.child("st_bt").getValue(String.class));
                        model.setBtend(day.child("end_bt").getValue(String.class));


                        arrayList.add(model);

                    }

                }

                AdapterSimpleWorkdayClient adapter = new AdapterSimpleWorkdayClient( requireContext(), arrayList);
                rv.setLayoutManager(new LinearLayoutManager(requireContext()));
                rv.setAdapter(adapter);

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

}