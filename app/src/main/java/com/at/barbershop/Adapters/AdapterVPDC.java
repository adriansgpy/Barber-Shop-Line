package com.at.barbershop.Adapters;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import com.at.barbershop.Fragments.Barber.GeneralnfosBarbershopClient;
import com.at.barbershop.Fragments.Barber.ScheduleBarbershopDialogClient;
import com.at.barbershop.Models.BarberShopDialogModel;

public class AdapterVPDC extends FragmentPagerAdapter {
    BarberShopDialogModel s;
    public AdapterVPDC(FragmentManager fm, BarberShopDialogModel s) {
        super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        this.s = s;
    }

    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case 0:
                return new GeneralnfosBarbershopClient(s);
            case 1:
                return new ScheduleBarbershopDialogClient(s);
            /*case 2:
                return new GeneralnfosBarbershopClient(s);*/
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
                return "Geral";
            case 1:
                return "Horários";
            /*case 2:
                return "Serviços";*/
            default:
                return "Geral";

        }
    }
}
