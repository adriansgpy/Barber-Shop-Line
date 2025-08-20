package com.at.barbershop.Dialog;

import static android.content.Context.MODE_PRIVATE;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.at.barbershop.Activities.Client.MainActivityClient;
import com.at.barbershop.Models.ItemBarberVQ;
import com.at.barbershop.Models.SimpleUser;
import com.at.barbershop.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;

public class DialogSettingClientStatus extends DialogFragment implements DialogSettingClientTimer.onTimerSetted{

    TextView clientN;
    Button checkin, in_service, finishing, finished, kick, on_hold;
    ImageButton close;
    ItemBarberVQ c;

    public DialogSettingClientStatus(ItemBarberVQ c){

        this.c = c;

    }

    /*public interface onAccountCreationFinished{

        void onAccountCreated();
        void onAccountCreateFailed();

    }

    public void setOnAccountCreated(onAccountCreationFinished listener){
        this.listener = listener;
    }

    private onAccountCreationFinished listener;*/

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

        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_setting_client_status, null);





        checkin = view.findViewById(R.id.checkin_btn);
        on_hold = view.findViewById(R.id.on_hold);
        close = view.findViewById(R.id.close);
        clientN = view.findViewById(R.id.clientN);
        kick = view.findViewById(R.id.kick_btn);
        in_service = view.findViewById(R.id.in_service_btn);
        finishing = view.findViewById(R.id.finishing_btn);
        finished = view.findViewById(R.id.finished_btn);

        clientN.setText("Cliente n°" + c.getNumber());

        close.setOnClickListener(View->{
            dismiss();
        });
        checkin.setOnClickListener(v -> updateStatus("Check-in"));
        on_hold.setOnClickListener(v -> updateStatus("Em espera"));
        in_service.setOnClickListener(View ->{

            DialogSettingClientTimer d = new DialogSettingClientTimer(c);
            d.setOnTimerSettedListener(this);
            d.show(getChildFragmentManager(), "");

        });

        finishing.setOnClickListener(v -> updateStatus("Finalizando"));

        checkStatusAndEnableButtons();

        kick.setOnClickListener(View->{

            AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
            builder.setTitle("Atenção");
            builder.setMessage("Você realmente deseja expulsar o cliente n°" + c.getNumber() + " da fila? Essa ação é irreversível.");
            builder.setPositiveButton("Sim", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            FirebaseDatabase database = FirebaseDatabase.getInstance();

                            DatabaseReference barberRef = database.getReference("Users").child("Barber")
                                    .child(requireActivity().getSharedPreferences("INFO", MODE_PRIVATE).getString("pushId", ""))
                                    .child(requireActivity().getSharedPreferences("INFO", MODE_PRIVATE).getString("id", ""));

                            barberRef.child("queue").child(String.valueOf(c.getNumber())).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> task) {

                                    barberRef.child("queueCount").runTransaction(new Transaction.Handler() {
                                        @NonNull
                                        @Override
                                        public Transaction.Result doTransaction(@NonNull MutableData mutableData) {
                                            Long count = mutableData.getValue(Long.class);
                                            if (count == null) {
                                                return Transaction.success(mutableData);
                                            }
                                            mutableData.setValue(count - 1);
                                            return Transaction.success(mutableData);
                                        }

                                        @Override
                                        public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot currentData) {
                                            if (committed) {

                                                dismiss();
                                                Toast.makeText(requireContext(), "Cliente removido com sucesso!", Toast.LENGTH_SHORT).show();

                                            } else {
                                                Log.e("Transaction", "Erro ao atualizar a contagem: " + error.getMessage());
                                            }
                                        }
                                    });


                                }
                            });
                        }
                    });
            builder.setNegativeButton("Não", null);
            builder.setCancelable(false);
            builder.create().show();

        });

        finished.setOnClickListener(v -> {

            AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
            builder.setTitle("Atenção");
            builder.setMessage("Você realmente deseja finalizar o atendimento do cliente n°" + c.getNumber() + " da fila? Essa ação é irreversível.");
            builder.setPositiveButton("Sim", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    FirebaseDatabase database = FirebaseDatabase.getInstance();

                    DatabaseReference barberRef = database.getReference("Users").child("Barber")
                            .child(requireActivity().getSharedPreferences("INFO", MODE_PRIVATE).getString("pushId", ""))
                            .child(requireActivity().getSharedPreferences("INFO", MODE_PRIVATE).getString("id", ""));

                    barberRef.child("queue").child(String.valueOf(c.getNumber())).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {

                            barberRef.child("queueCount").runTransaction(new Transaction.Handler() {
                                @NonNull
                                @Override
                                public Transaction.Result doTransaction(@NonNull MutableData mutableData) {
                                    Long count = mutableData.getValue(Long.class);
                                    if (count == null) {
                                        return Transaction.success(mutableData);
                                    }
                                    mutableData.setValue(count - 1);
                                    return Transaction.success(mutableData);
                                }

                                @Override
                                public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot currentData) {
                                    if (committed) {
                                        dismiss();
                                        Toast.makeText(requireContext(), "Atendimento finalizado com sucesso!", Toast.LENGTH_SHORT).show();


                                    } else {
                                        Log.e("Transaction", "Erro ao atualizar a contagem: " + error.getMessage());
                                    }
                                }
                            });


                        }
                    });

                }
            });

            builder.setNegativeButton("Não", null);
            builder.setCancelable(false);
            builder.create().show();


        });

        return view;
    }

    private void updateStatus(String status) {
        String pushID = requireActivity().getSharedPreferences("INFO", MODE_PRIVATE).getString("pushId", "");
        String userID = requireActivity().getSharedPreferences("INFO", MODE_PRIVATE).getString("id", "");

        FirebaseDatabase.getInstance().getReference("Users")
                .child("Barber")
                .child(pushID)
                .child(userID)
                .child("queue")
                .child(c.getNumber())
                .child("status")
                .setValue(status)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(requireContext(), "Status atulizado com sucesso!", Toast.LENGTH_SHORT).show();
                            dismiss();
                        }
                    }
                });

    }




    private void checkStatusAndEnableButtons() {

        String pushID = requireActivity().getSharedPreferences("INFO", MODE_PRIVATE).getString("pushId", "");
        String userID = requireActivity().getSharedPreferences("INFO", MODE_PRIVATE).getString("id", "");

        Log.i("teste checkin", pushID);
        Log.i("teste checkin", userID);
        Log.i("teste checkin", c.getNumber());

        FirebaseDatabase.getInstance().getReference("Users")
                .child("Barber")
                .child(pushID)
                .child(userID)
                .child("queue")
                .child(c.getNumber())
                .child("status")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        String currentStatus = snapshot.getValue(String.class);
                        Toast.makeText(requireContext(), currentStatus, Toast.LENGTH_SHORT).show();


                        if(currentStatus.equals("Em espera")){

                            on_hold.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.orange)));


                            checkin.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.gray1))); // Cor cinza
                            in_service.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.gray1))); // Cor cinza
                            finished.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.gray1))); // Cor cinza
                            finishing.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.gray1)));

                        }


                        if ("Check-in".equals(currentStatus)) {

                            checkin.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.green)));
                            in_service.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.gray1))); // Cor cinza
                            on_hold.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.gray1))); // Cor cinza
                            finished.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.gray1))); // Cor cinza
                            finishing.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.gray1))); // Cor cinza

                        }


                        if ("Em atendimento".equals(currentStatus)) {

                            in_service.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.green)));


                            checkin.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.gray1))); // Cor cinza
                            on_hold.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.gray1))); // Cor cinza
                            finished.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.gray1))); // Cor cinza
                            finishing.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.gray1))); // Cor cinza

                        }

                        // Finished Button
                        if ("Finalizando".equals(currentStatus)) {

                            finishing.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.green)));
                            checkin.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.gray1))); // Cor cinza
                            on_hold.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.gray1))); // Cor cinza
                            finished.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.gray1))); // Cor cinza
                            in_service.setBackgroundTintList(ColorStateList.valueOf(getResources().getColor(R.color.gray1))); // Cor cinz
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Handle possible errors.
                    }
                });

    }

    @Override
    public void onTimerSet(ItemBarberVQ i, boolean cancelled) {
        Toast.makeText(requireContext(), "Contagem do cliente n°" + c.getNumber() + " iniciada.", Toast.LENGTH_SHORT).show();
        dismiss();
    }
}
