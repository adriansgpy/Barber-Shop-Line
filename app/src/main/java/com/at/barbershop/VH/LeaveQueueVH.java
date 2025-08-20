package com.at.barbershop.VH;

import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.at.barbershop.R;
import com.ebanx.swipebtn.SwipeButton;

public class LeaveQueueVH extends RecyclerView.ViewHolder {

    public Button delete;
    public TextView number;


    public LeaveQueueVH(@NonNull View itemView) {
        super(itemView);

        delete = itemView.findViewById(R.id.remove);
        number = itemView.findViewById(R.id.id);



    }
}
