package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.viewpager.widget.ViewPager;

/**
 * Custom ViewPager that completely disables user touch swiping / dragging.
 * Page transitions can ONLY be triggered programmatically via Next button clicks.
 */
public class Task_NonSwipeableViewPager extends ViewPager {

    private boolean isSwipeEnabled = false;

    public Task_NonSwipeableViewPager(@NonNull Context context) {
        super(context);
    }

    public Task_NonSwipeableViewPager(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        // Never allow touch swipe / drag events to intercept
        return isSwipeEnabled && super.onInterceptTouchEvent(ev);
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        // Never allow touch swipe / drag events to consume
        return isSwipeEnabled && super.onTouchEvent(ev);
    }

    public void setSwipeEnabled(boolean swipeEnabled) {
        this.isSwipeEnabled = swipeEnabled;
    }
}
