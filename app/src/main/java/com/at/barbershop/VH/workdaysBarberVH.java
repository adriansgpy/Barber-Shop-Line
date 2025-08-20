package com.at.barbershop.VH;

import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.recyclerview.widget.RecyclerView;

import com.at.barbershop.R;

public class workdaysBarberVH extends RecyclerView.ViewHolder {
    public LinearLayout ll, ll_bt;
    public CheckBox box, bt, breaktime;
    public TextView op, clo, st_bt, end_bt;

    public workdaysBarberVH(@NonNull View itemView) {
        super(itemView);

        op = itemView.findViewById(R.id.op);
        clo = itemView.findViewById(R.id.clo);
        st_bt = itemView.findViewById(R.id.start_bt);
        end_bt = itemView.findViewById(R.id.end_bt);
        box = itemView.findViewById(R.id.check_week_day);
        bt = itemView.findViewById(R.id.check_bt);
        ll = itemView.findViewById(R.id.ll);
        ll_bt = itemView.findViewById(R.id.break_time_ll);


    }
}
