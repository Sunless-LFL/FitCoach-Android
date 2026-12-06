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
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.List;

final class WorkoutAdapter extends ArrayAdapter<WorkoutAdapter.Row> {
    static final class Row {
        final String title;
        final String meta;
        final String detail;
        final int icon;

        Row(String title, String meta, String detail, int icon) {
            this.title = title;
            this.meta = meta;
            this.detail = detail;
            this.icon = icon;
        }
    }

    WorkoutAdapter(Context context, List<Row> rows) {
        super(context, R.layout.row_workout, rows);
    }

    static int iconForGoal(int goal) {
        if (goal == 1) return R.drawable.ic_strength;
        if (goal == 2) return R.drawable.ic_route;
        return R.drawable.ic_pulse;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(getContext()).inflate(R.layout.row_workout, parent, false);
        }
        Row row = getItem(position);
        ((TextView) view.findViewById(R.id.row_title)).setText(row.title);
        ((TextView) view.findViewById(R.id.row_meta)).setText(row.meta);
        ((TextView) view.findViewById(R.id.row_detail)).setText(row.detail);
        ((ImageView) view.findViewById(R.id.row_icon)).setImageResource(row.icon);
        return view;
    }
}
