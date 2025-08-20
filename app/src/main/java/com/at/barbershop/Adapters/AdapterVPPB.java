package com.at.barbershop.Adapters;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import com.at.barbershop.Fragments.Barber.MainPageBarberFragment;
import com.at.barbershop.Fragments.Barber.ProfileBarberFragment;
import com.at.barbershop.Fragments.Barber.ProfileBarberShopFragment;
import com.at.barbershop.Fragments.Barber.SettingsBarbershopFragment;

public class AdapterVPPB extends FragmentPagerAdapter {
    public AdapterVPPB(FragmentManager fm) {
        super(fm);
    }

    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case 0:
                return new ProfileBarberFragment();
            case 1:
                return new ProfileBarberShopFragment();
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
                return "Meu perfil";
            case 1:
                return "Minha barbearia";
            default:
                return "Meu perfil";
        }
    }
}
// Você será chamado em breve,