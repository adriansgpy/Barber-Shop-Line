package com.at.barbershop.VH;

import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.at.barbershop.R;

public class LeaveQueueVH extends RecyclerView.ViewHolder {

    public Button delete;
    public TextView number;


    public LeaveQueueVH(@NonNull View itemView) {
        super(itemView);

        delete = itemView.findViewById(R.id.remove);
        number = itemView.findViewById(R.id.id);



    }
}
