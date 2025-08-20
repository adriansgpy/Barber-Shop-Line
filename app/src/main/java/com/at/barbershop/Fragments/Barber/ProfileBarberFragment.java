package com.at.barbershop.Fragments.Barber;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.compose.ui.platform.PlatformTextInputMethodRequest;
import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.at.barbershop.Activities.Login;
import com.at.barbershop.Dialog.DialogDeleteAccount;
import com.at.barbershop.Dialog.DialogSettingClientTimer;
import com.at.barbershop.Models.ItemBarberVQ;
import com.at.barbershop.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ProfileBarberFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class ProfileBarberFragment extends Fragment {

    private ProgressBar loading;
    private TextView emailWarn;
    private LinearLayout infos;
    private EditText name, id, password, email, aboutMe;
    private Button save, exit, edit;

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;

    public ProfileBarberFragment() {

    }

    private onAccountLoggedOff listener;


    public interface onAccountLoggedOff{
        void onLoggedOff();
    }

    public void setOnAccountLoggedOff(onAccountLoggedOff listener){
        this.listener = listener;
    }

    public static ProfileBarberFragment newInstance(String param1, String param2) {
        ProfileBarberFragment fragment = new ProfileBarberFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);

        fragment.aboutMe.setText("");

        return fragment;




    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v =  inflater.inflate(R.layout.fragment_profile_barber, container, false);

        name = v.findViewById(R.id.barber_name_edt);
        aboutMe = v.findViewById(R.id.barber_about_edt);
        email = v.findViewById(R.id.barber_email_edt);
        id = v.findViewById(R.id.barber_id_edt);
        password = v.findViewById(R.id.barber_pass_edt);
        emailWarn = v.findViewById(R.id.email_warn);

        loading = v.findViewById(R.id.loading_barber_infos);

        save = v.findViewById(R.id.save_infos_barber_profile);
        infos = v.findViewById(R.id.ll_barber_profile_infos);

        exit = v.findViewById(R.id.logoff_acc);

        if (getActivity() instanceof onAccountLoggedOff) {
            setOnAccountLoggedOff((onAccountLoggedOff) getActivity());
        }

        edit = v.findViewById(R.id.edit_infos);
        edit.setOnClickListener(View->{

            save.setVisibility(View.VISIBLE);
            edit.setVisibility(View.GONE);
            password.setEnabled(true);
            email.setEnabled(true);
            aboutMe.setEnabled(true);
            name.setEnabled(true);

        });

        exit.setOnClickListener(View->{

            DialogDeleteAccount dialog = new DialogDeleteAccount();
            dialog.show(requireActivity().getSupportFragmentManager(), "");
        });

        loadInfos();


        name.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                /*if(save.getVisibility() == View.GONE){
                    save.setVisibility(View.VISIBLE);
                }*/

                Toast.makeText(requireContext(), "otc", Toast.LENGTH_SHORT).show();

            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        password.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                /*if(save.getVisibility() == View.GONE){
                    save.setVisibility(View.VISIBLE);
                }*/
                Toast.makeText(requireContext(), "otc2", Toast.LENGTH_SHORT).show();


            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        aboutMe.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                /*if(save.getVisibility() == View.GONE){
                    save.setVisibility(View.VISIBLE);
                }*/
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        email.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                /*if(save.getVisibility() == View.GONE){
                    save.setVisibility(View.VISIBLE);
                }*/

            }

            @Override
            public void afterTextChanged(Editable s) {

                if(s.toString().isEmpty()){
                    emailWarn.setCompoundDrawables(null, null, getContext().getDrawable(R.drawable.baseline_warning_24), null);
                }

                if(!s.toString().contains("@gmail.com") || !s.toString().contains("@Outlook.com")){
                    emailWarn.setText("Insira um email válido");
                    emailWarn.setCompoundDrawables(null, null, getContext().getDrawable(R.drawable.baseline_warning_24), null);
                }

            }
        });

        save.setOnClickListener(View->{

            if(name.getText().toString().isEmpty() || password.getText().toString().isEmpty()){

                Toast.makeText(requireContext(), "Preencha todas os campos obrigatórios", Toast.LENGTH_SHORT).show();

            }else{

                if(password.getText().toString().length() < 6){

                    Toast.makeText(requireContext(), "A senha deve conter 6 dígitos", Toast.LENGTH_SHORT).show();

                }else{

                    DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users")
                            .child("Barber")
                            .child(requireActivity().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", ""))
                            .child(requireActivity().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", ""));
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("barberName", name.getText().toString());
                    updates.put("barberDescription", aboutMe.getText().toString());
                    updates.put("password", password.getText().toString());

                    userRef.updateChildren(updates).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {

                            if (task.isSuccessful()) {

                                Toast.makeText(requireContext(), "Informações salvas", Toast.LENGTH_SHORT).show();

                                SharedPreferences.Editor editor = requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).edit();

                                editor.putString("password" ,password.getText().toString());
                                editor.putString("name", name.getText().toString());

                                editor.apply();

                                save.setVisibility(View.GONE);

                                name.setEnabled(false);
                                password.setEnabled(false);
                                email.setEnabled(false);
                                aboutMe.setEnabled(false);
                                edit.setVisibility(View.VISIBLE);

                                loadInfos();

                            } else {

                                Toast.makeText(requireContext(), "Falha ao atualizar as informações", Toast.LENGTH_SHORT).show();

                            }
                        }
                    });
                }
            }
        });

        return v;

    }

    private void loadInfos() {

        infos.setVisibility(View.GONE);
        loading.setVisibility(View.VISIBLE);

        Query q = FirebaseDatabase.getInstance().getReference("Users").child("Barber").child(requireActivity().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", ""))
                .child(requireActivity().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id","")).orderByKey();
        q.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                name.setText(snapshot.child("barberName").getValue().toString());
                id.setText(snapshot.getKey().toString());
                password.setText(snapshot.child("password").getValue().toString());

                if(snapshot.child("barberDescription").getValue().toString().isEmpty()){

                    aboutMe.setHint("Diga mais sobre você para os seus clientes");

                }else{

                    aboutMe.setText(snapshot.child("barberDescription").getValue().toString());

                }


                if(snapshot.child("barberEmail").getValue().toString().isEmpty()){

                    email.setHint("Email para recuperação de conta (opcional)");

                }else{

                    email.setText(snapshot.child("barberEmail").getValue().toString());

                }


                infos.setVisibility(View.VISIBLE);
                loading.setVisibility(View.GONE);

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
}