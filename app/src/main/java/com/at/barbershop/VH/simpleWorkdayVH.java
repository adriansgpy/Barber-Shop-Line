package com.at.barbershop.VH;

import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.at.barbershop.R;

public class simpleWorkdayVH extends RecyclerView.ViewHolder {

    public TextView op, clo, bt, wd;

    public simpleWorkdayVH(@NonNull View itemView) {
        super(itemView);

        op = itemView.findViewById(R.id.wd_op);
        wd = itemView.findViewById(R.id.wd);
        clo = itemView.findViewById(R.id.wd_clo);
        bt = itemView.findViewById(R.id.wd_bt);

    }
}
