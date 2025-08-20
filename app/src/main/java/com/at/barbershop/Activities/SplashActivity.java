package com.at.barbershop.Activities;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.at.barbershop.Activities.Barber.MainActivityBarber;
import com.at.barbershop.Activities.Client.MainActivityClient;
import com.at.barbershop.Activities.Client.QueueClientActivity;
import com.at.barbershop.R;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.appopen.AppOpenAd;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class SplashActivity extends AppCompatActivity {
    private AppOpenAd appOpenAd;
    private boolean isActivityRunning = true;
    private boolean adLoaded = false;
    private boolean adDismissed = false;
    private boolean timeoutReached = false;
    private final Handler adTimeoutHandler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MobileAds.initialize(this);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.roda);
        Animation fadeIn = new AlphaAnimation(0, 1);
        fadeIn.setDuration(1000);
        fadeIn.setFillAfter(true);
        logo.startAnimation(fadeIn);

        startAdTimeout();
        //loadAppOpenAd();
    }

    private void startAdTimeout() {
        adTimeoutHandler.postDelayed(() -> {
            if (!adLoaded) {
                timeoutReached = true;
                proceedToNextActivity();
            }
        }, 8000);
    }

    private void loadAppOpenAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        AppOpenAd.load(this, "ca-app-pub-3774461583765336/2699491588", adRequest, 1, new AppOpenAd.AppOpenAdLoadCallback() {
            @Override
            public void onAdFailedToLoad(LoadAdError loadAdError) {
                proceedToNextActivity();
            }

            @Override
            public void onAdLoaded(AppOpenAd appOpenAd) {
                if (timeoutReached) {
                    return;
                }
                SplashActivity.this.appOpenAd = appOpenAd;
                adLoaded = true;
                showAdIfAvailable();
            }
        });
    }

    private void showAdIfAvailable() {
        if (appOpenAd != null) {
            appOpenAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    adDismissed = true;
                    proceedToNextActivity();
                }

                @Override
                public void onAdFailedToShowFullScreenContent(AdError adError) {
                    proceedToNextActivity();
                }
            });
            appOpenAd.show(this);
        } else {
            proceedToNextActivity();
        }
    }

    private void proceedToNextActivity() {
        if (!adLoaded || adDismissed || timeoutReached) {
            autoLogin();
        }
    }

    private void autoLogin() {
        new Handler().postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences("INFO", MODE_PRIVATE);
            if (prefs.getString("id", "").isEmpty()) {
                startActivity(new Intent(this, ClientOrBarber.class));
                finish();
            } else {
                Query q = FirebaseDatabase.getInstance()
                        .getReference("Users")
                        .child(prefs.getString("type", ""))
                        .child(prefs.getString("pushId", ""))
                        .child(prefs.getString("id", ""))
                        .orderByKey();

                q.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            if (prefs.getString("type", "").equals("Client")) {
                                if (!prefs.getString("qNumber", "").isEmpty() &&
                                        Integer.parseInt(prefs.getString("qNumber", "")) != 0) {
                                    showQueueDialog();
                                } else {
                                    startActivity(new Intent(SplashActivity.this, MainActivityClient.class));
                                    finish();
                                }
                            } else if (prefs.getString("type", "").equals("Barber")) {
                                if (snapshot.child("password").getValue().toString().equals(prefs.getString("password", ""))) {
                                    startActivity(new Intent(SplashActivity.this, MainActivityBarber.class));
                                    finish();
                                }
                            }
                        } else {
                            resetUserPreferences();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("SplashActivity", "Erro no Firebase: " + error.getMessage());
                    }
                });
            }
        }, 3000);
    }

    private void showQueueDialog() {
        new AlertDialog.Builder(SplashActivity.this)
                .setTitle("Você está em uma fila!")
                .setMessage("Detectamos que você está em uma fila de espera na barbearia " +
                        getSharedPreferences("INFO", MODE_PRIVATE).getString("barberSNAME", "") + ".")
                .setPositiveButton("Continuar", (dialog, which) -> {
                    finish();
                    startActivity(new Intent(getApplicationContext(), QueueClientActivity.class));
                })
                .setCancelable(false)
                .create()
                .show();
    }

    private void resetUserPreferences() {
        SharedPreferences.Editor editor = getSharedPreferences("INFO", MODE_PRIVATE).edit();
        editor.clear();
        editor.apply();

        new AlertDialog.Builder(SplashActivity.this)
                .setTitle("Atenção")
                .setMessage("Detectamos que você estava na fila de espera da barbearia " +
                        getSharedPreferences("INFO", MODE_PRIVATE).getString("barberSNAME", "") +
                        ", porém ela não se encontra mais disponível no momento! Tente entrar novamente se for de seu interesse. Obrigado!")
                .setPositiveButton("OK", (dialog, which) -> {
                    startActivity(new Intent(getApplicationContext(), MainActivityClient.class));
                    finish();
                })
                .setCancelable(false)
                .create()
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        isActivityRunning = false;
    }
}
