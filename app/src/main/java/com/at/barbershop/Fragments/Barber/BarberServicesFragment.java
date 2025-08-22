package com.at.barbershop.Fragments.Barber;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;

import com.at.barbershop.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link BarberServicesFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class BarberServicesFragment extends Fragment {

    private ProgressBar loading;
    private RecyclerView rv;
    private FloatingActionButton foab;

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";


    public static BarberServicesFragment newInstance(String param1, String param2) {
        BarberServicesFragment fragment = new BarberServicesFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = LayoutInflater.from(requireContext()).inflate(R.layout.fragment_barber_services,container,false);



        return v;
    }
}