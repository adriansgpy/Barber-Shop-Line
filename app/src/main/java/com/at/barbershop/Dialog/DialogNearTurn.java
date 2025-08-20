package com.at.barbershop.Dialog;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.at.barbershop.Models.SimpleUser;
import com.at.barbershop.R;
import com.ebanx.swipebtn.OnStateChangeListener;
import com.ebanx.swipebtn.SwipeButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;

public class DialogNearTurn extends DialogFragment {

    public interface onSwipButton{
        void onButtonSwipped();
    }

    public void setOnSwipButton(onSwipButton listener){
        this.listener = listener;
    }

    private onSwipButton listener;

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
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_near_turn, null);

        SwipeButton swp = view.findViewById(R.id.swipe_btn);
        swp.setOnStateChangeListener(new OnStateChangeListener() {
            @Override
            public void onStateChange(boolean active) {
                if(listener!=null){
                    listener.onButtonSwipped();
                }
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        dismiss();
                    }
                },1500);

            }
        });

        FirebaseDatabase.getInstance().getReference("Users").child("Barber")
                .child(requireContext().getSharedPreferences("INFO", MODE_PRIVATE).getString("barberPUSHID", ""))
                .child(requireContext().getSharedPreferences("INFO", MODE_PRIVATE).getString("barberID", "")).child("queue").child(requireContext().getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", ""))
                .child("gotNotified").setValue(true);

        return view;
    }
}
