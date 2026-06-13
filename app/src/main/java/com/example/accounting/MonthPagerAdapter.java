package com.example.accounting;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;

import java.util.List;

public class MonthPagerAdapter extends FragmentStatePagerAdapter {
    private List<String> months;

    public MonthPagerAdapter(@NonNull FragmentManager fm, List<String> months) {
        super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        this.months = months;
    }

    @NonNull
    @Override
    public Fragment getItem(int position) {
        return MonthBillFragment.newInstance(months.get(position));
    }

    @Override
    public int getCount() {
        return months.size();
    }

    @Override
    public CharSequence getPageTitle(int position) {
        return months.get(position);
    }

    public void updateMonths(List<String> newMonths) {
        this.months = newMonths;
        notifyDataSetChanged();
    }

    @Override
    public int getItemPosition(Object object) {
        // 强制重新创建所有Fragment
        return POSITION_NONE;
    }
}
