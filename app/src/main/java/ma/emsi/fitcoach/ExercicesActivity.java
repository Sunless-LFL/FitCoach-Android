/*
* Projet : FitCoach
* Fichier : ExercicesActivity.java
* Description : Liste modifiable des exercices, PopupMenu et cycle de vie
* Responsable(s) :
* - Moussaid Sara
* - Benchagra Iyad
*/
package ma.emsi.fitcoach;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;

public class ExercicesActivity extends BaseActivity {

    private static final String TAG = "FitCoachLifecycle";
    private static final int METER_SCALE = 100; // progression fluide de la barre

    private DemoData.Session session;
    private DemoData.Record record;
    private int profileId;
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
        profileId = getIntent().getIntExtra(PROFIL_ID, -1);
        DemoData.Program program = database().getProgramme(pid);
        session = database().getSession(sid);
        if (program == null || session == null) {
            finish();
            return;
        }
        paintHeader(program.goal, savedInstanceState == null);

        // Exercices déjà réalisés, relus dans la base
        record = database().getProgress(profileId, session.id);

        // Restauration de la sélection après rotation
        if (savedInstanceState != null) {
            selected = savedInstanceState.getInt("selected", -1);
        }

        // En-tête : séance, durée, nombre d'exercices et de séries
        ((TextView) findViewById(R.id.session_label)).setText(
                getString(R.string.session_badge, session.position, getString(session.difficultyLabel())));
        ((TextView) findViewById(R.id.summary)).setText(extra(SEANCE));
        ((TextView) findViewById(R.id.stat_time)).setText(getString(R.string.stat_minutes, session.minutes()));
        ((TextView) findViewById(R.id.stat_count)).setText(String.valueOf(session.exercises.length));
        ((TextView) findViewById(R.id.stat_sets)).setText(String.valueOf(session.totalSets()));

        // Liste à choix unique alimentée par un ArrayAdapter
        ListView list = findViewById(R.id.list);
        adapter = new WorkoutAdapter(this, R.layout.row_exercise, labels);
        list.setAdapter(adapter);
        refresh(false);

        // Clic court : sélectionne l'exercice et inverse son état réalisé / à faire
        list.setOnItemClickListener((parent, view, pos, id) -> {
            selected = pos;
            boolean nowDone = !record.done.contains(session.exercises[pos].id);
            markDone(session.exercises[pos], nowDone);
            refresh(true);
            pop(view.findViewById(R.id.row_end));
            if (nowDone && record.done.size() == session.exercises.length) {
                Toast.makeText(this, R.string.session_complete, Toast.LENGTH_SHORT).show();
            }
        });

        // Appui long : sélectionne l'exercice et ouvre le PopupMenu
        list.setOnItemLongClickListener((parent, view, pos, id) -> {
            selected = pos;
            refresh(false);
            showActions(view);
            return true;
        });

        findViewById(R.id.actions).setOnClickListener(this::showActions);
        findViewById(R.id.follow).setOnClickListener(v -> startActivity(next(SuiviActivity.class)));
    }

    // Enregistre l'état d'un exercice dans la base, puis relit le suivi
    private void markDone(DemoData.Move move, boolean done) {
        database().setExerciseDone(profileId, session.id, move.id, done);
        record = database().getProgress(profileId, session.id);
    }

    // Petite animation de rebond sur l'indicateur coché
    private static void pop(View v) {
        if (v == null) {
            return;
        }
        v.setScaleX(0.6f);
        v.setScaleY(0.6f);
        v.animate().scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(new OvershootInterpolator(3f)).start();
    }

    // Reconstruit les cartes, la sélection et le compteur, puis notifie l'adaptateur
    private void refresh(boolean animateMeter) {
        if (adapter == null) {
            return;
        }
        labels.clear();
        for (int i = 0; i < session.exercises.length; i++) {
            DemoData.Move move = session.exercises[i];
            boolean done = record.done.contains(move.id);
            String meta = getString(R.string.move_meta, i + 1, getString(move.typeLabel()),
                    getString(done ? R.string.move_state_done : R.string.move_state_todo));
            WorkoutAdapter.Row row = new WorkoutAdapter.Row(move.name, meta, move.cue,
                    WorkoutAdapter.iconForType(move.type), WorkoutAdapter.colorForType(this, move.type));
            row.dose = move.dose(this);
            row.chips(move.restLabel(this), getString(R.string.duration_chip, move.minutes()));
            row.end = done ? R.drawable.ic_check_circle : R.drawable.ic_empty_circle;
            labels.add(row);
        }
        adapter.notifyDataSetChanged();

        ListView list = findViewById(R.id.list);
        list.clearChoices();
        if (selected >= 0 && selected < session.exercises.length) {
            list.setItemChecked(selected, true);
        }

        int total = session.exercises.length;
        int done = record.done.size();
        ProgressBar meter = findViewById(R.id.meter);
        meter.setMax(total * METER_SCALE);
        if (animateMeter) {
            ObjectAnimator anim = ObjectAnimator.ofInt(meter, "progress", done * METER_SCALE);
            anim.setDuration(350);
            anim.setInterpolator(new DecelerateInterpolator());
            anim.start();
        } else {
            meter.setProgress(done * METER_SCALE);
        }
        TextView progress = findViewById(R.id.progress);
        progress.setText(getString(R.string.exercise_progress, done, total));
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
                            database().resetExercises(profileId, session.id);
                            record = database().getProgress(profileId, session.id);
                            refresh(true);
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
                markDone(session.exercises[selected], true);
            } else if (id == R.id.action_todo) {
                markDone(session.exercises[selected], false);
            } else if (id == R.id.action_details) {
                // Fiche technique : consigne, prescription complète et conseil du coach
                DemoData.Move move = session.exercises[selected];
                new AlertDialog.Builder(this)
                        .setTitle(move.name)
                        .setMessage(getString(R.string.details_cue, move.cue,
                                move.prescription(this), getString(move.tip())))
                        .setPositiveButton(R.string.ok, null)
                        .show();
            } else {
                return false;
            }
            refresh(true);
            return true;
        });
        popup.show();
    }

    // Sauvegarde de la sélection avant la recréation de l'activité (rotation)
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("selected", selected);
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
        refresh(false);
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
