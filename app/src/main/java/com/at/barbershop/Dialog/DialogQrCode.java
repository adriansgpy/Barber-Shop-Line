package com.at.barbershop.Dialog;

import static android.content.Context.MODE_PRIVATE;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.at.barbershop.R;

public class DialogQrCode extends DialogFragment {

    private TextView barberId;
    private ImageButton close;

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null) {
            WindowManager.LayoutParams params = getDialog().getWindow().getAttributes();
            params.width = WindowManager.LayoutParams.MATCH_PARENT;
            getDialog().getWindow().setAttributes(params);
        }
    }

    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_qr_code, null);

        barberId = view.findViewById(R.id.barberId);
        close = view.findViewById(R.id.close);
        Toast.makeText(getContext(), ""+getContext().getSharedPreferences("INFO", MODE_PRIVATE).getString("id", ""), Toast.LENGTH_SHORT).show();
        barberId.setText("ID: " + getContext().getSharedPreferences("INFO", MODE_PRIVATE).getString("id", ""));
        close.setOnClickListener(View->{dismiss();});

        return view;
    }
}
