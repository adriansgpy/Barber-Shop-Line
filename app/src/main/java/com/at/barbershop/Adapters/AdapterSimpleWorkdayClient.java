package com.at.barbershop.Adapters;

import android.app.TimePickerDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.at.barbershop.Models.SimpleWeekdayModel;
import com.at.barbershop.Models.WorkWeekDay;
import com.at.barbershop.R;
import com.at.barbershop.VH.simpleWorkdayVH;
import com.at.barbershop.VH.workdaysBarberVH;

import java.util.ArrayList;
import java.util.Calendar;

public class AdapterSimpleWorkdayClient extends RecyclerView.Adapter<simpleWorkdayVH>{


    private Context c;
    private ArrayList<SimpleWeekdayModel> daysOfWeek;

    public AdapterSimpleWorkdayClient(Context c, ArrayList<SimpleWeekdayModel> daysOfWeek){

        this.c = c;
        this.daysOfWeek = daysOfWeek;

    }


    @NonNull
    @Override
    public simpleWorkdayVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(c).inflate(R.layout.barbershop_workdays_info_client, null, false);
        return new simpleWorkdayVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull simpleWorkdayVH holder, int position) {

        holder.op.setText("Abertura às " + daysOfWeek.get(holder.getAdapterPosition()).getOp());
        holder.clo.setText("Fechamento às " + daysOfWeek.get(holder.getAdapterPosition()).getClo());

        if(daysOfWeek.get(holder.getAdapterPosition()).getBtend().isEmpty() || daysOfWeek.get(holder.getAdapterPosition()).getBtst().isEmpty()){

            holder.bt.setVisibility(View.GONE);

        }

        holder.bt.setText("Intervalo " + daysOfWeek.get(holder.getAdapterPosition()).getBtst() + " até " +  daysOfWeek.get(holder.getAdapterPosition()).getBtend());
        holder.wd.setText(daysOfWeek.get(holder.getAdapterPosition()).getWd());

    }

    @Override
    public int getItemCount() {
        return daysOfWeek.size();
    }
}
