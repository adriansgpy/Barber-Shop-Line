package com.at.barbershop.Fragments.Barber;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.at.barbershop.Activities.Barber.MainActivityBarber;
import com.at.barbershop.Adapters.BarberViewQueueAdapter;
import com.at.barbershop.Dialog.DialogAddStaticClient;
import com.at.barbershop.Dialog.DialogRequestToLeave;
import com.at.barbershop.Dialog.DialogTools;
import com.at.barbershop.Models.ItemBarberVQ;
import com.at.barbershop.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;

public class MainPageBarberFragment extends Fragment implements MainActivityBarber.onResumeDetected, BarberViewQueueAdapter.onTimerSettedAdapter, BarberViewQueueAdapter.onWarnClosed {

    private RecyclerView qisr;
    private TextView qc;
    private TextView barberName;
    private FloatingActionButton qrcode, share, report, support;
    private ImageButton addPpl;
    private TextView barberID, tisr;
    private boolean isDialogShown = false;
    private ToggleButton onOff;
    private Button tools;
    private boolean fragmentnRunning = true;
    private MediaPlayer mediaPlayer;
    private boolean ft = true;
    private ImageView sci, at;

    public MainPageBarberFragment() {
    }

    private boolean firstVerifOpen = false;

    ArrayList<ItemBarberVQ> gen = new ArrayList<>();

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof MainActivityBarber) {
            ((MainActivityBarber) context).setOnResumeListener(this);
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        lookUpQueue();
        lookLeaveQ();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_main_page_barber, container, false);
        qisr = v.findViewById(R.id.qis);
        qc = v.findViewById(R.id.queue_count);
        tools = v.findViewById(R.id.tools);
        onOff = v.findViewById(R.id.opened);
        at = v.findViewById(R.id.at);
        addPpl = v.findViewById(R.id.addStaticClient);
        qisr.setLayoutManager(new LinearLayoutManager(requireActivity()));
        barberID = v.findViewById(R.id.barber_shop_id);
        sci = v.findViewById(R.id.scissors);
        barberName = v.findViewById(R.id.barber_shop_name);
        barberName.setText(getActivity().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("barbersNAME", ""));
        barberID.setText("ID: " + getActivity().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", ""));
        lookUpQueue();
        lookLeaveQ();

        addPpl.setOnClickListener(View->{

            DialogAddStaticClient t = new DialogAddStaticClient();
            t.show(getChildFragmentManager(), "");

        });

        tools.setOnClickListener(View->{

            DialogTools t = new DialogTools();
            t.show(getChildFragmentManager(), "");

        });


        FirebaseDatabase.getInstance().getReference("Users").child("Barber").
                child(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", "")).
                child(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", "")).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.child("open").getValue(Boolean.class)) {
                            onOff.setChecked(true);
                            firstVerifOpen = true;
                        } else {
                            onOff.setChecked(false);
                            firstVerifOpen = true;
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });

        onOff.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (firstVerifOpen) {
                    if (!isChecked) {
                        Query q = FirebaseDatabase.getInstance().getReference("Users").child("Barber").
                                child(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", "")).
                                child(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", "")).orderByKey();
                        q.addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                if (snapshot.child("queue").exists()) {

                                    AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
                                    builder.setTitle("Atenção");
                                    builder.setMessage("Ainda existem clientes na fila. Você irá atendê-los? Se sim, a fila será fechada para que outros clientes não entrem, mas os atuais serão mantidos na fila. Se não, todos os clientes serão retirados da fila e esta ficará indisponível para acesso.");
                                    builder.setPositiveButton("Sim", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            FirebaseDatabase.getInstance().getReference("Users").child("Barber").
                                                    child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", "")).
                                                    child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", "")).child("open").setValue(false).addOnCompleteListener(new OnCompleteListener<Void>() {
                                                        @Override
                                                        public void onComplete(@NonNull Task<Void> task) {
                                                            onOff.setText("Fechado");
                                                        }
                                                    });
                                        }
                                    });

                                    builder.setNegativeButton("Não", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            FirebaseDatabase.getInstance().getReference("Users").child("Barber").
                                                    child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", "")).
                                                    child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", "")).child("open").setValue(false).addOnCompleteListener(new OnCompleteListener<Void>() {
                                                        @Override
                                                        public void onComplete(@NonNull Task<Void> task) {
                                                            FirebaseDatabase.getInstance().getReference("Users").child("Barber").
                                                                    child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", "")).
                                                                    child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", "")).child("queue").removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                                                                        @Override
                                                                        public void onComplete(@NonNull Task<Void> task) {
                                                                            FirebaseDatabase.getInstance().getReference("Users").child("Barber").
                                                                                    child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", "")).
                                                                                    child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", "")).child("queueCount").setValue(0).addOnCompleteListener(new OnCompleteListener<Void>() {
                                                                                        @Override
                                                                                        public void onComplete(@NonNull Task<Void> task) {

                                                                                            FirebaseDatabase.getInstance().getReference("Users").child("Barber").
                                                                                                    child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", "")).
                                                                                                    child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", "")).child("maxCount").setValue(0).addOnCompleteListener(new OnCompleteListener<Void>() {
                                                                                                        @Override
                                                                                                        public void onComplete(@NonNull Task<Void> task) {
                                                                                                            onOff.setTextOff("Fechado");
                                                                                                            onOff.setChecked(false);
                                                                                                            lookUpQueue();
                                                                                                        }
                                                                                                    });
                                                                                        }
                                                                                    });
                                                                        }
                                                                    });
                                                        }
                                                    });
                                        }
                                    });

                                    builder.create().show();

                                } else {
                                    FirebaseDatabase.getInstance().getReference("Users").child("Barber").
                                            child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", "")).
                                            child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", "")).child("queueCount").setValue(0).addOnCompleteListener(new OnCompleteListener<Void>() {
                                                @Override
                                                public void onComplete(@NonNull Task<Void> task) {
                                                    FirebaseDatabase.getInstance().getReference("Users").child("Barber").
                                                            child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", "")).
                                                            child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", "")).child("maxCount").setValue(0).addOnCompleteListener(new OnCompleteListener<Void>() {
                                                                @Override
                                                                public void onComplete(@NonNull Task<Void> task) {

                                                                    FirebaseDatabase.getInstance().getReference("Users").child("Barber").
                                                                            child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", "")).
                                                                            child(getContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", "")).child("open").setValue(false).addOnCompleteListener(new OnCompleteListener<Void>() {
                                                                                @Override
                                                                                public void onComplete(@NonNull Task<Void> task) {


                                                                                }
                                                                            });
                                                                }
                                                            });
                                                }
                                            });
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                            }

                        });

                    } else {

                        FirebaseDatabase.getInstance().getReference("Users").child("Barber").
                                child(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", "")).
                                child(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", "")).child("open").setValue(true).addOnCompleteListener(new OnCompleteListener<Void>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Void> task) {

                                        onOff.setText("Aberto");

                                    }
                                });

                    }
                }


            }
        });

        tisr = v.findViewById(R.id.tis);

        return v;

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onResume() {
        super.onResume();
        ft = true;
        lookUpQueue();
        lookLeaveQ();

    }

    private void lookLeaveQ() {
        FirebaseDatabase.getInstance().getReference("Users").child("Barber")
                .child(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", ""))
                .child(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", ""))
                .child("leave").addValueEventListener(new ValueEventListener() {

                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists() && !isDialogShown) {
                            isDialogShown = true;

                            DialogRequestToLeave d = new DialogRequestToLeave(requireContext());
                            d.setCancelable(false);
                            d.show(requireActivity().getSupportFragmentManager(), "leave");
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });
    }


    private void lookUpQueue() {
        Query q = FirebaseDatabase.getInstance().getReference("Users").child("Barber")
                .child(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("pushId", ""))
                .child(requireContext().getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("id", ""))
                .orderByKey();

        q.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (isAdded()) {
                    if (mediaPlayer != null) {
                        mediaPlayer.release();
                    }

                    if (ft) {
                        ft = false;
                    } else {
                        mediaPlayer = MediaPlayer.create(requireContext(), R.raw.bell);
                        mediaPlayer.start();
                    }

                    String qAmount = String.valueOf(snapshot.child("queue").getChildrenCount());

                    qc.setText(qAmount);

                    if (fragmentnRunning && snapshot.exists()) {
                        for (DataSnapshot cs : snapshot.child("queue").getChildren()) {



                            String status = cs.child("status").getValue(String.class);
                            ItemBarberVQ item = new ItemBarberVQ(
                                    cs.child("number").getValue().toString(),
                                    status,
                                    cs.child("timer").getValue().toString(),
                                    cs.child("online").getValue(Boolean.class),
                                    cs.child("hasChecked").getValue(Boolean.class),
                                    cs.child("sawNotification").getValue(Boolean.class),
                                    cs.child("gotNotified").getValue(Boolean.class),
                                    cs.child("ckt").getValue().toString()
                            );

                            if(cs.child("name").exists()){
                                item.setName(cs.child("name").getValue(String.class));
                            }

                            gen.add(item);

                        }



                        if (gen.isEmpty()) {

                            tisr.setText("Fila vazia");
                            qisr.setVisibility(View.GONE);
                            sci.setVisibility(View.VISIBLE);
                            at.setVisibility(View.VISIBLE);

                        } else {

                            sci.setVisibility(View.GONE);
                            at.setVisibility(View.GONE);
                            qisr.setVisibility(View.VISIBLE);
                            updateRecyclerView(gen, qisr, tisr, Integer.parseInt(gen.get(0).getNumber()));
                        }

                        gen = new ArrayList<>();

                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }

        });
    }

    private void updateRecyclerView(ArrayList<ItemBarberVQ> items, RecyclerView recyclerView, TextView info, int n) {
        if (!items.isEmpty()) {

            BarberViewQueueAdapter adapter = new BarberViewQueueAdapter(requireContext(), gen, requireActivity().getSupportFragmentManager(), getMaxQueueNumber(items), gen);
            recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
            recyclerView.setAdapter(adapter);
            adapter.setOnTimerSettedListener(MainPageBarberFragment.this);
            adapter.setOnWarnedClosedListener(MainPageBarberFragment.this);
            recyclerView.setVisibility(View.VISIBLE);
            info.setVisibility(View.VISIBLE);

        } else {

            info.setVisibility(View.GONE);
            recyclerView.setVisibility(View.GONE);

        }
    }


    private int getMaxQueueNumber(ArrayList<ItemBarberVQ> items) {

        ArrayList<Integer> qs = new ArrayList<>();

        for (ItemBarberVQ i : items) {
            if (i.getStatus().equals("Em atendimento")) {
                qs.add(Integer.parseInt(i.getNumber()));
            }
        }

        return qs.isEmpty() ? 0 : Collections.max(qs);

    }

    @Override
    public void onStop() {
        super.onStop();
        fragmentnRunning = false;
    }

    @Override
    public void onResumeSet() {
        fragmentnRunning = true;
        lookUpQueue();
        lookLeaveQ();
        Toast.makeText(requireContext(), "onresume", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onTimerSet() {
        lookUpQueue();
    }


    @Override
    public void onWarnClosed() {
        lookUpQueue();
    }

}


