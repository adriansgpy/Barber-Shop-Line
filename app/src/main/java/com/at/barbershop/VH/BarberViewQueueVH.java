package com.at.barbershop.VH;

import android.view.View;
import android.widget.CheckBox;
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

public class BarberViewQueueVH extends RecyclerView.ViewHolder {

    public LinearLayout ll, sl;
    public TextView status;
    public TextView timer;
    public TextView nameStaticClient;
    public TextView me;
    public ImageButton skp;
    public ProgressBar loading;
    public TextView number;
    public RelativeLayout rl;
    public ImageView onOff, notificate, visualized, confirmed, remove_client;

    public BarberViewQueueVH(@NonNull View itemView) {
        super(itemView);

        sl = itemView.findViewById(R.id.static_layout);
        nameStaticClient = itemView.findViewById(R.id.sn);

        skp = itemView.findViewById(R.id.skp);
        loading = itemView.findViewById(R.id.progress);
        rl = itemView.findViewById(R.id.rl);
        me = itemView.findViewById(R.id.me_barberview_q);
        status = itemView.findViewById(R.id.status_barberview_q);
        timer = itemView.findViewById(R.id.timer);
        number = itemView.findViewById(R.id.number_barberview_q);
        remove_client = itemView.findViewById(R.id.remove_client_barberview_q);

        onOff = itemView.findViewById(R.id.on_off);
        notificate = itemView.findViewById(R.id.has_been_notified);
        confirmed = itemView.findViewById(R.id.has_checked);
        visualized = itemView.findViewById(R.id.has_seen_notification);
        ll = itemView.findViewById(R.id.ll);

    }
}
