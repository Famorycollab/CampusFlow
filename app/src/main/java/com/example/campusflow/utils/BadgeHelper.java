package com.example.campusflow.utils;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.view.View;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import com.example.campusflow.R;
import com.example.campusflow.model.Ticket;

public class BadgeHelper {
    public enum Tone { SUCCESS, WARNING, DANGER, INFO, NEUTRAL }

    // transforme n'importe quel TextView en pastille colorée
    public static void apply(TextView tv, String text, Tone tone) {
        Context c = tv.getContext();
        int fg, bg;
        switch (tone) {
            case SUCCESS: fg = R.color.green_ok;     bg = R.color.green_soft;  break;
            case WARNING: fg = R.color.orange_warn;  bg = R.color.orange_soft; break;
            case DANGER:  fg = R.color.red_alert;    bg = R.color.red_soft;    break;
            case INFO:    fg = R.color.blue_primary; bg = R.color.blue_soft;   break;
            default:      fg = R.color.text_muted;   bg = R.color.grey_soft;   break;
        }
        float d = c.getResources().getDisplayMetrics().density;
        int padH = (int) (10 * d), padV = (int) (4 * d);

        tv.setText(text);
        tv.setTextSize(12);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setTextColor(ContextCompat.getColor(c, fg));
        tv.setBackgroundResource(R.drawable.bg_badge);
        ViewCompat.setBackgroundTintList(tv, ColorStateList.valueOf(ContextCompat.getColor(c, bg)));
        tv.setPadding(padH, padV, padH, padV);
        tv.setVisibility(View.VISIBLE);
    }

    public static void forTicket(TextView tv, Ticket t) {
        if (Constants.STATUS_WAITING.equals(t.status) && t.confirmDeadline > 0) {
            apply(tv, t.confirmed == 1 ? "Confirmé" : "À confirmer", t.confirmed == 1 ? Tone.SUCCESS : Tone.WARNING);
            return;
        }
        switch (t.status) {
            case Constants.STATUS_DONE:      apply(tv, "Traité", Tone.SUCCESS);   break;
            case Constants.STATUS_CANCELLED: apply(tv, "Annulé", Tone.DANGER);    break;
            case Constants.STATUS_NO_SHOW:   apply(tv, "Absent", Tone.DANGER);    break;
            case Constants.STATUS_HOLD:      apply(tv, "En pause", Tone.WARNING); break;
            case Constants.STATUS_CALLED:    apply(tv, "En cours", Tone.SUCCESS); break;
            default:                         apply(tv, "En attente", Tone.NEUTRAL);
        }
    }
}
