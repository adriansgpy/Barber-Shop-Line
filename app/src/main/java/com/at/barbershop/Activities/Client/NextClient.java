package com.at.barbershop.Activities.Client;

import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.at.barbershop.R;
import com.at.barbershop.Singleton.AudioManager;
import com.ebanx.swipebtn.OnStateChangeListener;
import com.ebanx.swipebtn.SwipeButton;

public class NextClient extends AppCompatActivity {

    private SwipeButton swp;
    private Button exit;
    private TextView qNumber, msg, conf_txt;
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

        msg = findViewById(R.id.textView2);
        qNumber = findViewById(R.id.qNumber);
        //conf_txt = findViewById(R.id.conf_txt);

        msg.setText(getSharedPreferences("INFO", MODE_PRIVATE).getString("name", "") + ", dirija-se ao estabelecimento o mais rápido possível, atrasos poderão fazer com que outro cliente seja atendido antes de você.");
        qNumber.setText("Cliente n°" + getSharedPreferences("INFO", MODE_PRIVATE).getString("qNumber", ""));

        exit.setOnClickListener(View -> {
            SharedPreferences.Editor e = getSharedPreferences("INFO", MODE_PRIVATE).edit();
            e.remove("barberID");
            e.remove("barberPUSHID");
            e.remove("barberSNAME");
            e.remove("qNumber");
            e.apply();

            finishAffinity();
            startActivity(new Intent(getApplicationContext(), MainActivityClient.class));
        });

        swp.setOnStateChangeListener(new OnStateChangeListener() {
            @Override
            public void onStateChange(boolean active) {
                exit.setVisibility(View.VISIBLE);
                new Handler().postDelayed(() -> swp.setVisibility(View.GONE), 1500);
                AudioManager.getInstance().stop();
            }
        });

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
        if (!AudioManager.getInstance().isPlaying()) {
            AudioManager.getInstance().play(this, R.raw.notif2);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopMediaPlayer();
    }
}
