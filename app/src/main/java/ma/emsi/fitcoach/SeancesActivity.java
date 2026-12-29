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
import android.widget.ProgressBar;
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
        program = database().getProgramme(getIntent().getIntExtra(PID, -1));
        if (program == null) {
            finish();
            return;
        }
        paintHeader(program.goal, savedInstanceState == null);

        TextView summary = findViewById(R.id.summary);
        summary.setText(getString(R.string.session_summary, extra(PROGRAMME)));
        ((TextView) findViewById(R.id.program_desc)).setText(program.description);

        // La liste est remplie dans onResume() pour être actualisée au retour du suivi
        ListView list = findViewById(R.id.list);
        adapter = new WorkoutAdapter(this, labels);
        list.setAdapter(adapter);

        // Sélection d'une séance : ouverture de ses exercices
        list.setOnItemClickListener((parent, view, pos, id) -> {
            Intent i = next(ExercicesActivity.class);
            i.putExtra(SEANCE, program.sessions.get(pos).name);
            i.putExtra(SID, program.sessions.get(pos).id);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter == null) {
            return;
        }

        // Reconstruction des cartes : coche verte pour une séance validée
        labels.clear();
        int validated = 0;
        for (int i = 0; i < program.sessions.size(); i++) {
            DemoData.Session session = program.sessions.get(i);
            DemoData.Record r = database().getProgress(getIntent().getIntExtra(PROFIL_ID, -1), session.id);
            String meta = r.validated
                    ? getString(R.string.session_badge_done, session.position)
                    : getString(R.string.session_badge, session.position, getString(session.difficultyLabel()));
            int color = r.validated ? getColor(R.color.green) : WorkoutAdapter.colorForGoal(this, program.goal);
            WorkoutAdapter.Row row = new WorkoutAdapter.Row(session.name, meta,
                    session.description,
                    r.validated ? R.drawable.ic_tick : WorkoutAdapter.iconForGoal(program.goal), color);
            labels.add(row.chips(getString(R.string.session_minutes, session.minutes()),
                    getString(R.string.session_moves, session.exercises.length)));
            if (r.validated) {
                validated++;
            }
        }
        adapter.notifyDataSetChanged();

        // Progression de la semaine
        ((TextView) findViewById(R.id.week_progress)).setText(
                getString(R.string.week_progress, validated, program.sessions.size()));
        ProgressBar meter = findViewById(R.id.week_meter);
        meter.setMax(program.sessions.size());
        meter.setProgress(validated);
    }
}
