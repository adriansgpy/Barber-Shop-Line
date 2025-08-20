package com.at.barbershop.Adapters;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.DialogInterface;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;

import com.at.barbershop.Dialog.DialogSettingClientTimer;
import com.at.barbershop.Models.ItemBarberVQ;
import com.at.barbershop.R;
import com.at.barbershop.VH.BarberViewQueueVH;
import com.ebanx.swipebtn.OnStateChangeListener;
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
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class BarberViewQueueAdapter extends RecyclerView.Adapter<BarberViewQueueVH> implements DialogSettingClientTimer.onTimerSetted {

    private final String[] statuses = {
            "Em espera",
            "Check-in",
            "Em atendimento"
    };

    DialogSettingClientTimer dialog;

    Context c;
    FragmentManager fm;
    ArrayList<ItemBarberVQ> items;
    ArrayList<ItemBarberVQ> gen;
    int lastQNumber;

    public BarberViewQueueAdapter(Context c, ArrayList<ItemBarberVQ> items, FragmentManager fm, int lastQNumber, ArrayList<ItemBarberVQ> gen) {
        this.c = c;
        this.lastQNumber = lastQNumber;
        this.fm = fm;
        this.gen= gen;
        this.items = items;
    }

    private onTimerSettedAdapter listener;
    private onWarnClosed listenerW;

    public interface onWarnClosed {
        void onWarnClosed();
    }

    public void setOnWarnedClosedListener(onWarnClosed listener) {
        this.listenerW = listener;
    }

    public void setOnTimerSettedListener(BarberViewQueueAdapter.onTimerSettedAdapter listener) {
        this.listener = listener;
    }


    public interface onTimerSettedAdapter {
        void onTimerSet();
    }

    @NonNull @Override
    public BarberViewQueueVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new BarberViewQueueVH(LayoutInflater.from(c).inflate(R.layout.barber_view_queue_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull BarberViewQueueVH holder, int position) {
        ItemBarberVQ item = items.get(holder.getAdapterPosition());

        holder.number.setText(item.getNumber());
        holder.status.setText(item.getStatus());
        holder.timer.setText(item.getTimer());

        if(item.getName() != null && !item.getName().isEmpty()){
            holder.sl.setVisibility(View.VISIBLE);
            holder.nameStaticClient.setText(item.getName());
        }else{
            holder.sl.setVisibility(View.GONE);
            holder.nameStaticClient.setVisibility(View.GONE);
        }



        final boolean[] alertShown = {false};
        boolean podeAtender = true;

        Log.d("teste", gen.get(position).getNumber());

        for (int i = 0; i < position; i++) {
            ItemBarberVQ cliente = gen.get(i);
            String status = cliente.getStatus().trim().toLowerCase();

            if (!status.equals("em atendimento")) {
                podeAtender = false;
                Log.d("teste", "status: " + status);
                break;
            }
        }

        holder.skp.setVisibility(podeAtender ? View.VISIBLE : View.INVISIBLE);

        if(holder.status.getText().toString().equals("Aguardando check-in")){
            holder.skp.setVisibility(View.VISIBLE);
        }


        holder.skp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertShown[0] = false;
                String pushID = c.getSharedPreferences("INFO", MODE_PRIVATE).getString("pushId", "");
                String userID = c.getSharedPreferences("INFO", MODE_PRIVATE).getString("id", "");

                final Query[] q = {FirebaseDatabase.getInstance().getReference("Users").child("Barber")
                        .child(pushID)
                        .child(userID)
                        .child("queue").orderByKey()};
                q[0].addListenerForSingleValueEvent(new ValueEventListener() {

                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            Date currentDate = new Date();
                            String qCheckinNumber = "";
                            boolean haveCkeckin = false;
                            for (DataSnapshot ds : snapshot.getChildren()) {
                                String status = ds.child("status").getValue(String.class);
                                String checkInTimeStr = ds.child("ckt").getValue(String.class);

                                if ("Aguardando check-in".equals(status) && checkInTimeStr != null) {

                                    try {
                                        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                                        Date checkInTime = sdf.parse(checkInTimeStr);

                                        if (checkInTime != null && checkInTime.before(currentDate)) {
                                            qCheckinNumber = ds.child("number").getValue(String.class);
                                            haveCkeckin = true;
                                            break;
                                        }
                                    } catch (ParseException e) {
                                        e.printStackTrace(); // Trate a exceção de parsing
                                    }
                                }
                            }


                            if(haveCkeckin){

                                if(holder.number.getText().toString().equals(qCheckinNumber)){

                                    q[0] = FirebaseDatabase.getInstance().getReference("Users").child("Barber")
                                            .child(pushID)
                                            .child(userID)
                                            .child("queue").orderByKey();
                                    q[0].addListenerForSingleValueEvent(new ValueEventListener() {
                                        @Override
                                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                                            if (snapshot.exists()) {
                                                for (DataSnapshot ds : snapshot.getChildren()) {
                                                    if (ds.child("status").getValue(String.class).equals("Em atendimento")) {


                                                    }
                                                }
                                            }
                                        }

                                        @Override
                                        public void onCancelled(@NonNull DatabaseError error) {

                                        }
                                    });

                                    int currentIndex = getStatusIndex(item.getStatus());

                                    if (item.getStatus().equals("Aguardando check-in")) {

                                        currentIndex = 0;

                                        String newStatus = statuses[currentIndex + 1];
                                        item.setStatus(newStatus);
                                        holder.status.setText(newStatus);

                                        FirebaseDatabase.getInstance().getReference("Users")
                                                .child("Barber")
                                                .child(pushID)
                                                .child(userID)
                                                .child("queue")
                                                .child(item.getNumber())
                                                .child("status").setValue(newStatus);

                                    } else {

                                        if (currentIndex != -1 && currentIndex < statuses.length - 1) {

                                            if (item.getStatus().equals("Em atendimento") || item.getStatus().equals("Check-in")) {


                                                q[0] = FirebaseDatabase.getInstance().getReference("Users")
                                                        .child("Barber")
                                                        .child(pushID)
                                                        .child(userID)
                                                        .child("queue")
                                                        .child(item.getNumber());

                                                int finalCurrentIndex = currentIndex;
                                                q[0].addListenerForSingleValueEvent(new ValueEventListener() {
                                                    @Override
                                                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                                                        if (!Objects.equals(snapshot.child("timer").getValue(String.class), "---")) {

                                                            String newStatus = statuses[finalCurrentIndex + 1];
                                                            item.setStatus(newStatus);
                                                            holder.status.setText(newStatus);

                                                            String pushID = c.getSharedPreferences("INFO", MODE_PRIVATE).getString("pushId", "");
                                                            String userID = c.getSharedPreferences("INFO", MODE_PRIVATE).getString("id", "");
                                                            FirebaseDatabase.getInstance().getReference("Users")
                                                                    .child("Barber")
                                                                    .child(pushID)
                                                                    .child(userID)
                                                                    .child("queue")
                                                                    .child(item.getNumber())
                                                                    .child("status").setValue(newStatus);

                                                        } else {
                                                            dialog = new DialogSettingClientTimer(item);
                                                            dialog.setOnTimerSettedListener(BarberViewQueueAdapter.this);
                                                            dialog.setCancelable(false);
                                                            dialog.show(((AppCompatActivity) c).getSupportFragmentManager(), "");

                                                        }

                                                    }

                                                    @Override
                                                    public void onCancelled(@NonNull DatabaseError error) {

                                                    }
                                                });

                                            } else if (item.getStatus().equals("Conclusão")) {

                                                finalizeService(item);

                                            } else {
                                                String newStatus = statuses[currentIndex + 1];
                                                item.setStatus(newStatus);
                                                holder.status.setText(newStatus);

                                                FirebaseDatabase.getInstance().getReference("Users")
                                                        .child("Barber")
                                                        .child(pushID)
                                                        .child(userID)
                                                        .child("queue")
                                                        .child(item.getNumber())
                                                        .child("status").setValue(newStatus);
                                            }


                                        } else {

                                            if (item.getStatus().equals("Em atendimento")) {


                                                q[0] = FirebaseDatabase.getInstance().getReference("Users")
                                                        .child("Barber")
                                                        .child(pushID)
                                                        .child(userID)
                                                        .child("queue")
                                                        .child(item.getNumber());

                                                int finalCurrentIndex = currentIndex;
                                                q[0].addListenerForSingleValueEvent(new ValueEventListener() {
                                                    @Override
                                                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                                                        if (!Objects.equals(snapshot.child("timer").getValue(String.class), "---")) {

                                                            String newStatus = statuses[finalCurrentIndex + 1];
                                                            item.setStatus(newStatus);
                                                            holder.status.setText(newStatus);

                                                            String pushID = c.getSharedPreferences("INFO", MODE_PRIVATE).getString("pushId", "");
                                                            String userID = c.getSharedPreferences("INFO", MODE_PRIVATE).getString("id", "");
                                                            FirebaseDatabase.getInstance().getReference("Users")
                                                                    .child("Barber")
                                                                    .child(pushID)
                                                                    .child(userID)
                                                                    .child("queue")
                                                                    .child(item.getNumber())
                                                                    .child("status").setValue(newStatus);

                                                        } else {
                                                            dialog = new DialogSettingClientTimer(item);
                                                            dialog.setOnTimerSettedListener(BarberViewQueueAdapter.this);
                                                            dialog.setCancelable(false);
                                                            dialog.show(((AppCompatActivity) c).getSupportFragmentManager(), "");

                                                        }

                                                    }

                                                    @Override
                                                    public void onCancelled(@NonNull DatabaseError error) {

                                                    }
                                                });

                                            } else if (item.getStatus().equals("Conclusão")) {

                                                finalizeService(item);

                                            }
                                        }
                                    }

                                }else{
                                    if(!alertShown[0]){
                                        AlertDialog.Builder builder = new AlertDialog.Builder(c);
                                        builder.setTitle("Atenção");
                                        builder.setMessage("Existem clientes que estão com o prazo de check-in expirado. Para continuar, retire-os da fila ou confirme o seu checkin.");
                                        builder.setPositiveButton("OK", (dialog, which) -> {
                                            alertShown[0] = true;
                                            dialog.dismiss();
                                            if(listenerW != null){
                                                listenerW.onWarnClosed();
                                            }
                                        });
                                        builder.setCancelable(false);
                                        builder.create().show();
                                        alertShown[0] = true;
                                    }
                                }
                            }else{

                                q[0] = FirebaseDatabase.getInstance().getReference("Users").child("Barber")
                                        .child(pushID)
                                        .child(userID)
                                        .child("queue").orderByKey();
                                q[0].addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                                        if (snapshot.exists()) {
                                            for (DataSnapshot ds : snapshot.getChildren()) {
                                                if (ds.child("status").getValue(String.class).equals("Em atendimento")) {


                                                }
                                            }
                                        }
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {

                                    }
                                });

                                int currentIndex = getStatusIndex(item.getStatus());

                                if (item.getStatus().equals("Aguardando check-in")) {

                                    currentIndex = 0;

                                    String newStatus = statuses[currentIndex + 1];
                                    item.setStatus(newStatus);
                                    holder.status.setText(newStatus);

                                    FirebaseDatabase.getInstance().getReference("Users")
                                            .child("Barber")
                                            .child(pushID)
                                            .child(userID)
                                            .child("queue")
                                            .child(item.getNumber())
                                            .child("status").setValue(newStatus);

                                } else {

                                    if (currentIndex != -1 && currentIndex < statuses.length - 1) {

                                        if (item.getStatus().equals("Em atendimento") || item.getStatus().equals("Check-in")) {


                                            q[0] = FirebaseDatabase.getInstance().getReference("Users")
                                                    .child("Barber")
                                                    .child(pushID)
                                                    .child(userID)
                                                    .child("queue")
                                                    .child(item.getNumber());

                                            int finalCurrentIndex = currentIndex;
                                            q[0].addListenerForSingleValueEvent(new ValueEventListener() {
                                                @Override
                                                public void onDataChange(@NonNull DataSnapshot snapshot) {

                                                    if (!Objects.equals(snapshot.child("timer").getValue(String.class), "---")) {

                                                        String newStatus = statuses[finalCurrentIndex + 1];
                                                        item.setStatus(newStatus);
                                                        holder.status.setText(newStatus);

                                                        String pushID = c.getSharedPreferences("INFO", MODE_PRIVATE).getString("pushId", "");
                                                        String userID = c.getSharedPreferences("INFO", MODE_PRIVATE).getString("id", "");
                                                        FirebaseDatabase.getInstance().getReference("Users")
                                                                .child("Barber")
                                                                .child(pushID)
                                                                .child(userID)
                                                                .child("queue")
                                                                .child(item.getNumber())
                                                                .child("status").setValue(newStatus);

                                                    } else {
                                                        dialog = new DialogSettingClientTimer(item);
                                                        dialog.setOnTimerSettedListener(BarberViewQueueAdapter.this);
                                                        dialog.setCancelable(false);
                                                        dialog.show(((AppCompatActivity) c).getSupportFragmentManager(), "");

                                                    }

                                                }

                                                @Override
                                                public void onCancelled(@NonNull DatabaseError error) {

                                                }
                                            });

                                        } else if (item.getStatus().equals("Conclusão")) {

                                            finalizeService(item);

                                        } else {
                                            String newStatus = statuses[currentIndex + 1];
                                            item.setStatus(newStatus);
                                            holder.status.setText(newStatus);

                                            FirebaseDatabase.getInstance().getReference("Users")
                                                    .child("Barber")
                                                    .child(pushID)
                                                    .child(userID)
                                                    .child("queue")
                                                    .child(item.getNumber())
                                                    .child("status").setValue(newStatus);
                                        }


                                    } else {

                                        if(item.getStatus().equals("Em atendimento")){

                                            AlertDialog.Builder builder = new AlertDialog.Builder(c);
                                            builder.setTitle("Atenção");
                                            builder.setMessage("Você deseja encerrar o atendimento do cliente?");
                                            builder.setPositiveButton("Sim", (dialog, which) -> {
                                                dialog.dismiss();
                                                finalizeService(item);
                                            });
                                            builder.setNegativeButton("Não", (dialog, which) -> dialog.dismiss());
                                            builder.setCancelable(false);
                                            builder.create().show();

                                        }

                                       /* if (item.getStatus().equals("Em atendimento")) {

                                           q[0] = FirebaseDatabase.getInstance().getReference("Users")
                                                    .child("Barber")
                                                    .child(pushID)
                                                    .child(userID)
                                                    .child("queue")
                                                    .child(item.getNumber());

                                            int finalCurrentIndex = currentIndex;
                                            q[0].addListenerForSingleValueEvent(new ValueEventListener() {
                                                @Override
                                                public void onDataChange(@NonNull DataSnapshot snapshot) {

                                                    if (!Objects.equals(snapshot.child("timer").getValue(String.class), "---")) {

                                                        String newStatus = statuses[finalCurrentIndex + 1];
                                                        item.setStatus(newStatus);
                                                        holder.status.setText(newStatus);

                                                        String pushID = c.getSharedPreferences("INFO", MODE_PRIVATE).getString("pushId", "");
                                                        String userID = c.getSharedPreferences("INFO", MODE_PRIVATE).getString("id", "");
                                                        FirebaseDatabase.getInstance().getReference("Users")
                                                                .child("Barber")
                                                                .child(pushID)
                                                                .child(userID)
                                                                .child("queue")
                                                                .child(item.getNumber())
                                                                .child("status").setValue(newStatus);

                                                    } else {
                                                        dialog = new DialogSettingClientTimer(item);
                                                        dialog.setOnTimerSettedListener(BarberViewQueueAdapter.this);
                                                        dialog.setCancelable(false);
                                                        dialog.show(((AppCompatActivity) c).getSupportFragmentManager(), "");

                                                    }

                                                }

                                                @Override
                                                public void onCancelled(@NonNull DatabaseError error) {

                                                }
                                            });

                                        } else if (item.getStatus().equals("Em atendimento")) {

                                        }*/
                                    }
                                }

                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Trate o erro se necessário
                    }
                });
            }
        });

        holder.remove_client.setOnClickListener(View -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(c);
            builder.setTitle("Atenção");
            builder.setMessage("Deseja realmente remover o cliente da fila?");
            builder.setPositiveButton("Sim", (dialog, which) -> finalizeService(item));
            builder.setNegativeButton("Cancelar", null);
            builder.setCancelable(false);
            builder.create().show();
        });

        if (item.getStatus().equals("Em espera")) {
            holder.rl.setBackgroundColor(c.getResources().getColor(R.color.white));
            holder.timer.setVisibility(View.GONE);
        } else if (item.getStatus().equals("Check-in")) {
            holder.rl.setBackgroundColor(c.getResources().getColor(R.color.white));
            holder.timer.setVisibility(View.GONE);
        } else if (item.getStatus().equals("Aguardando check-in")) {
            holder.rl.setBackgroundColor(c.getResources().getColor(R.color.orange));
            holder.remove_client.setVisibility(View.VISIBLE);
            holder.timer.setVisibility(View.VISIBLE);
            startCheckinTimer(holder, item, item.getCkt());
        } else if (item.getStatus().equals("Em atendimento")) {
            holder.rl.setBackgroundColor(c.getResources().getColor(R.color.blue));
            holder.remove_client.setVisibility(View.GONE);
            holder.timer.setVisibility(View.VISIBLE);
            startTimer(holder, item.getTimer(), item);
        } else if (item.getStatus().equals("Pagamento") || item.getStatus().equals("Conclusão")) {
            holder.timer.setVisibility(View.GONE);
            holder.rl.setBackgroundColor(c.getResources().getColor(R.color.green));
        }

        holder.loading.setVisibility(View.GONE);

    }

    private boolean isCheckinExpired(String checkinTimeStr) {
        if (checkinTimeStr == null) return false;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            Date checkinTime = sdf.parse(checkinTimeStr);
            return checkinTime != null && checkinTime.before(new Date());
        } catch (ParseException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void startTimer(BarberViewQueueVH holder, String timerValue, ItemBarberVQ item) {
        if (item.isTimerRunning()) {
            return;
        }

        String[] parts = timerValue.split(" ");
        if (parts.length != 2) {
            holder.timer.setText("Formato de tempo inválido");
            return;
        }

        String datePart = parts[0];
        String timePart = parts[1];

        if (timePart.split(":").length == 1) {
            timePart += ":00";
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        Date targetDateTime;

        try {
            targetDateTime = sdf.parse(datePart + " " + timePart);
        } catch (ParseException e) {
            holder.timer.setText("Formato inválido");
            return;
        }

        long currentTimeMillis = System.currentTimeMillis();

        if (targetDateTime.getTime() < currentTimeMillis) {
            holder.timer.setText("00:00");
            holder.rl.setBackgroundColor(c.getResources().getColor(R.color.green2));
            return;
        }

        long millis = targetDateTime.getTime() - currentTimeMillis;

        item.setTimerRunning(true);
        holder.loading.setMax(100);
        holder.loading.setVisibility(View.VISIBLE);

        updateProgress(holder, millis, targetDateTime.getTime());

        new CountDownTimer(millis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int secondsRemaining = (int) (millisUntilFinished / 1000);
                int minutesRemaining = secondsRemaining / 60;
                int displayedSeconds = secondsRemaining % 60;

                holder.timer.setText(String.format("%02d:%02d", minutesRemaining, displayedSeconds));
                updateProgress(holder, millisUntilFinished, targetDateTime.getTime());
            }

            @Override
            public void onFinish() {
                holder.timer.setText("00:00");
                item.setTimerRunning(false);
                holder.loading.setProgress(100);
                holder.rl.setBackgroundColor(c.getResources().getColor(R.color.green2));
            }
        }.start();
    }

    private void updateProgress(BarberViewQueueVH holder, long millisRemaining, long targetTime) {
        long totalMillis = targetTime - (targetTime - millisRemaining);
        int progress = (int) (((totalMillis - millisRemaining) * 100) / totalMillis);
        holder.loading.setProgress(progress);
    }


    private void startCheckinTimer(BarberViewQueueVH holder, ItemBarberVQ item, String amt) {
        if (item.isTimerRunning()) {
            return;
        }

        String[] parts = amt.split(" ");
        if (parts.length != 2) {
            holder.timer.setText("Formato inválido");
            return;
        }

        String datePart = parts[0];
        String timePart = parts[1];

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        Date targetDateTime;
        try {
            targetDateTime = sdf.parse(datePart + " " + timePart);
        } catch (ParseException e) {
            holder.timer.setText("Formato inválido");
            return;
        }

        long currentTimeMillis = System.currentTimeMillis();
        if (targetDateTime.getTime() < currentTimeMillis) {
            holder.timer.setText("Fim do prazo");
            holder.rl.setBackgroundColor(c.getResources().getColor(R.color.red_warn));
            holder.status.setText("Aguardando check-in");
            holder.loading.setVisibility(View.GONE);
            holder.remove_client.setVisibility(View.VISIBLE);
            return;
        }

        long millis = targetDateTime.getTime() - currentTimeMillis;
        long totalMillis = targetDateTime.getTime() - (targetDateTime.getTime() - millis);

        item.setTimerRunning(true);
        holder.timer.setVisibility(View.VISIBLE);
        holder.loading.setMax(100);
        holder.loading.setVisibility(View.VISIBLE);

        int initialProgress = (int) (((totalMillis - millis) * 100) / totalMillis);
        holder.loading.setProgress(initialProgress);

        new CountDownTimer(millis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int secondsRemaining = (int) (millisUntilFinished / 1000);
                int minutesRemaining = secondsRemaining / 60;
                int displayedSeconds = secondsRemaining % 60;

                holder.timer.setText(String.format("%02d:%02d", minutesRemaining, displayedSeconds));

                int progress = (int) (((totalMillis - millisUntilFinished) * 100) / totalMillis); // Progresso crescente
                holder.loading.setProgress(progress);
            }

            @Override
            public void onFinish() {
                holder.timer.setText("Fim do prazo");
                item.setTimerRunning(false);
                holder.status.setText("Aguardando check-in");
                holder.loading.setProgress(100);
                holder.loading.setVisibility(View.GONE);
                holder.rl.setBackgroundColor(c.getResources().getColor(R.color.red_warn));
                holder.remove_client.setVisibility(View.VISIBLE);
            }
        }.start();
    }

    private void finalizeService(ItemBarberVQ item) {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        String pushID = c.getSharedPreferences("INFO", MODE_PRIVATE).getString("pushId", "");
        String userID = c.getSharedPreferences("INFO", MODE_PRIVATE).getString("id", "");

        DatabaseReference barberRef = database.getReference("Users").child("Barber")
                .child(pushID).child(userID);

        barberRef.child("queue").child(String.valueOf(item.getNumber())).removeValue().addOnCompleteListener(task -> {
            barberRef.child("queueCount").runTransaction(new Transaction.Handler() {
                @NonNull
                @Override
                public Transaction.Result doTransaction(@NonNull MutableData mutableData) {
                    Long count = mutableData.getValue(Long.class);
                    if (count == null) {
                        return Transaction.success(mutableData);
                    }
                    mutableData.setValue(count - 1);
                    return Transaction.success(mutableData);
                }

                @Override
                public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot currentData) {
                    if (committed) {
                        Toast.makeText(c, "Atendimento finalizado com sucesso!", Toast.LENGTH_SHORT).show();
                    } else {
                        Log.e("Transaction", "Erro ao atualizar a contagem: " + error.getMessage());
                    }
                }
            });
        });
    }

    private int getStatusIndex(String status) {
        for (int i = 0; i < statuses.length; i++) {
            if (statuses[i].equals(status)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @Override
    public void onTimerSet(ItemBarberVQ i, boolean cancelled) {

        if(!cancelled){
            int index = items.indexOf(i);
            items.get(index).setInService(true);

            if (listener != null) {
                listener.onTimerSet();
            }

            dialog.dismiss();
        }else{
            Toast.makeText(c, "else", Toast.LENGTH_SHORT).show();

            Toast.makeText(c, "!=", Toast.LENGTH_SHORT).show();
            listener.onTimerSet();
            dialog.dismiss();
        }


    }


}
