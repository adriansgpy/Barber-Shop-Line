package com.at.barbershop.Activities.Client;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.PowerManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.at.barbershop.Adapters.BarberViewQueueAdapter;
import com.at.barbershop.Adapters.ClientViewQueueAdapter;
import com.at.barbershop.Dialog.DialogNearTurn;
import com.at.barbershop.Models.ItemBarberVQ;
import com.at.barbershop.R;
import com.at.barbershop.Singleton.AudioManager;
import com.ebanx.swipebtn.OnStateChangeListener;
import com.ebanx.swipebtn.SwipeButton;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Query;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.Queue;
import java.util.function.ObjIntConsumer;

public class QueueClientActivity extends AppCompatActivity{
    RelativeLayout rl;
    TextView name, msg, disconnected, my_pass, current_pass, cp, cc;
    ImageButton notification;
    Button leaveQueue;
    TextView timerInService;
    int qNumber;
    boolean isActivityRunning = true;
    private boolean isDialogShown = false;

    //

    DatabaseReference queueRef;
    boolean deactivatedNotification = false;
    Query q;
    private boolean isNearTurnActive = false;
    private boolean isTurn = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_queue_client);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        PowerManager powerManager = (PowerManager) getSystemService(Context.POWER_SERVICE);
        boolean isBatterySaverOn = powerManager.isPowerSaveMode();

        if (isBatterySaverOn) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setCancelable(false);
            builder.setTitle("Atenção");
            builder.setMessage("Você está com a economia de bateria ativada, recursos como notificação do aplicativo pode não funcionar para economizar a sua bateria caso o aplicativo esteja aberto em segundo plano.");
            builder.setPositiveButton("OK", null);
            builder.setCancelable(false);
            builder.create().show();
        }

        startComponents();

        qNumber = Integer.parseInt(getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", ""));
        name = findViewById(R.id.name);
        timerInService = findViewById(R.id.timerInService);
        disconnected = findViewById(R.id.disconnected);
        msg = findViewById(R.id.msg);
        name.setText(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberSNAME", ""));
        rl = findViewById(R.id.main);
        cc = findViewById(R.id.checkin_confirmed);
        cp = findViewById(R.id.checkin_pending);
        my_pass.setText(getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", ""));

        startQueue();
        //startQueueChildLookout();
        watchCurrentPass();
        watchBarbershopState();
        leaveQueue.setOnClickListener(View ->{
            setRequest();
        });

    }

    private void watchBarbershopState(){
        Query q = FirebaseDatabase.getInstance().getReference("Users").child("Barber")
                .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberPUSHID", ""))
                .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberID", "")).orderByKey();
        q.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                Boolean isOnline = snapshot.child("online").getValue(Boolean.class);
                if (isOnline != null && !isOnline) {
                    if (!isDialogShown) {
                        //showOfflineDialog();
                        disconnected.setVisibility(View.VISIBLE);
                    }
                } else {
                    disconnected.setVisibility(View.GONE);
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

    }

    private void setRequest() {
        FirebaseDatabase.getInstance().getReference("Users").child("Barber").child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberPUSHID", ""))
                .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberID", "")).child("queue").child(getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", "")).child("status").addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        Log.d("aimlabs", snapshot.getKey().toString());

                        if(snapshot.getValue(String.class).equals("Em espera")){
                            AlertDialog.Builder builder = new AlertDialog.Builder(QueueClientActivity.this);
                            builder.setMessage("Você realmente deseja sair da fila?");
                            builder.setPositiveButton("Sim", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {


                                    FirebaseDatabase.getInstance().getReference("Users").child("Barber").child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberPUSHID", ""))
                                            .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberID", "")).child("queueCount").addListenerForSingleValueEvent(new ValueEventListener() {
                                                @Override
                                                public void onDataChange(@NonNull DataSnapshot snapshot) {

                                                    int newValue = snapshot.getValue(Integer.class) - 1;
                                                    FirebaseDatabase.getInstance().getReference("Users").child("Barber").child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberPUSHID", ""))
                                                            .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberID", "")).child("queueCount").setValue(newValue).addOnCompleteListener(new OnCompleteListener<Void>() {

                                                                @Override
                                                                public void onComplete(@NonNull Task<Void> task) {
                                                                    FirebaseDatabase.getInstance().getReference("Users").child("Barber").child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberPUSHID", ""))
                                                                            .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberID", "")).child("queue").child(getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", ""))
                                                                            .removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                                                                                @Override
                                                                                public void onComplete(@NonNull Task<Void> task) {


                                                                                    SharedPreferences.Editor e = getSharedPreferences("INFO", MODE_PRIVATE).edit();
                                                                                    e.remove("barberID");
                                                                                    e.remove("barberPUSHID");
                                                                                    e.remove("barberSNAME");
                                                                                    e.remove("qNumber");
                                                                                    e.apply();
                                                                                    isActivityRunning = false;
                                                                                    finish();
                                                                                    startActivity(new Intent(getApplicationContext(), MainActivityClient.class));




                                                                                }
                                                                            });
                                                                }
                                                            });



                                                }

                                                @Override
                                                public void onCancelled(@NonNull DatabaseError error) {

                                                }
                                            });


                                    /**/
                                }
                            });

                            builder.setNegativeButton("Não", null);
                            builder.setCancelable(false);
                            builder.create().show();
                        }else{

                            FirebaseDatabase.getInstance().getReference("Users").child("Barber").child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberPUSHID", ""))
                                    .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberID", "")).child("leave").child(getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", ""))
                                    .setValue(false).addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task) {

                                            AlertDialog.Builder builder = new AlertDialog.Builder(QueueClientActivity.this);
                                            builder.setTitle("Atenção");
                                            builder.setMessage("Aguarde até que o atendente confirme a sua saída da fila.");
                                            builder.setCancelable(false);
                                            builder.create().show();


                                        }
                                    });

                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
    }



    private void deactiveLongNotification() {
        AudioManager.getInstance().stop();
    }

    private void notificate() {
        MediaPlayer mediaPlayer = MediaPlayer.create(this, R.raw.notif);
        mediaPlayer.start();
        mediaPlayer.setOnCompletionListener( mp -> mp.release() );
    }

    @Override
    protected void onResume() {
        super.onResume();
        startQueue();
        isActivityRunning = true;
    }

    private void startQueue() {
        q = FirebaseDatabase.getInstance().getReference("Users").child("Barber")
                .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberPUSHID", ""))
                .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberID", "")).orderByKey();
        q.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(isActivityRunning){
                    if(snapshot.exists()){
                        String status = "";
                        boolean removed = true;
                        boolean isInService = false;
                        for(DataSnapshot cl : snapshot.child("queue").getChildren()) {
                            if(!getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", "").isEmpty()){
                                if (Integer.parseInt(cl.getKey().toString()) == Integer.parseInt(getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", ""))) {
                                    removed = false;
                                    status = cl.child("status").getValue(String.class);
                                    break;
                                }
                            }
                        }


                        /*Boolean isOnline = snapshot.child("online").getValue(Boolean.class);
                        if (isOnline != null && !isOnline) {
                            if (!isDialogShown) {
                                showOfflineDialog();
                                disconnected.setVisibility(View.VISIBLE);
                            }
                        } else {
                            isDialogShown = false;
                            disconnected.setVisibility(View.GONE);
                        }*/

                        String kkkk = getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", "");
                        String sts = snapshot.child("queue").child(kkkk).child("status").getValue(String.class);

                        if(sts != null && !kkkk.isEmpty()){
                            if (snapshot.child("queue").child(kkkk).child("status").getValue(String.class).equals("Aguardando check-in")) {
                                startActivity(new Intent(getApplicationContext(), NearTurnClient.class));
                                return;
                            }
                        }

                        if(removed && isActivityRunning){

                            SharedPreferences.Editor e = getSharedPreferences("INFO", MODE_PRIVATE).edit();
                            e.remove("barberID");
                            e.remove("barberPUSHID");
                            e.remove("barberSNAME");
                            e.remove("qNumber");
                            e.apply();

                            AlertDialog.Builder builder = new AlertDialog.Builder(QueueClientActivity.this);
                            builder.setTitle("Você foi removido da fila de espera");
                            builder.setMessage("Entre em contato com o administrador da fila de espera para mais informações.");
                            builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {

                                    deactiveLongNotification();
                                    finish();
                                    startActivity(new Intent(getApplicationContext(), MainActivityClient.class));

                                }
                            });
                            builder.setCancelable(false);
                            builder.create().show();

                        }else{


                            for (DataSnapshot s : snapshot.child("queue").getChildren()) {
                                if (s.child("status").getValue(String.class).equals("Em atendimento")) {
                                    isInService = true;
                                    break;
                                }
                            }
                            int countingTurn = 0;
                            boolean foundCurrentService = false;
                            for (DataSnapshot s : snapshot.child("queue").getChildren()) {
                                int clientNumber = Integer.parseInt(s.getKey());
                                if (foundCurrentService && clientNumber < qNumber) {
                                    countingTurn++;
                                }
                            }

                            if (!foundCurrentService) {
                                countingTurn = 0;
                                for (DataSnapshot s : snapshot.child("queue").getChildren()) {
                                    int clientNumber = Integer.parseInt(s.getKey());

                                    if (clientNumber < qNumber) {
                                        Log.d("countingturn test", countingTurn + "");

                                        countingTurn++;
                                    }
                                }
                            }

                            if(snapshot.child("queue").child(getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", "")).child("status").getValue(String.class).equals("Check-in")) {
                                cp.setVisibility(View.GONE);
                                cc.setVisibility(View.VISIBLE);
                            }else if(snapshot.child("queue").child(getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", "")).child("status").getValue(String.class).equals("Aguardando check-in")){
                                cp.setVisibility(View.VISIBLE);
                                cc.setVisibility(View.GONE);
                            }

                            if (countingTurn == 2 && isInService||countingTurn == 1 && isInService) {

                                if(!isNearTurnActive){
                                    isNearTurnActive = true;
                                    String barberPUSHID = getSharedPreferences("INFO", MODE_PRIVATE).getString("barberPUSHID", "");
                                    String barberID = getSharedPreferences("INFO", MODE_PRIVATE).getString("barberID", "");
                                    String qNumber = getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", "");
                                    final DatabaseReference[] barberRef = {FirebaseDatabase.getInstance().getReference("Users").child("Barber")
                                            .child(barberPUSHID)
                                            .child(barberID)
                                            .child("queue")
                                            .child(qNumber)};

                                    Query q = barberRef[0].orderByKey();

                                    q.addListenerForSingleValueEvent(new ValueEventListener() {
                                        @Override
                                        public void onDataChange(@NonNull DataSnapshot snapshot) {

                                            if(snapshot.child("status").getValue(String.class).equals("Em espera")||snapshot.child("status").getValue(String.class).equals("Aguardando check-in")){

                                                if(!Objects.equals(snapshot.child("ckt").getValue(String.class), "---")){

                                                    startActivity(new Intent(getApplicationContext(), NearTurnClient.class));

                                                }else{

                                                    Calendar calendar = Calendar.getInstance();
                                                    calendar.add(Calendar.MINUTE, 10);
                                                    Date futureDate = calendar.getTime();
                                                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                                                    String formattedDate = sdf.format(futureDate);
                                                    String datePlusFiveMinutes = formattedDate;

                                                    barberRef[0] = FirebaseDatabase.getInstance().getReference("Users").child("Barber")
                                                            .child(barberPUSHID)
                                                            .child(barberID)
                                                            .child("queue")
                                                            .child(qNumber);

                                                    Log.d("FirebaseDebugX", "Referência: " + barberRef[0].toString());
                                                    barberRef[0].child("status").setValue("Aguardando check-in").addOnCompleteListener(new OnCompleteListener<Void>() {
                                                        @Override
                                                        public void onComplete(@NonNull Task<Void> task) {
                                                            if (task.isSuccessful()) {
                                                                Log.d("FirebaseDebugX", "Status atualizado com sucesso.");
                                                                barberRef[0].child("ckt").setValue(datePlusFiveMinutes).addOnCompleteListener(new OnCompleteListener<Void>() {
                                                                    @Override
                                                                    public void onComplete(@NonNull Task<Void> task) {
                                                                        if (task.isSuccessful()) {
                                                                            Log.d("FirebaseDebugX", "Ckt atualizado com sucesso.");

                                                                            startActivity(new Intent(getApplicationContext(), NearTurnClient.class));
                                                                        } else {

                                                                            Log.e("FirebaseError", "Erro ao definir ckt: " + task.getException());
                                                                        }
                                                                    }
                                                                });
                                                            } else {

                                                                Log.e("FirebaseError", "Erro ao definir status: " + task.getException());

                                                            }
                                                        }
                                                    });
                                                }
                                            }else if(snapshot.child("status").getValue(String.class).equals("Em atendimento")){

                                                startActivity(new Intent(getApplicationContext(), YourTurnClient.class));

                                            }
                                        }

                                        @Override
                                        public void onCancelled(@NonNull DatabaseError error) {

                                        }
                                    });

                                    //&& Objects.equals(snapshot.child("queue").child(getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", "")).child("status").getValue(String.class), "Fazer check-in")
                                }

                            } else if(countingTurn == 0){

                                if(!isTurn){
                                    isTurn = true;
                                    String barberPUSHID = getSharedPreferences("INFO", MODE_PRIVATE).getString("barberPUSHID", "");
                                    String barberID = getSharedPreferences("INFO", MODE_PRIVATE).getString("barberID", "");
                                    String qNumber = getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", "");
                                    if(snapshot.child("queue").child(qNumber).child("status").getValue(String.class).equals("Em espera")||snapshot.child("queue").child(qNumber).child("status").getValue(String.class).equals("Aguardando check-in")){
                                        if(!isNearTurnActive) {
                                            isNearTurnActive = true;
                                            Log.d("countingturn test", "É UM");
                                            final DatabaseReference[] barberRef = {FirebaseDatabase.getInstance().getReference("Users").child("Barber")
                                                    .child(barberPUSHID)
                                                    .child(barberID)
                                                    .child("queue")
                                                    .child(qNumber)};

                                            Query q = barberRef[0].orderByKey();
                                            q.addListenerForSingleValueEvent(new ValueEventListener() {
                                                @Override
                                                public void onDataChange(@NonNull DataSnapshot snapshot) {
                                                    if(snapshot.child("status").getValue(String.class).equals("Em espera")||snapshot.child("status").getValue(String.class).equals("Aguardando check-in")){
                                                        if(!Objects.equals(snapshot.child("ckt").getValue(String.class), "---")){

                                                            startActivity(new Intent(getApplicationContext(), NearTurnClient.class));

                                                        }else{

                                                            Calendar calendar = Calendar.getInstance();
                                                            calendar.add(Calendar.MINUTE, 10);
                                                            Date futureDate = calendar.getTime();
                                                            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                                                            String formattedDate = sdf.format(futureDate);
                                                            String datePlusFiveMinutes = formattedDate;

                                                            barberRef[0] = FirebaseDatabase.getInstance().getReference("Users").child("Barber")
                                                                    .child(barberPUSHID)
                                                                    .child(barberID)
                                                                    .child("queue")
                                                                    .child(qNumber);

                                                            Log.d("FirebaseDebugX", "Referência: " + barberRef[0].toString());
                                                            barberRef[0].child("status").setValue("Aguardando check-in").addOnCompleteListener(new OnCompleteListener<Void>() {
                                                                @Override
                                                                public void onComplete(@NonNull Task<Void> task) {
                                                                    if (task.isSuccessful()) {
                                                                        Log.d("FirebaseDebugX", "Status atualizado com sucesso.");
                                                                        barberRef[0].child("ckt").setValue(datePlusFiveMinutes).addOnCompleteListener(new OnCompleteListener<Void>() {
                                                                            @Override
                                                                            public void onComplete(@NonNull Task<Void> task) {
                                                                                if (task.isSuccessful()) {

                                                                                    Log.d("FirebaseDebugX", "Ckt atualizado com sucesso.");

                                                                                    startActivity(new Intent(getApplicationContext(), NearTurnClient.class));

                                                                                } else {

                                                                                    Log.e("FirebaseError", "Erro ao definir ckt: " + task.getException());

                                                                                }
                                                                            }
                                                                        });
                                                                    } else {

                                                                        Log.e("FirebaseError", "Erro ao definir status: " + task.getException());

                                                                    }
                                                                }
                                                            });

                                                        }
                                                    }
                                                }

                                                @Override public void onCancelled(@NonNull DatabaseError error) {}

                                            });
                                        }

                                    }else{
                                        startActivity(new Intent(getApplicationContext(), YourTurnClient.class));

                                    }
                                }
                            }else if(status.equals("Em atendimento")){

                                startActivity(new Intent(getApplicationContext(), YourTurnClient.class));

                            }
                        }

                    }else{
                        AlertDialog.Builder builder = new AlertDialog.Builder(QueueClientActivity.this);
                        builder.setTitle("Atenção!");
                        builder.setMessage("A fila de espera não pode ser encontrada. Entre em contato com o(a) dono do estabelecimento ou tente novamente mais tarde.");
                        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                                SharedPreferences s = getSharedPreferences("INFO", MODE_PRIVATE);
                                SharedPreferences.Editor e = s.edit();
                                e.remove("barberID");
                                e.remove("barberSNAME");
                                e.remove("barberPUSHID");
                                e.apply();

                                startActivity(new Intent(getApplicationContext(),  MainActivityClient.class));
                                finish();

                            }
                        });

                        builder.setCancelable(false);
                        builder.create().show();

                    }
                }
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {}

        });

    }

    private void watchCurrentPass() {
        String barberPUSHID = getSharedPreferences("INFO", MODE_PRIVATE).getString("barberPUSHID", "");
        String barberID = getSharedPreferences("INFO", MODE_PRIVATE).getString("barberID", "");

        q = FirebaseDatabase.getInstance().getReference("Users")
                .child("Barber")
                .child(barberPUSHID)
                .child(barberID)
                .child("queue")
                .orderByKey();

        q.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (isActivityRunning && snapshot.exists()) {
                    ArrayList<ItemBarberVQ> clients = new ArrayList<>();
                    int inServiceCount = 0;

                    for (DataSnapshot c : snapshot.getChildren()) {
                        ItemBarberVQ client = new ItemBarberVQ();
                        client.setNumber(c.getKey());
                        client.setTimer(c.child("timer").getValue(String.class));
                        client.setStatus(c.child("status").getValue(String.class));

                        if (isInService(client.getStatus())) {
                            inServiceCount++;
                            if (inServiceCount == 1) {
                            }
                        }

                        clients.add(client);
                    }

                    updateCurrentPass(clients);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Tratamento de erro (opcional)
            }
        });
    }

    private boolean isInService(String status) {
        return status.equals("Em atendimento") || status.equals("Pagamento") || status.equals("Conclusão");
    }

    private void updateCurrentPass(ArrayList<ItemBarberVQ> clients) {
        if (clients == null || clients.isEmpty()) {
            current_pass.setText("Nenhum cliente na fila");
            timerInService.setText(""); // Limpa o timer
            return;
        }

        String currentServingClientNumber = "---";

        boolean hasClientInService = false;
        int count = 0;

        for (ItemBarberVQ client : clients) {
            String status = client.getStatus();
            if ("Em atendimento".equals(status) || "Pagamento".equals(status) || "Conclusão".equals(status)) {
                count++;
            }
        }

        if (count > 1) {

            String lastClientInService = null;
            String timer = "";
            for (ItemBarberVQ client : clients) {

                String status = client.getStatus();

                if (isInService(status)) {
                    timer = client.getTimer();
                    lastClientInService = client.getNumber();
                    hasClientInService = true;
                }

            }

            if (hasClientInService) {

                currentServingClientNumber = lastClientInService;
                startTimer(timer);

            }

        } else {

            for (ItemBarberVQ client : clients) {

                String status = client.getStatus();

                if ("Em atendimento".equals(status) || "Pagamento".equals(status) || "Conclusão".equals(status)) {

                    currentServingClientNumber = client.getNumber();
                    hasClientInService = true;

                    String timerString = client.getTimer();

                    if (timerString.isEmpty()) {

                        timerInService.setVisibility(View.GONE);

                    } else {

                        timerInService.setVisibility(View.VISIBLE);
                        startTimer(timerString);

                    }

                    break;

                }

            }

        }

        ItemBarberVQ lastWaitingClient = null;

        for (ItemBarberVQ client : clients) {

            String status = client.getStatus();

            if ("Aguardando check-in".equals(status)) {
                lastWaitingClient = client;
            }

            break;
        }

        if (lastWaitingClient != null) {

            int waitingCount = 0;

            for (ItemBarberVQ client : clients) {
                if ("Aguardando check-in".equals(client.getStatus())) {
                    waitingCount++;
                }
            }

            if (waitingCount > 1) {
                currentServingClientNumber = lastWaitingClient.getNumber();
            } else {
                currentServingClientNumber = lastWaitingClient.getNumber();
            }
        }

        if (!hasClientInService) {
            timerInService.setVisibility(View.GONE);
        }

        if(Objects.equals(currentServingClientNumber, "---")){

            boolean foundCheckin = false;

            for (ItemBarberVQ client : clients) {
                String status = client.getStatus();
                if ("Check-in".equals(status)) {
                    currentServingClientNumber = client.getNumber();
                    foundCheckin = true;
                    break;
                }
            }


            if(!foundCheckin){
                for (ItemBarberVQ client : clients) {
                    String status = client.getStatus();
                    if ("Em espera".equals(status)) {
                        currentServingClientNumber = client.getNumber();
                        break;
                    }
                }
            }

        }

        current_pass.setText(currentServingClientNumber);

    }

    private void startTimer(String timerString) {

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

        try {

            Date endTime = sdf.parse(timerString);
            long remainingTime = endTime.getTime() - System.currentTimeMillis();

            if (remainingTime > 0) {
                new CountDownTimer(remainingTime, 1000) {

                    public void onTick(long millisUntilFinished) {
                        long seconds = (millisUntilFinished / 1000) % 60;
                        long minutes = (millisUntilFinished / (1000 * 60)) % 60;
                        long hours = (millisUntilFinished / (1000 * 60 * 60)) % 24;

                        timerInService.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));
                    }

                    public void onFinish() {
                        timerInService.setText("Atendimento sendo finalizado...");
                    }

                }.start();

            } else {

                timerInService.setText("Atendimento já finalizado");

            }

            timerInService.setVisibility(View.VISIBLE);

        } catch (ParseException e) {
            e.printStackTrace();
            timerInService.setText("Erro ao calcular o tempo");
        }
    }

    private void showOfflineDialog() {

        if (isDialogShown) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(QueueClientActivity.this);
        builder.setTitle("Atenção");
        builder.setMessage("O administrador do comércio está offline. Aguarde um momento até que o estabelecimento fique online novamente ou entre em contato com o proprietário.");
        builder.setPositiveButton("OK", (dialog, which) -> {
            isDialogShown = false;
        });
        builder.setCancelable(false);
        AlertDialog dialog = builder.create();
        dialog.show();
        isDialogShown = true;

    }

    private void startComponents() {
        leaveQueue = findViewById(R.id.leave_queue);
        notification = findViewById(R.id.notification);
        current_pass = findViewById(R.id.current_client);
        my_pass = findViewById(R.id.my_pass);
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        isActivityRunning = false;
        isNearTurnActive = false;

        Query q = FirebaseDatabase.getInstance().getReference("Users")
                .child("Barber")
                .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberPUSHID", ""))
                .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberID", ""))
                .child("queue").orderByKey();

        q.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String qNumber = getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", "");
                if(snapshot.child(qNumber).exists()) {

                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseError", "Erro ao acessar o banco de dados: " + error.getMessage());
            }
        });
    }

}