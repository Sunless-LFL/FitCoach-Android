/*
* Projet : FitCoach
* Fichier : WorkoutAdapter.java
* Description : Cartes de programmes, séances et mouvements dans les ListView
* Responsable(s) :
* - Moussaid Sara
* - Benchagra Iyad
*/
package ma.emsi.fitcoach;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import java.util.List;

final class WorkoutAdapter extends ArrayAdapter<WorkoutAdapter.Row> {

    // Contenu d'une carte : textes, pastilles, icône colorée et indicateur de fin de ligne
    static final class Row {
        final String title;
        final String meta;
        final String detail;
        String dose = "";
        String chip1 = "";
        String chip2 = "";
        final int icon;
        final int color;
        int end = R.drawable.ic_chevron;

        Row(String title, String meta, String detail, int icon, int color) {
            this.title = title;
            this.meta = meta;
            this.detail = detail;
            this.icon = icon;
            this.color = color;
        }

        Row chips(String first, String second) {
            chip1 = first;
            chip2 = second;
            return this;
        }
    }

    private final int layout;

    // Cartes de programmes et de séances
    WorkoutAdapter(Context context, List<Row> rows) {
        this(context, R.layout.row_workout, rows);
    }

    // Variante avec une autre disposition (cartes d'exercices)
    WorkoutAdapter(Context context, int layout, List<Row> rows) {
        super(context, layout, rows);
        this.layout = layout;
    }

    // ---------- Couleurs et icônes par objectif ----------
    static int iconForGoal(int goal) {
        if (goal == 1) return R.drawable.ic_strength;
        if (goal == 2) return R.drawable.ic_route;
        return R.drawable.ic_flame;
    }

    static int headerForGoal(int goal) {
        if (goal == 1) return R.drawable.bg_goal_power;
        if (goal == 2) return R.drawable.bg_goal_endurance;
        return R.drawable.bg_goal_burn;
    }

    static int colorForGoal(Context c, int goal) {
        int color = goal == 1 ? R.color.violet : goal == 2 ? R.color.cyan : R.color.orange;
        return ContextCompat.getColor(c, color);
    }

    // ---------- Couleurs et icônes par famille d'exercice ----------
    static int iconForType(int type) {
        switch (type) {
            case DemoData.WARMUP: return R.drawable.ic_flame;
            case DemoData.STRENGTH: return R.drawable.ic_strength;
            case DemoData.CORE: return R.drawable.ic_core;
            case DemoData.MOBILITY: return R.drawable.ic_stretch;
            case DemoData.RUN: return R.drawable.ic_route;
            default: return R.drawable.ic_pulse;
        }
    }

    static int colorForType(Context c, int type) {
        int color;
        switch (type) {
            case DemoData.WARMUP: color = R.color.orange; break;
            case DemoData.STRENGTH: color = R.color.violet; break;
            case DemoData.CORE: color = R.color.blue; break;
            case DemoData.MOBILITY: color = R.color.green; break;
            case DemoData.RUN: color = R.color.cyan; break;
            default: color = R.color.pink; break;
        }
        return ContextCompat.getColor(c, color);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(getContext()).inflate(layout, parent, false);
        }
        Row row = getItem(position);
        if (row == null) {
            return view;
        }

        ((TextView) view.findViewById(R.id.row_title)).setText(row.title);
        TextView meta = view.findViewById(R.id.row_meta);
        meta.setText(row.meta);
        meta.setTextColor(row.color);
        ((TextView) view.findViewById(R.id.row_detail)).setText(row.detail);

        // Pastille ronde teintée avec la couleur de la carte
        ImageView icon = view.findViewById(R.id.row_icon);
        icon.setImageResource(row.icon);
        icon.setBackgroundTintList(ColorStateList.valueOf(row.color));

        bindOptional(view.findViewById(R.id.row_dose), row.dose);
        bindOptional(view.findViewById(R.id.row_chip1), row.chip1);
        bindOptional(view.findViewById(R.id.row_chip2), row.chip2);

        ImageView end = view.findViewById(R.id.row_end);
        if (row.end == 0) {
            end.setVisibility(View.GONE);
        } else {
            end.setVisibility(View.VISIBLE);
            end.setImageResource(row.end);
        }
        return view;
    }

    // Masque une vue facultative lorsque son texte est vide
    private static void bindOptional(View view, String text) {
        if (!(view instanceof TextView)) {
            return;
        }
        TextView tv = (TextView) view;
        tv.setText(text);
        tv.setVisibility(text == null || text.isEmpty() ? View.GONE : View.VISIBLE);
    }
}
