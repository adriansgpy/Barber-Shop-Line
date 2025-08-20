package com.at.barbershop.Adapters;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import com.at.barbershop.Fragments.Barber.MainPageBarberFragment;
import com.at.barbershop.Fragments.Barber.SettingsBarbershopFragment;

public class AdapterVP extends FragmentPagerAdapter {
    public AdapterVP(FragmentManager fm) {
        super(fm);
    }

    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case 0:
                return new MainPageBarberFragment();
            case 1:
                return new SettingsBarbershopFragment();
            default:
                return null;
        }
    }

    @Override
    public int getCount() {
        return 2; // Número de Fragments
    }

    @Override
    public CharSequence getPageTitle(int position) {
        switch (position) {
            case 0:
                return "Clientes";
            case 1:
                return "Minha barbearia";
            default:
                return "Minha barbearia";
        }
    }
}
