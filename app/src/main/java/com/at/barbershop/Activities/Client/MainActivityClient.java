package com.at.barbershop.Activities.Client;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager.widget.ViewPager;

import com.at.barbershop.Activities.Login;
import com.at.barbershop.Adapters.AdapterVP;
import com.at.barbershop.Adapters.AdapterVPDC;
import com.at.barbershop.Adapters.AdapterVPPB;
import com.at.barbershop.Fragments.Barber.DialogBarbershopClient;
import com.at.barbershop.Models.BarberShopDialogModel;
import com.at.barbershop.R;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.tabs.TabLayout;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.install.model.UpdateAvailability;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class MainActivityClient extends AppCompatActivity {

    TextView greeting;
    AppCompatButton search;
    ImageButton exit, share, reportar, info;
    EditText barbershopId;
    ProgressBar loading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_client);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {

            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;

        });

        reportar = findViewById(R.id.report);
        info = findViewById(R.id.info);
        info.setOnClickListener(View->{
            androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
            builder.setTitle("Atenção");
            builder.setMessage("Você será redirecionado para o aplicativo Whatsapp para receber suporte, você deseja continuar?");
            builder.setPositiveButton("Sim", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                    sendWhatsAppMessage("5541936182921", "Barber Shop Line\n\nOlá, estou utilizando o app e tenho a seguinte dúvida:\n");

                }
            });
            builder.setNegativeButton("Não", null);
            builder.create();
            builder.show();

        });

        reportar.setOnClickListener(View->{

            androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
            builder.setTitle("Atenção");
            builder.setMessage("Você será redirecionado para o aplicativo Whatsapp para reportar o problema e receber suporte, você deseja continuar?");
            builder.setPositiveButton("Sim", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                    sendWhatsAppMessage("5541936182921", "Barber Shop Line\n\nOlá, estou utilizando o app e encontrei o seguinte problema:\n");

                }
            });
            builder.setNegativeButton("Não", null);
            builder.create();
            builder.show();

        });

        checkForAppUpdate();

        //share = findViewById(R.id.share);
        //share.setOnClickListener(this::shareApp);

        share = findViewById(R.id.share);
        /*exit.setOnClickListener(View -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivityClient.this);
            builder.setTitle("Atenção");
            builder.setMessage("Ao sair da sua conta, você terá que realizar login novamente. Você realmente de seja sair?");
            builder.setPositiveButton("Sair", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    SharedPreferences s = getSharedPreferences("INFO", Context.MODE_PRIVATE);
                    SharedPreferences.Editor e = s.edit();
                    e.clear();
                    e.apply();
                    startActivity(new Intent(getApplicationContext(), Login.class));
                    finishAffinity();
                }
            });
            builder.setNegativeButton("Cancelar", null);
            builder.create().show();
        });*/

        share.setOnClickListener(View->{
            shareApp(View);
        });

        greeting = findViewById(R.id.greeting);
        greeting.setText("Olá, " + getSharedPreferences("INFO", MODE_PRIVATE).getString("name", ""));
        barbershopId = findViewById(R.id.id_barbershop_client_edtx);
        search = findViewById(R.id.search_barbershop_client);
        loading = findViewById(R.id.loading);

        search.setOnClickListener(View -> {
            if(barbershopId.getText().toString().isEmpty()){

                Toast.makeText(this, "Preencha o ID da barbearia", Toast.LENGTH_SHORT).show();

            }else{

                loading.setVisibility(View.VISIBLE);
                barbershopId.setEnabled(false);
                search.setEnabled(false);

                Query q = FirebaseDatabase.getInstance().getReference("Users").child("Barber").orderByKey();
                q.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        boolean exists = false;

                        for (DataSnapshot ds : snapshot.getChildren()) {

                            for (DataSnapshot ids : ds.getChildren()) {

                                if (ids.getKey().toString().equals(barbershopId.getText().toString())) {
                                    exists = true;
                                    if (ids.child("open").getValue(Boolean.class)) {

                                        loading.setVisibility(View.GONE);
                                        barbershopId.setEnabled(true);
                                        search.setEnabled(true);


                                        BarberShopDialogModel s = new BarberShopDialogModel();

                                        s.setAddress(ids.child("address").getValue(String.class));
                                        s.setDesc(ids.child("barbershopDescription").getValue(String.class));
                                        s.setName(ids.child("barbershopName").getValue(String.class));
                                        s.setCount(ids.child("queueCount").getValue(Integer.class));
                                        s.setPid(ds.getKey().toString());
                                        s.setId(ids.getKey().toString());

                                        showBottomDialog(s);

                                        break;

                                    } else {

                                        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivityClient.this);
                                        builder.setTitle("Atenção!");
                                        builder.setMessage("Esta barbearia está inativa no momento. Tente novamente mais tarde!");
                                        builder.setPositiveButton("OK", null);
                                        builder.setCancelable(false);
                                        builder.create().show();
                                        search.setEnabled(true);
                                        loading.setVisibility(android.view.View.GONE);
                                        barbershopId.setEnabled(true);

                                    }
                                }
                            }
                        }

                        if (!exists) {

                            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivityClient.this);
                            builder.setTitle("Atenção!");
                            builder.setMessage("Não foi possível encontrar esta barbearia com o ID " + barbershopId.getText().toString());
                            builder.setPositiveButton("OK", null);
                            builder.setCancelable(false);
                            builder.create().show();
                            search.setEnabled(true);
                            loading.setVisibility(android.view.View.GONE);
                            barbershopId.setEnabled(true);

                        }

                    }


                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }

                });

            }
        });
    }

    private void shareApp(View view) {

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "Baixe já Barber Shop Line na Play Store!");
        intent.putExtra(Intent.EXTRA_TEXT, "Olá, este aplicativo GRÁTIS possui ferramentas para ajudar a organizar a sua fila de espera! Clique no link abaixo e instale pela Play Store agora!\nhttps://play.google.com/store/apps/details?id=com.at.barbershop");
        startActivity(Intent.createChooser(intent, "Compartilhar usando..."));

    }

    private void checkForAppUpdate() {
        AppUpdateManagerFactory.create(this).getAppUpdateInfo().addOnSuccessListener(new OnSuccessListener<AppUpdateInfo>() {
            @Override
            public void onSuccess(AppUpdateInfo appUpdateInfo) {
                handleAppUpdateInfo(appUpdateInfo);
            }
        });


    }

    private void showBottomDialog(BarberShopDialogModel s) {

        DialogBarbershopClient dialogBarbershopClient = new DialogBarbershopClient(s);
        dialogBarbershopClient.show(getSupportFragmentManager(), "");

    }

    private void handleAppUpdateInfo(AppUpdateInfo appUpdateInfo) {
        if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
            showUpdateDialog();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkForAppUpdate();
    }


    private void sendWhatsAppMessage(String phoneNumber, String message) {
        String url = "https://api.whatsapp.com/send?phone=" + phoneNumber + "&text=" + Uri.encode(message);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse(url));
        startActivity(intent);
    }

    private void showUpdateDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setMessage("Nova versão disponível! Atualize para continuar utilizando o aplicativo.");
        builder.setTitle("Novidades");
        builder.setCancelable(false);
        builder.setPositiveButton("Atualizar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                openPlayStore();
            }
        });
        builder.create().show();
    }

    private void openPlayStore() {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.at.barbershop&hl=pt_BR")));
    }

}