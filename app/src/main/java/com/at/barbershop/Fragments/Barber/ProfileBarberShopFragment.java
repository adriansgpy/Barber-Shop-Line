package com.at.barbershop.Fragments.Barber;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.at.barbershop.Adapters.AdapterWorkDaysCreatingAccBarber;
import com.at.barbershop.Models.WorkWeekDay;
import com.at.barbershop.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ProfileBarberShopFragment extends Fragment implements AdapterWorkDaysCreatingAccBarber.OnDaysSetted {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private EditText barbershopName, barberShopDescription, address;
    private RecyclerView rv;
    private ProgressBar loading;
    private Button save, edit;
    private ScrollView ll;
    AdapterWorkDaysCreatingAccBarber adapter;
    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private ArrayList<WorkWeekDay> workWeekDayArrayList;
    public ProfileBarberShopFragment() {
        // Required empty public constructor
    }


    public static ProfileBarberShopFragment newInstance(String param1, String param2) {
        ProfileBarberShopFragment fragment = new ProfileBarberShopFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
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
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_profile_barbershop, container, false);

        barbershopName = v.findViewById(R.id.barbershop_profile_name);
        barberShopDescription = v.findViewById(R.id.barbershop_profile_description);
        address = v.findViewById(R.id.barbershop_profile_address);
        save = v.findViewById(R.id.save_infos_barber_profile);
        edit=v.findViewById(R.id.edit_infos);
        rv = v.findViewById(R.id.workdays_rv_profile);
        ll = v.findViewById(R.id.ll);

        edit.setOnClickListener(View->{

            ll.scrollTo(0,0);

            adapter.enable(true);

            save.setVisibility(View.VISIBLE);
            edit.setVisibility(android.view.View.GONE);

            barberShopDescription.setEnabled(true);
            address.setEnabled(true);
            barbershopName.setEnabled(true);

        });

        save.setOnClickListener(View->{

            adapter.enable(false);
            save.setVisibility(View.GONE);
            edit.setVisibility(android.view.View.VISIBLE);

            barberShopDescription.setEnabled(false);
            address.setEnabled(false);
            barbershopName.setEnabled(false);



            boolean oneSelected = false;

            if(!barbershopName.getText().toString().isEmpty() || !address.getText().toString().isEmpty()){

                for(WorkWeekDay d : workWeekDayArrayList){

                    if(d.isSelected()){
                        oneSelected = true;
                        break;
                    }

                }

                if(oneSelected){

                    DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users")
                            .child("Barber")
                            .child(requireActivity().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", ""))
                            .child(requireActivity().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", ""));
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("barbershopName", barbershopName.getText().toString());
                    updates.put("barbershopDescription", barberShopDescription.getText().toString());
                    updates.put("address", address.getText().toString());
                    updates.put("workDays", workWeekDayArrayList);

                    userRef.updateChildren(updates).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {

                            if (task.isSuccessful()) {

                                Toast.makeText(requireContext(), "Informações salvas", Toast.LENGTH_SHORT).show();

                                SharedPreferences.Editor editor = requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).edit();

                                editor.putString("barbersNAME", barbershopName.getText().toString());

                                editor.apply();

                                loadProfile();

                            } else {

                                Toast.makeText(requireContext(), "Falha ao atualizar as informações", Toast.LENGTH_SHORT).show();

                            }
                        }
                    });


                }else{

                    AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
                    builder.setTitle("Atenção");
                    builder.setMessage("Selecione pelo menos um dia da semana em que o seu estabelecimento irá funcionar.");
                    builder.setPositiveButton("OK", null);
                    builder.setCancelable(false);
                    builder.create().show();

                }

            }else{

                Toast.makeText(requireContext(), "Preencha todos os campos obrigatórios", Toast.LENGTH_SHORT).show();

            }


        });


        loadProfile();



        return v;

    }

    private void loadProfile() {

        Query q = FirebaseDatabase.getInstance().getReference("Users").child("Barber").child(requireActivity().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", ""))
                .child(requireActivity().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id","")).orderByKey();

        q.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {


                barbershopName.setText(snapshot.child("barbershopName").getValue(String.class));
                address.setText(snapshot.child("address").getValue(String.class));

                if(snapshot.child("barbershopDescription").getValue(String.class).isEmpty()){

                    barberShopDescription.setHint("Diga mais sobre a sua barbearia para os seus clientes");

                }else{

                    barberShopDescription.setText(snapshot.child("barbershopDescription").getValue(String.class));

                }

                barbershopName.setText(snapshot.child("barbershopName").getValue(String.class));

                ArrayList<WorkWeekDay> workWeekDays = new ArrayList<>();

                workWeekDays.add(new WorkWeekDay("Segunda-feira", "", "", "",""));
                workWeekDays.add(new WorkWeekDay("Terça-feira", "", "", "", ""));
                workWeekDays.add(new WorkWeekDay("Quarta-feira", "", "", "", ""));
                workWeekDays.add(new WorkWeekDay("Quinta-feira", "", "", "", ""));
                workWeekDays.add(new WorkWeekDay("Sexta-feira", "", "", "", ""));
                workWeekDays.add(new WorkWeekDay("Sábado", "", "", "", ""));
                workWeekDays.add(new WorkWeekDay("Domingo", "", "", "", ""));


                for(WorkWeekDay d : workWeekDays){

                    for (DataSnapshot wd : snapshot.child("workDays").getChildren()){

                        if(d.getWeekDay().equals(wd.child("weekDay").getValue(String.class)) && wd.child("selected").getValue(Boolean.class)){

                            d.setSelected(true);
                            d.setOpening(wd.child("opening").getValue(String.class));
                            d.setClosing(wd.child("closing").getValue(String.class));

                            if(wd.child("breakTime").getValue(Boolean.class)){

                                d.setBreakTime(true);

                                d.setSt_bt(wd.child("st_bt").getValue(String.class));
                                d.setEnd_bt(wd.child("end_bt").getValue(String.class));

                            }


                        }

                    }

                }

                adapter = new AdapterWorkDaysCreatingAccBarber(requireContext(), workWeekDays);
                adapter.setListener(ProfileBarberShopFragment.this);
                rv.setLayoutManager(new LinearLayoutManager(requireContext()));
                rv.setAdapter(adapter);
                rv.setHasFixedSize(true);
                rv.hasFixedSize();
                rv.setVisibility(View.VISIBLE);

                workWeekDayArrayList = workWeekDays;

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    @Override
    public void setOnDaysSetted(ArrayList<WorkWeekDay> array) {
        workWeekDayArrayList = array;
    }
}