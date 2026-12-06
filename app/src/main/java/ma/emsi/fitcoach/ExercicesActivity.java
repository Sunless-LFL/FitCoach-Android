/*
* Projet : FitCoach
* Fichier : ExercicesActivity.java
* Description : Liste modifiable des exercices, PopupMenu et cycle de vie
* Responsable(s) :
* - Moussaid Sara
* - Benchagra Iyad
*/
package ma.emsi.fitcoach;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;

public class ExercicesActivity extends BaseActivity {

    private static final String TAG = "FitCoachLifecycle";

    private int goal;
    private DemoData.Session session;
    private DemoData.Record record;
    private WorkoutAdapter adapter;
    private final ArrayList<WorkoutAdapter.Row> labels = new ArrayList<>();
    private int selected = -1; // position de l'exercice sélectionné

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercices);
        configure(R.string.title_exercices);
        backButton();
        if (!require(NOM, PROGRAMME, SEANCE)) {
            return;
        }

        int pid = getIntent().getIntExtra(PID, -1);
        int sid = getIntent().getIntExtra(SID, -1);
        session = DemoData.session(pid, sid);
        if (session == null) {
            finish();
            return;
        }
        goal = DemoData.program(pid).goal;
        record = DemoData.record(extra(NOM), pid, sid);

        // Restauration après rotation : sélection et exercices réalisés
        if (savedInstanceState != null) {
            selected = savedInstanceState.getInt("selected", -1);
            int[] done = savedInstanceState.getIntArray("done");
            if (done != null) {
                record.done.clear();
                for (int n : done) {
                    record.done.add(n);
                }
            }
        }

        TextView summary = findViewById(R.id.summary);
        summary.setText(getString(R.string.exercise_summary, getString(R.string.time_meta, session.minutes, getString(session.difficulty)), extra(SEANCE)));

        // Liste à choix unique alimentée par un ArrayAdapter
        ListView list = findViewById(R.id.list);
        adapter = new WorkoutAdapter(this, labels);
        list.setAdapter(adapter);
        refresh();

        // Clic court : sélectionne l'exercice et inverse son état réalisé / à faire
        list.setOnItemClickListener((parent, view, pos, id) -> {
            selected = pos;
            if (!record.done.add(pos)) {
                record.done.remove(pos);
            }
            refresh();
        });

        // Appui long : sélectionne l'exercice et ouvre le PopupMenu
        list.setOnItemLongClickListener((parent, view, pos, id) -> {
            selected = pos;
            refresh();
            showActions(view);
            return true;
        });

        findViewById(R.id.actions).setOnClickListener(this::showActions);
        findViewById(R.id.follow).setOnClickListener(v -> startActivity(next(SuiviActivity.class)));
    }

    // Reconstruit les libellés, la sélection et le compteur, puis notifie l'adaptateur
    private void refresh() {
        if (adapter == null) {
            return;
        }
        labels.clear();
        for (int i = 0; i < session.exercises.length; i++) {
            DemoData.Move move = session.exercises[i];
            boolean done = record.done.contains(i);
            String meta = getString(R.string.move_meta, getString(move.dose),
                    getString(done ? R.string.move_state_done : R.string.move_state_todo));
            labels.add(new WorkoutAdapter.Row(getString(move.name), meta, getString(move.cue),
                    done ? R.drawable.ic_tick : WorkoutAdapter.iconForGoal(goal)));
        }
        adapter.notifyDataSetChanged();

        ListView list = findViewById(R.id.list);
        list.clearChoices();
        if (selected >= 0 && selected < session.exercises.length) {
            list.setItemChecked(selected, true);
        }

        android.widget.ProgressBar meter = findViewById(R.id.meter);
        meter.setMax(session.exercises.length);
        meter.setProgress(record.done.size());
        TextView progress = findViewById(R.id.progress);
        progress.setText(getString(R.string.exercise_progress, record.done.size(), session.exercises.length));
    }

    // PopupMenu associé au bouton « Actions » ou à une ligne de la liste
    private void showActions(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_exercise, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();

            // Réinitialisation de la séance, confirmée par un AlertDialog
            if (id == R.id.action_reset) {
                new AlertDialog.Builder(this)
                        .setTitle(R.string.reset_exercises)
                        .setMessage(R.string.reset_confirm)
                        .setNegativeButton(R.string.cancel, null)
                        .setPositiveButton(R.string.confirm, (d, w) -> {
                            record.done.clear();
                            refresh();
                        })
                        .show();
                return true;
            }

            // Les autres actions exigent un exercice sélectionné
            if (selected < 0) {
                Toast.makeText(this, R.string.choose_exercise, Toast.LENGTH_SHORT).show();
                return true;
            }

            if (id == R.id.action_done) {
                record.done.add(selected);
            } else if (id == R.id.action_todo) {
                record.done.remove(selected);
            } else if (id == R.id.action_details) {
                DemoData.Move move = session.exercises[selected];
                String cue = getString(move.cue);
                if (goal == 1) cue += "\n\n" + getString(R.string.set_rest);
                new AlertDialog.Builder(this)
                        .setTitle(getString(move.name))
                        .setMessage(getString(R.string.details_cue, getString(move.dose), cue))
                        .setPositiveButton(R.string.ok, null)
                        .show();
            } else {
                return false;
            }
            refresh();
            return true;
        });
        popup.show();
    }

    // Sauvegarde de l'état avant la recréation de l'activité (rotation)
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("selected", selected);
        if (record != null) {
            int[] items = new int[record.done.size()];
            int i = 0;
            for (int n : record.done) {
                items[i++] = n;
            }
            outState.putIntArray("done", items);
        }
    }

    // Méthodes du cycle de vie, tracées dans Logcat avec le tag FitCoachLifecycle
    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "Exercices onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
        Log.d(TAG, "Exercices onResume");
    }

    @Override
    protected void onPause() {
        Log.d(TAG, "Exercices onPause");
        super.onPause();
    }

    @Override
    protected void onStop() {
        Log.d(TAG, "Exercices onStop");
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        Log.d(TAG, "Exercices onDestroy");
        super.onDestroy();
    }
}
