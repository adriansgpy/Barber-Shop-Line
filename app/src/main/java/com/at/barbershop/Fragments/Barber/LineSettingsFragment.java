package com.at.barbershop.Fragments.Barber;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;

import com.at.barbershop.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link LineSettingsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class LineSettingsFragment extends Fragment {

    private CheckBox _510, _1015;

    public LineSettingsFragment() {

    }

    public static LineSettingsFragment newInstance(String param1, String param2) {
        LineSettingsFragment fragment = new LineSettingsFragment();
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_line_settings, container, false);

        _510 = v.findViewById(R.id._510);
        _1015 = v.findViewById(R.id._1015);

        Query q = FirebaseDatabase.getInstance().getReference("Users").child("Barber").child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", ""))
                .child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", "")).orderByKey();
        q.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if(snapshot.child("checkinTime").getValue(String.class).equals("510")){

                    _510.setChecked(true);

                }else if(snapshot.child("checkinTime").getValue(String.class).equals("1015")){

                    _1015.setChecked(true);

                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        _510.setOnCheckedChangeListener((buttonView, isChecked) -> FirebaseDatabase.getInstance().getReference("Users").child("Barber").child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", ""))
                .child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", "")).child("checkinTime").setValue("510").addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if(task.isComplete()){
                            _1015.setChecked(false);

                        }
                    }
                }));

        _1015.setOnCheckedChangeListener((buttonView, isChecked) -> FirebaseDatabase.getInstance().getReference("Users").child("Barber").child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", ""))
                .child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", "")).child("checkinTime").setValue("1015").addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if(task.isComplete()){
                            _510.setChecked(false);
                        }
                    }
                }));


       return v;

    }
}