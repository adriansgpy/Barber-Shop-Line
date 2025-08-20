package com.at.barbershop.Activities.Client;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.biometrics.BiometricManager;
import android.media.FaceDetector;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.at.barbershop.R;
import com.at.barbershop.Singleton.AudioManager;
import com.ebanx.swipebtn.OnStateChangeListener;
import com.ebanx.swipebtn.SwipeButton;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NearTurnClient extends AppCompatActivity {

    ImageView ppl;
    private LinearLayout ll;
    private SwipeButton swp;
    private TextView myP, currP;
    private boolean isActivityRunning = true;
    private Button confirm, decline;
    private TextView qNumber, timertxt, txt, conf_txt;
    private boolean isAudioEnabled = true;
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_near_turn);

        AudioManager.getInstance().play(this, R.raw.notif2);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {

            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;

        });

        //A confirmação da sua presença foi enviada, ao chegar no estabelecimento, solicite o check-in.

        ll = findViewById(R.id.linearLayout8);
        txt = findViewById(R.id.textView);
        //conf_txt = findViewById(R.id.conf_txt);
        ppl = findViewById(R.id.ppl);

        txt.setText("Atenção, o estabelecimento está solicitando a sua presença para ser atendido. Dirija-se ao estabelecimento imediatamente e identifique-se ao atendente dizendo que você é o número " + getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", "") + " da fila.");

        timertxt = findViewById(R.id.timer_client);
        swp = findViewById(R.id.swipe_btn);
        swp.setOnStateChangeListener(new OnStateChangeListener() {
            @Override
            public void onStateChange(boolean active) {
                ll.setVisibility(View.VISIBLE);
                stopMediaPlayer();
                swp.setVisibility(View.GONE);
                isAudioEnabled = !active;

            }
        });

        qNumber = findViewById(R.id.qNumber);

        //confirm = findViewById(R.id.confirm_presence);
        decline = findViewById(R.id.exit);

        qNumber.setText("Cliente n°" + getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", ""));

        decline.setOnClickListener(View -> {

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Atenção");
            builder.setMessage("Se você cancelar o agendamento, você irá ser retirado da fila automaticamente. Você realmente deseja cancelar?");
            builder.setPositiveButton("Cancelar agendamento", (dialog, which) ->
                    FirebaseDatabase.getInstance().getReference("Users").child("Barber").child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberPUSHID", ""))
                            .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberID", ""))
                                    .child("queue").child(getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", "")).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if(task.isSuccessful()) {
                                stopMediaPlayer();

                                SharedPreferences.Editor e = getSharedPreferences("INFO", MODE_PRIVATE).edit();
                                e.remove("barberID");
                                e.remove("barberPUSHID");
                                e.remove("barberSNAME");
                                e.remove("qNumber");
                                e.apply();

                                finishAffinity();
                                startActivity(new Intent(getApplicationContext(), MainActivityClient.class));
                            }
                        }
                    }));
            builder.setNegativeButton("Não", null);
            builder.create().show();
        });

       /*confirm.setOnClickListener(View->{

            Toast.makeText(this, "confirmação em andamento", Toast.LENGTH_SHORT).show();
            confirm.setVisibility(View.GONE);
            conf_txt.setText("A confirmação da sua presença foi enviada, ao chegar no estabelecimento, solicite o check-in.");
            ppl.setVisibility(View.VISIBLE);


        });*/


        startTimer();

        FirebaseDatabase.getInstance().getReference("Users").child("Barber")
                .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberPUSHID", ""))
                .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberID", ""))
                .child("queue")
                .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", "")).addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if(!snapshot.exists()){
                            SharedPreferences.Editor e = getSharedPreferences("INFO", MODE_PRIVATE).edit();
                            e.remove("barberID");
                            e.remove("barberPUSHID");
                            e.remove("barberSNAME");
                            e.remove("qNumber");
                            e.apply();

                            AlertDialog.Builder builder = new AlertDialog.Builder(NearTurnClient.this);
                            builder.setTitle("Você foi removido da fila de espera");
                            builder.setMessage("Entre em contato com o administrador da fila de espera para mais informações.");
                            builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    finish();
                                    startActivity(new Intent(getApplicationContext(), MainActivityClient.class));
                                }
                            });
                            builder.setCancelable(false);
                            builder.create().show();
                        }

                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });


        FirebaseDatabase.getInstance().getReference("Users").child("Barber")
                .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberPUSHID", ""))
                .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberID", ""))
                .child("queue")
                .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", "")).child("status").addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if(snapshot.exists()){
                            if(snapshot.getValue(String.class).equals("Check-in")){
                                startActivity(new Intent(getApplicationContext(), QueueClientActivity.class));
                                finishAffinity();
                            }
                        }
                    }

                    @Override public void onCancelled(@NonNull DatabaseError error) {}

                });


        setFinishOnTouchOutside(false);

    }

    private void startTimer() {

        Query q = FirebaseDatabase.getInstance().getReference("Users").child("Barber")
                .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberPUSHID", ""))
                .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("barberID", ""))
                .child("queue")
                .child(getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", ""))
                .orderByKey();

        q.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String timer = snapshot.child("ckt").getValue(String.class);

                if (timer != null) {

                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                    try {
                        Date endTime = sdf.parse(timer);
                        long currentTime = System.currentTimeMillis();
                        long difference = endTime.getTime() - currentTime;

                        if (difference > 0) {

                            long seconds = (difference / 1000) % 60;
                            long minutes = (difference / (1000 * 60)) % 60;

                            timertxt.setText("Você tem " + minutes + " minutos e " + seconds + " segundos");

                            new Handler().postDelayed(new Runnable() {

                                @Override
                                public void run() {
                                    startTimer();
                                }

                            }, 1000);

                        } else {
                            timertxt.setText("Tempo esgotado");
                            AlertDialog.Builder builder = new AlertDialog.Builder(NearTurnClient.this);
                            builder.setTitle("Atenção");
                            builder.setMessage("Tempo esgotado, a sua vaga poderá ser cancelada a qualquer momento caso você não faça o check-in.");
                            builder.setPositiveButton("OK", null);
                            builder.setCancelable(false);
                            builder.create().show();

                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private void stopMediaPlayer() {
        AudioManager.getInstance().stop();
    }

    @Override
    protected void onPause() {
        super.onPause();
        AudioManager.getInstance().stop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        isActivityRunning = false;
        stopMediaPlayer();
    }


    @Override
    public void onBackPressed() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Atenção");
        builder.setMessage("Aguarde até que o check-in seja realizado.");
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
            }
        });
        builder.setCancelable(false);
        builder.show();

    }

    @Override
    protected void onResume() {

        super.onResume();
        if (!AudioManager.getInstance().isPlaying() && isAudioEnabled) {
            AudioManager.getInstance().play(this, R.raw.notif2);
            if(AudioManager.getInstance().isPlaying()){
                Toast.makeText(this, "está tocando", Toast.LENGTH_SHORT).show();
            }
        }

    }


}
