package com.at.barbershop.Dialog;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import com.at.barbershop.Activities.LoginOrCreate;
import com.at.barbershop.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.FirebaseDatabase;

public class DialogDeleteAccount extends DialogFragment {

    private Button btnDelete, btnCancel;
    private CountDownTimer countDownTimer;

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        // Cria o layout para o DialogFragment
        LayoutInflater inflater = getActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_fragment_delete_acc, null);

        btnDelete = view.findViewById(R.id.btnStart);
        btnCancel = view.findViewById(R.id.cancel);

        startCountdown();

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        btnDelete.setOnClickListener(View -> {

            FirebaseDatabase.getInstance().getReference("Users").child("Barber").
                    child(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", "")).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {

                                Toast.makeText(requireContext(), "Conta deletada com sucesso!", Toast.LENGTH_SHORT).show();
                                requireActivity().finish();
                                startActivity(new Intent(getActivity().getApplicationContext(), LoginOrCreate.class));

                                SharedPreferences.Editor e = requireActivity().getSharedPreferences("INFO", Context.MODE_PRIVATE).edit();
                                e.clear();
                                e.apply();

                            }
                        }
                    });

        });

        return new android.app.AlertDialog.Builder(getActivity())
                .setView(view)
                .setCancelable(true)
                .create();
    }

    private void startCountdown() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer = new CountDownTimer(20000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                btnDelete.setText("Excluir conta (" + String.valueOf(millisUntilFinished / 1000) + ")");
            }

            @Override
            public void onFinish() {
                btnDelete.setText("Excluir conta");
                btnDelete.setEnabled(true);
            }
        };

        countDownTimer.start();
    }
}

