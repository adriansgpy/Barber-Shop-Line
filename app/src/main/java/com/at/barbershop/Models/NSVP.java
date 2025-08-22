package com.at.barbershop.Models;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import androidx.viewpager.widget.ViewPager;

public class NSVP extends ViewPager {

    public NSVP(Context context) {
        super(context);
    }

    public NSVP(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        return false; // Ignora todos os eventos de toque
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        return false; // Ignora o intercepto de eventos
    }
}
