package com.at.barbershop.Adapters;

import android.content.Context;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.at.barbershop.Models.ItemBarberVQ;
import com.at.barbershop.R;
import com.at.barbershop.VH.BarberViewQueueVH;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ClientViewQueueAdapter extends RecyclerView.Adapter<BarberViewQueueVH> {

    Context c;
    ArrayList<ItemBarberVQ> items;

    public ClientViewQueueAdapter(Context c, ArrayList<ItemBarberVQ> items){
        this.c = c;
        this.items = items;
    }

    @NonNull
    @Override
    public BarberViewQueueVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new BarberViewQueueVH(LayoutInflater.from(c).inflate(R.layout.barber_view_queue_item, null));
    }

    @Override
    public void onBindViewHolder(@NonNull BarberViewQueueVH holder, int position) {

        ItemBarberVQ item = items.get(holder.getAdapterPosition());
        holder.ll.setVisibility(View.GONE);
        holder.onOff.setVisibility(View.GONE);
        holder.status.setText(items.get(holder.getAdapterPosition()).getStatus());
        holder.timer.setText(items.get(holder.getAdapterPosition()).getTimer());


        if(!holder.timer.getText().toString().equals("---")){
            startTimer(holder, item.getTimer(), item);
            holder.timer.setVisibility(View.VISIBLE);
        }

        holder.remove_client.setVisibility(View.GONE);
        holder.skp.setVisibility(View.GONE);
        if(item.getStatus().equals("Aguardando check-in")){
            holder.status.setText("Aguardando...");
        }else if(item.getStatus().equals("Em atendimento")){
        }else if(item.getStatus().equals("Pagamento")){
            holder.timer.setVisibility(View.GONE);
        }else if(item.getStatus().equals("Conclusão")){
            holder.timer.setVisibility(View.GONE);

        }

        //Deseja encerrar o atendimento do cliente? Sim Não

        if(items.get(holder.getAdapterPosition()).getNumber().equals(c.getSharedPreferences("INFO", Context.MODE_PRIVATE).getString("qNumber", ""))){

            holder.me.setVisibility(View.VISIBLE);

        }

        holder.loading.setVisibility(View.GONE);

    }

    @Override
    public int getItemCount() {
        return items.size();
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
            holder.rl.setBackgroundColor(c.getResources().getColor(R.color.red_warn));
            return;
        }

        long millis = targetDateTime.getTime() - currentTimeMillis;

        item.setTimerRunning(true);
        new CountDownTimer(millis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {

                int secondsRemaining = (int) (millisUntilFinished / 1000);
                int minutesRemaining = secondsRemaining / 60;
                int displayedSeconds = secondsRemaining % 60;


                holder.timer.setText(String.format("%02d:%02d", minutesRemaining, displayedSeconds));

            }

            @Override
            public void onFinish() {
                holder.timer.setText("00:00");
                item.setTimerRunning(false);
                holder.rl.setBackgroundColor(c.getResources().getColor(R.color.green2));
            }
        }.start();
    }


}
