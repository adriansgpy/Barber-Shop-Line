
package com.at.barbershop.Activities.Barber;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.at.barbershop.Fragments.Barber.MainPageBarberFragment;
import com.at.barbershop.Fragments.Barber.ProfileBarberFragment;
import com.at.barbershop.Fragments.Barber.ProfilesBarberFramgnet;
import com.at.barbershop.R;
import com.at.barbershop.Singleton.NetworkManager;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.install.model.UpdateAvailability;
import com.google.firebase.Firebase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class MainActivityBarber extends AppCompatActivity implements ProfileBarberFragment.onAccountLoggedOff {
    private NetworkManager networkChangeReceiver = new NetworkManager();
    private onResumeDetected listener;
    private boolean isLoggedOff = false;
    private String pushId;
    private String userId;
    private boolean isFinishing = false; // Flag para controlar o fechamento da atividade

    @Override
    public void onLoggedOff() {
        isLoggedOff = true;
    }

    public interface onResumeDetected {
        void onResumeSet();
    }

    public void setOnResumeListener(onResumeDetected listener) {
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_barber);
        SharedPreferences sharedPreferences = getSharedPreferences("INFO", Context.MODE_PRIVATE);
        pushId = sharedPreferences.getString("pushId", null);
        userId = sharedPreferences.getString("id", null);
        FirebaseDatabase.getInstance().getReference("Users")
                .child("Barber").child(pushId).child(userId).child("online").setValue(true);



        checkForAppUpdate();

        BottomNavigationView bottomNavigationView = findViewById(R.id.customBottomBar);
        bottomNavigationView.setOnNavigationItemSelectedListener(navListener);

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.framelayoutBarber, new MainPageBarberFragment())
                    .commit();
        }

        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users")
                .child("Barber").child(pushId).child(userId).child("online");

        userRef.onDisconnect().setValue(false).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {

                if(task.isComplete()){

                    FirebaseDatabase.getInstance().getReference("Users")
                            .child("Barber").child(pushId).child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot snapshot) {
                                    if(!snapshot.child("barbershopName").exists()){
                                        FirebaseDatabase.getInstance().getReference("Users")
                                                .child("Barber").child(pushId).removeValue();
                                    }
                                }

                                @Override
                                public void onCancelled(@NonNull DatabaseError error) {

                                }
                            });

                }

            }
        });


    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finishAffinity();
    }

    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(networkChangeReceiver, filter);
    }



    @Override
    protected void onResume() {
        super.onResume();
        setUserStatus(true); // Define como online apenas se a barbearia ainda existir
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        isFinishing = true;
    }

    private final BottomNavigationView.OnNavigationItemSelectedListener navListener = new BottomNavigationView.OnNavigationItemSelectedListener() {
        @Override
        public boolean onNavigationItemSelected(@NonNull MenuItem item) {
            Fragment selectedFragment = null;

            if (item.getItemId() == R.id.navigation_home_barber) {
                selectedFragment = new MainPageBarberFragment();
            } else if (item.getItemId() == R.id.navigation_profile_barber) {
                selectedFragment = new ProfilesBarberFramgnet();
            }

            if (selectedFragment != null) {
                FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                transaction.replace(R.id.framelayoutBarber, selectedFragment);
                transaction.commit();
            }

            return true;
        }
    };

    private void checkForAppUpdate() {
        AppUpdateManagerFactory.create(this).getAppUpdateInfo().addOnSuccessListener(appUpdateInfo -> handleAppUpdateInfo(appUpdateInfo));
    }

    private void handleAppUpdateInfo(AppUpdateInfo appUpdateInfo) {
        if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
            showUpdateDialog();
        }
    }

    private void showUpdateDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setMessage("Nova versão disponível! Atualize para continuar utilizando o aplicativo.");
        builder.setTitle("Novidades");
        builder.setCancelable(false);
        builder.setPositiveButton("Atualizar", (dialogInterface, i) -> openPlayStore());
        builder.create().show();
    }

    private void openPlayStore() {
        finishAffinity();
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.at.barbershop&hl=pt_BR")));
    }

    private void setUserStatus(boolean isOnline) {
        if (pushId != null && userId != null) {
            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users")
                    .child("Barber").child(pushId).child(userId);

            // Verifica se a barbearia existe
            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        // Atualiza o status online apenas se a barbearia existir
                        userRef.child("online").setValue(isOnline);
                    } else {
                        Log.d("Firebase", "Barbearia não existe mais. Nenhuma atualização feita.");
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e("Firebase", "Erro ao verificar existência da barbearia", error.toException());

                    // Se a conexão falhar, ainda assim definimos o status como offline
                    if (!isOnline) {
                        userRef.child("online").setValue(false);
                    }
                }
            });
        }
    }

}
