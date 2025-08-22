package com.at.barbershop.Activities.Client;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.at.barbershop.R;
import com.at.barbershop.Singleton.AudioManager;
import com.ebanx.swipebtn.OnStateChangeListener;
import com.ebanx.swipebtn.SwipeButton;

public class YourTurnClient extends AppCompatActivity {

    private SwipeButton swp;
    private Button exit;
    private TextView qNumber, msg, msg2;
    private MediaPlayer mediaPlayer;
    private boolean isMediaPlaying = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_your_turn_client);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        swp = findViewById(R.id.swipe_btn);
        exit = findViewById(R.id.btn_leave);
        msg = findViewById(R.id.textView2);
        msg2 = findViewById(R.id.textView);
        qNumber = findViewById(R.id.qNumber);

        qNumber.setText("Cliente n°" + getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", ""));

        exit.setOnClickListener(View -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(YourTurnClient.this);
            builder.setTitle("Atenção");
            builder.setMessage("Apenas saia desta tela se você já se identificou para o atendente mostrando o seu número da fila. Você realmente deseja sair?");
            builder.setPositiveButton("Sair", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    SharedPreferences.Editor e = getSharedPreferences("INFO", MODE_PRIVATE).edit();
                    e.remove("barberID");
                    e.remove("barberPUSHID");
                    e.remove("barberSNAME");
                    e.remove("qNumber");
                    e.apply();

                    finishAffinity();
                    startActivity(new Intent(getApplicationContext(), MainActivityClient.class));
                }
            });
            builder.setNegativeButton("Cancelar", null);
            builder.setCancelable(false);
            builder.create().show();
        });

        swp.setOnStateChangeListener(new OnStateChangeListener() {
            @Override
            public void onStateChange(boolean active) {
                exit.setVisibility(View.VISIBLE);
                new Handler().postDelayed(() -> swp.setVisibility(View.GONE), 1500);
                AudioManager.getInstance().stop();
            }
        });

        setFinishOnTouchOutside(false);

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
        builder.setNegativeButton("Não", null);
        builder.setCancelable(false);
        builder.show();
    }

    private void stopMediaPlayer() {
        if (mediaPlayer != null && isMediaPlaying) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
            isMediaPlaying = false;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        AudioManager.getInstance().stop();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Iniciar o MediaPlayer se necessário
        if (!AudioManager.getInstance().isPlaying()) {
            AudioManager.getInstance().play(this, R.raw.notif2);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopMediaPlayer(); // Garanta que o MediaPlayer seja parado ao destruir a atividade
    }
}
