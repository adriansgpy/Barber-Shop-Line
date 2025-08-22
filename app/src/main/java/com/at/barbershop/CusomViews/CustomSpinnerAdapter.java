package com.at.barbershop.CusomViews;// CustomSpinnerAdapter.java
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.at.barbershop.R;

public class CustomSpinnerAdapter extends ArrayAdapter<String> {

    private final Context context;
    private final String[] values;

    public CustomSpinnerAdapter(Context context, String[] values) {
        super(context, R.layout.spinner_item, values);
        this.context = context;
        this.values = values;
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        return createView(position, convertView, parent);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        return createView(position, convertView, parent);
    }

    private View createView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View rowView = inflater.inflate(R.layout.spinner_item, parent, false);
        TextView textView = rowView.findViewById(R.id.text_status);
        textView.setText(values[position]);
        return rowView;
    }
}
