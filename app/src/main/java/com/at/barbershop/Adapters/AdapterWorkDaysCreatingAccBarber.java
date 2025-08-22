package com.at.barbershop.Adapters;

import android.app.TimePickerDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.at.barbershop.Models.WorkWeekDay;
import com.at.barbershop.R;
import com.at.barbershop.VH.workdaysBarberVH;

import java.util.ArrayList;
import java.util.Calendar;

public class AdapterWorkDaysCreatingAccBarber extends RecyclerView.Adapter<workdaysBarberVH>{

    public interface OnDaysSetted{
        void setOnDaysSetted(ArrayList<WorkWeekDay> array);
    }



    public void setListener(OnDaysSetted listener){
        this.listener = listener;
    }

    public OnDaysSetted listener;
    private Context c;
    private boolean editable = false;
    private ArrayList<WorkWeekDay> daysOfWeek;

    public AdapterWorkDaysCreatingAccBarber(Context c, ArrayList<WorkWeekDay> daysOfWeek){

        this.c = c;
        this.daysOfWeek = daysOfWeek;

    }

    @NonNull
    @Override
    public workdaysBarberVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(c).inflate(R.layout.workdays_babershop, null);
        return new workdaysBarberVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull workdaysBarberVH holder, int position) {

        holder.bt.setEnabled(editable);
        holder.clo.setEnabled(editable);
        holder.op.setEnabled(editable);

        //holder.box.setEnabled(true);
        //holder.breaktime.setEnabled(true);

        holder.bt.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {

                if(isChecked){
                    holder.ll_bt.setVisibility(View.VISIBLE);
                    daysOfWeek.get(holder.getAdapterPosition()).setBreakTime(true);
                }else{
                    holder.ll_bt.setVisibility(View.GONE);
                    daysOfWeek.get(holder.getAdapterPosition()).setBreakTime(false);
                }

            }
        });



        holder.clo.setOnClickListener(View->{
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timePickerDialog = new TimePickerDialog(c,
                    (view, selectedHour, selectedMinute) -> {
                        holder.clo.setText(String.format("%02d:%02d", selectedHour, selectedMinute));
                        daysOfWeek.get(holder.getAdapterPosition()).setClosing(String.format("%02d:%02d", selectedHour, selectedMinute));
                        if(listener != null){
                            listener.setOnDaysSetted(daysOfWeek);
                        }
                    }, hour, minute, true);

            timePickerDialog.show();

        });

        holder.op.setOnClickListener(View->{

            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);
            TimePickerDialog timePickerDialog = new TimePickerDialog(c,
                    (view, selectedHour, selectedMinute) -> {
                        holder.op.setText(String.format("%02d:%02d", selectedHour, selectedMinute));
                        daysOfWeek.get(holder.getAdapterPosition()).setOpening(String.format("%02d:%02d", selectedHour, selectedMinute));
                        if(listener != null){
                            listener.setOnDaysSetted(daysOfWeek);
                        }
                    }, hour, minute, true);
            timePickerDialog.show();

        });

        holder.st_bt.setOnClickListener(View->{

            Toast.makeText(c, "clicked", Toast.LENGTH_SHORT).show();
            
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timePickerDialog = new TimePickerDialog(c,
                    (view, selectedHour, selectedMinute) -> {
                        holder.st_bt.setText(String.format("%02d:%02d", selectedHour, selectedMinute));
                        daysOfWeek.get(holder.getAdapterPosition()).setSt_bt(String.format("%02d:%02d", selectedHour, selectedMinute));
                        if(listener != null){
                            listener.setOnDaysSetted(daysOfWeek);
                        }
                    }, hour, minute, true);
            timePickerDialog.show();
        });

        holder.end_bt.setOnClickListener(View->{
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timePickerDialog = new TimePickerDialog(c,
                    (view, selectedHour, selectedMinute) -> {
                        holder.end_bt.setText(String.format("%02d:%02d", selectedHour, selectedMinute));
                        daysOfWeek.get(holder.getAdapterPosition()).setEnd_bt(String.format("%02d:%02d", selectedHour, selectedMinute));
                    }, hour, minute, true);

            timePickerDialog.show();

        });

        holder.box.setText(daysOfWeek.get(holder.getAdapterPosition()).getWeekDay());
        holder.box.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if(holder.box.isChecked()){
                holder.ll.setVisibility(View.VISIBLE);
                daysOfWeek.get(holder.getAdapterPosition()).setSelected(true);
            }else{
                holder.ll.setVisibility(View.GONE);
                daysOfWeek.get(holder.getAdapterPosition()).setSelected(false);
            }
        });

        if(daysOfWeek.get(holder.getAdapterPosition()).isSelected()){

            holder.ll.setVisibility(View.VISIBLE);
            daysOfWeek.get(holder.getAdapterPosition()).setSelected(true);
            holder.box.setChecked(true);
            holder.clo.setText(daysOfWeek.get(holder.getAdapterPosition()).getClosing());
            holder.op.setText(daysOfWeek.get(holder.getAdapterPosition()).getOpening());

            if(daysOfWeek.get(holder.getAdapterPosition()).isBreakTime()){

                holder.bt.setChecked(true);
                holder.st_bt.setText(daysOfWeek.get(holder.getAdapterPosition()).getSt_bt());
                holder.end_bt.setText(daysOfWeek.get(holder.getAdapterPosition()).getEnd_bt());

                holder.ll_bt.setVisibility(View.VISIBLE);

            }

        }

    }

    public void enable(boolean enabled){
        editable = enabled;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return daysOfWeek.size();
    }
}
