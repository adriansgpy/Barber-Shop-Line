package com.at.barbershop.Dialog;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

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
import com.google.firebase.database.ValueEventListener;

public class DialogSearchingBarbershopClient extends DialogFragment {

    SimpleUser user;

    public DialogSearchingBarbershopClient(SimpleUser user){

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

        if (user.getType().equals("Client")) {
            DatabaseReference clientsRef = FirebaseDatabase.getInstance().getReference("Users").child("Clients");

            String pushId = clientsRef.push().getKey();

            clientsRef.child(pushId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    int childrenCount = (int) snapshot.getChildrenCount();

                    String userId = String.valueOf(childrenCount + 1);

                    clientsRef.child(pushId).child(userId).setValue(user).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (listener != null) {
                                listener.onAccountCreated();
                            }

                        }
                    }).addOnCanceledListener(new OnCanceledListener() {
                        @Override
                        public void onCanceled() {
                            if (listener != null) {
                                listener.onAccountCreateFailed();
                            }
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            if (listener != null) {
                                listener.onAccountCreateFailed();
                            }
                        }
                    });
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    if (listener != null) {
                        listener.onAccountCreateFailed();
                    }
                }
            });

        } else if (user.getType().equals("Barber")) {
            DatabaseReference barbersRef = FirebaseDatabase.getInstance().getReference("Users").child("Barbers");

            String pushId = barbersRef.push().getKey();

            barbersRef.child(pushId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    int childrenCount = (int) snapshot.getChildrenCount();

                    String userId = String.valueOf(childrenCount + 1);

                    barbersRef.child(pushId).child(userId).setValue(user).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (listener != null) {
                                listener.onAccountCreated();
                            }
                        }
                    }).addOnCanceledListener(new OnCanceledListener() {
                        @Override
                        public void onCanceled() {
                            if (listener != null) {
                                listener.onAccountCreateFailed();
                            }
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            if (listener != null) {
                                listener.onAccountCreateFailed();
                            }
                        }
                    });
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    if (listener != null) {
                        listener.onAccountCreateFailed();
                    }
                }
            });
        }





        return view;

    }
}
