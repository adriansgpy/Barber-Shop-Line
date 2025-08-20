package com.at.barbershop.Dialog;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Adapter;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.at.barbershop.Adapters.AdapterModelLeaveQ;
import com.at.barbershop.Models.Model;
import com.at.barbershop.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class DialogRequestToLeave extends DialogFragment implements AdapterModelLeaveQ.OnQueueEmptyListener, AdapterModelLeaveQ.OnClientRemoved {

    private Context c;

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null) {
            WindowManager.LayoutParams params = getDialog().getWindow().getAttributes();
            params.width = WindowManager.LayoutParams.MATCH_PARENT;
            getDialog().getWindow().setAttributes(params);
        }
    }

    public DialogRequestToLeave(Context c){
        this.c= c;
    }

    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_request_to_leave, null);

        RecyclerView r;

        r = view.findViewById(R.id.rv);

        FirebaseDatabase.getInstance().getReference("Users").child("Barber").
                child(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", "")).
                child(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", "")).child("leave").addValueEventListener(new ValueEventListener() {
                    @Override public void onDataChange(@NonNull DataSnapshot snapshot) {

                        if(snapshot.exists()){

                            ArrayList<Model> arrayList = new ArrayList<>();

                            for(DataSnapshot m : snapshot.getChildren()){
                                arrayList.add(new Model(m.getKey().toString()));
                            }

                            AdapterModelLeaveQ adapterModelLeaveQ = new AdapterModelLeaveQ(c, arrayList);
                            adapterModelLeaveQ.setListener(DialogRequestToLeave.this);
                            adapterModelLeaveQ.setListenerClient(DialogRequestToLeave.this);
                            r.setLayoutManager(new LinearLayoutManager(requireContext()));
                            r.setAdapter(adapterModelLeaveQ);

                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });


        return view;
    }

    @Override
    public void onQueueEmpty() {
        dismiss();
    }

    @Override
    public void onClientRemoved() {

    }
}
