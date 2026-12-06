/*
* Projet : FitCoach
* Fichier : ProgrammesActivity.java
* Description : Filtrage objectif/niveau et affichage des programmes avec un ArrayAdapter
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
import java.util.List;

public class ProgrammesActivity extends BaseActivity {

    private static final int[] WEEK_TIPS = {R.string.week_0, R.string.week_1, R.string.week_2};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_programmes);
        configure(R.string.title_programmes);
        backButton();
        if (!require(NOM, OBJECTIF, NIVEAU)) {
            return;
        }

        int goal = getIntent().getIntExtra("GOAL_INDEX", -1);
        int level = getIntent().getIntExtra("LEVEL_INDEX", -1);
        paintHeader(goal, savedInstanceState == null);

        // Rappel du profil reçu avec getStringExtra()
        TextView summary = findViewById(R.id.summary);
        summary.setText(getString(R.string.profile_summary, extra(NOM), extra(OBJECTIF), extra(NIVEAU)));

        // Conseil d'organisation de la semaine selon l'objectif
        if (goal >= 0 && goal < WEEK_TIPS.length) {
            ((TextView) findViewById(R.id.tip)).setText(WEEK_TIPS[goal]);
        }

        // Filtrage des programmes selon l'objectif et le niveau choisis
        List<DemoData.Program> result = DemoData.filter(goal, level);
        ArrayList<WorkoutAdapter.Row> labels = new ArrayList<>();
        for (DemoData.Program p : result) {
            WorkoutAdapter.Row row = new WorkoutAdapter.Row(getString(p.name),
                    getString(R.string.plan_meta, extra(NIVEAU)), getString(p.description),
                    WorkoutAdapter.iconForGoal(p.goal), WorkoutAdapter.colorForGoal(this, p.goal));
            labels.add(row.chips(
                    getString(R.string.plan_week, DemoData.time(this, p.minutes() * 60)),
                    getString(R.string.plan_sessions, p.sessions.size())));
        }

        TextView count = findViewById(R.id.count);
        if (result.isEmpty()) {
            count.setText(getString(R.string.no_programs));
        } else {
            count.setText(getString(R.string.program_count, result.size()));
        }

        // Affichage de la liste avec un ArrayAdapter
        ListView list = findViewById(R.id.list);
        list.setAdapter(new WorkoutAdapter(this, labels));

        // Sélection d'un programme : ouverture de ses séances
        list.setOnItemClickListener((parent, view, pos, id) -> {
            DemoData.Program p = result.get(pos);
            Intent i = next(SeancesActivity.class);
            i.putExtra(PROGRAMME, getString(p.name));
            i.putExtra(PID, p.id);
            startActivity(i);
        });

        // Retour au profil pour le modifier
        findViewById(R.id.edit_profile).setOnClickListener(v -> finish());
    }
}
