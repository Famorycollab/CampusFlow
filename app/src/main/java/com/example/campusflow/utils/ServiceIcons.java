package com.example.campusflow.utils;

import com.example.campusflow.R;
import java.util.Locale;

public class ServiceIcons {
    public static int forName(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        if (n.contains("scol")) return R.drawable.ic_school;
        if (n.contains("bours")) return R.drawable.ic_wallet;
        if (n.contains("secr")) return R.drawable.ic_person;
        if (n.contains("biblio")) return R.drawable.ic_book;
        if (n.contains("inform")) return R.drawable.ic_computer;
        return R.drawable.ic_list;
    }
}
