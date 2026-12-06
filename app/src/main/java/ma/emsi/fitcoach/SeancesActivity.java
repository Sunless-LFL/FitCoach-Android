/*
* Projet : FitCoach
* Fichier : SeancesActivity.java
* Description : Séances du programme et actualisation de leur état de suivi
* Responsable(s) :
* - Moussaid Sara
* - Benchagra Iyad
*/
package ma.emsi.fitcoach;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;

public class SeancesActivity extends BaseActivity {

    private DemoData.Program program;
    private WorkoutAdapter adapter;
    private final ArrayList<WorkoutAdapter.Row> labels = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seances);
        configure(R.string.title_seances);
        backButton();
        if (!require(NOM, PROGRAMME)) {
            return;
        }
        program = DemoData.program(getIntent().getIntExtra(PID, -1));
        if (program == null) {
            finish();
            return;
        }

        TextView summary = findViewById(R.id.summary);
        summary.setText(getString(R.string.session_summary, extra(PROGRAMME)));

        // La liste est remplie dans onResume() pour être actualisée au retour du suivi
        ListView list = findViewById(R.id.list);
        adapter = new WorkoutAdapter(this, labels);
        list.setAdapter(adapter);

        // Sélection d'une séance : ouverture de ses exercices
        list.setOnItemClickListener((parent, view, pos, id) -> {
            Intent i = next(ExercicesActivity.class);
            i.putExtra(SEANCE, getString(program.sessions.get(pos).name));
            i.putExtra(SID, pos);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter == null) {
            return;
        }

        // Reconstruction des libellés : ✓ séance validée, ○ séance à faire
        labels.clear();
        for (int i = 0; i < program.sessions.size(); i++) {
            DemoData.Record r = DemoData.record(extra(NOM), program.id, i);
            DemoData.Session session = program.sessions.get(i);
            String meta = getString(r.validated ? R.string.session_badge_done : R.string.session_badge, i + 1);
            String timing = getString(R.string.work_meta, session.minutes,
                    getString(session.difficulty), session.exercises.length);
            labels.add(new WorkoutAdapter.Row(getString(session.name), meta + " · " + timing,
                    getString(session.description), r.validated ? R.drawable.ic_tick : WorkoutAdapter.iconForGoal(program.goal)));
        }
        adapter.notifyDataSetChanged();
    }
}
