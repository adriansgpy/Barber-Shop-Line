package com.at.barbershop.Fragments.Barber;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageButton;

import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.at.barbershop.Adapters.AdapterVP;
import com.at.barbershop.Adapters.AdapterVPDC;
import com.at.barbershop.Models.BarberShopDialogModel;
import com.at.barbershop.R;
import com.google.android.material.tabs.TabLayout;

public class DialogBarbershopClient extends DialogFragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private TabLayout tabLayout;
    private ViewPager viewPager;


    private BarberShopDialogModel s;
    public DialogBarbershopClient() {}


    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null) {
            WindowManager.LayoutParams params = getDialog().getWindow().getAttributes();
            params.width = WindowManager.LayoutParams.MATCH_PARENT;
            getDialog().getWindow().setAttributes(params);
        }
    }


    public DialogBarbershopClient(BarberShopDialogModel s) {
        this.s = s;
    }



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.dialog_searching_barbershop, container, false);

        tabLayout = v.findViewById(R.id.tabLayoutP);
        viewPager = v.findViewById(R.id.viewPagerP);

        AdapterVPDC adapter = new AdapterVPDC(getChildFragmentManager(), s);
        viewPager.setAdapter(adapter);
        tabLayout.setupWithViewPager(viewPager);

        ImageButton close= v.findViewById(R.id.close);
        close.setOnClickListener(View->{
            dismiss();
        });

        return v;

    }
}