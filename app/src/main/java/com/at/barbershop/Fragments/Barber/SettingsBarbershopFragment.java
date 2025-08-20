package com.at.barbershop.Fragments.Barber;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.Spinner;

import com.at.barbershop.CusomViews.CustomSpinnerAdapter;
import com.at.barbershop.Dialog.DialogSettingWarn;
import com.at.barbershop.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link SettingsBarbershopFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class SettingsBarbershopFragment extends Fragment {

    private ImageButton services, message, settings;

    public SettingsBarbershopFragment() {

    }

    public static SettingsBarbershopFragment newInstance(String param1, String param2) {
        SettingsBarbershopFragment fragment = new SettingsBarbershopFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }


    @Override public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_settings_barbershop, container, false);

        services = v.findViewById(R.id.services_btn);
        message = v.findViewById(R.id.message_btn);
        settings = v.findViewById(R.id.settings_line_btn);

        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.framelayout, new BarberServicesFragment())
                .commit();

        services.setOnClickListener(View->{
            Fragment selectedFragment = new BarberServicesFragment();
            FragmentTransaction transaction = requireActivity().getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.framelayout, selectedFragment);
            transaction.commit();
        });

        settings.setOnClickListener(View->{
            Fragment selectedFragment = new LineSettingsFragment();
            FragmentTransaction transaction = requireActivity().getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.framelayout, selectedFragment);
            transaction.commit();
        });

        message.setOnClickListener(View->{
            DialogSettingWarn d = new DialogSettingWarn();
            d.show(getChildFragmentManager(), "");
        });

        return v;

    }
}