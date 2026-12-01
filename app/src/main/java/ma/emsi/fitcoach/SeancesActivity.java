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
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;

public class SeancesActivity extends BaseActivity {

    private DemoData.Program program;
    private ArrayAdapter<String> adapter;
    private final ArrayList<String> labels = new ArrayList<>();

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
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, labels);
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
            int format = r.validated ? R.string.session_done : R.string.session_todo;
            labels.add(getString(format, getString(program.sessions.get(i).name)));
        }
        adapter.notifyDataSetChanged();
    }
}
