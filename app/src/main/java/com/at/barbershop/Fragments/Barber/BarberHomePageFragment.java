package com.at.barbershop.Fragments.Barber;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.at.barbershop.Adapters.AdapterVP;
import com.at.barbershop.Models.NSVP;
import com.at.barbershop.R;
import com.google.android.material.tabs.TabLayout;

public class BarberHomePageFragment extends Fragment {

    private TabLayout tabLayout;
    private NSVP viewPager;

    public BarberHomePageFragment() {}

    public static BarberHomePageFragment newInstance(String param1, String param2) {

        BarberHomePageFragment fragment = new BarberHomePageFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_barber_home_page, container, false);

        /*tabLayout = v.findViewById(R.id.tabLayoutP);
        viewPager = v.findViewById(R.id.viewPager);

        AdapterVP adapter = new AdapterVP(getChildFragmentManager());
        viewPager.setAdapter(adapter);
        tabLayout.setupWithViewPager(viewPager);*/

        return v;

    }
}