/*
* Projet : FitCoach
* Fichier : SuiviActivity.java
* Description : Validation de la séance, ressenti et confirmation
* Responsable(s) :
* - Benchagra Iyad
* - Hajmi Aya
*/
package ma.emsi.fitcoach;

import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

public class SuiviActivity extends BaseActivity {

    private DemoData.Record record;
    private CheckBox completed;
    private EditText feeling;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_suivi);
        configure(R.string.title_suivi);
        backButton();
        if (!require(NOM, PROGRAMME, SEANCE)) {
            return;
        }

        int pid = getIntent().getIntExtra(PID, -1);
        int sid = getIntent().getIntExtra(SID, -1);
        DemoData.Session session = DemoData.session(pid, sid);
        if (session == null) {
            finish();
            return;
        }
        paintHeader(DemoData.program(pid).goal, savedInstanceState == null);

        record = DemoData.record(extra(NOM), pid, sid);
        completed = findViewById(R.id.completed);
        feeling = findViewById(R.id.feeling);
        status = findViewById(R.id.validation_status);

        TextView summary = findViewById(R.id.summary);
        summary.setText(getString(R.string.exercise_summary, extra(PROGRAMME), extra(SEANCE)));

        // Bilan chiffré : exercices cochés et durée estimée de la séance
        ((TextView) findViewById(R.id.done_count)).setText(
                getString(R.string.done_ratio, record.done.size(), session.exercises.length));
        ((TextView) findViewById(R.id.done_time)).setText(getString(R.string.stat_minutes, session.minutes()));

        if (savedInstanceState == null) {
            // Premier affichage : reprise du suivi déjà enregistré
            completed.setChecked(record.validated);
            feeling.setText(record.feeling);
        } else {
            // Après rotation : la case et le texte saisi sont restaurés par Android,
            // le suivi enregistré est restauré depuis le Bundle
            record.validated = savedInstanceState.getBoolean("validated");
            record.feeling = savedInstanceState.getString("savedFeeling", "");
        }
        refresh();

        // Validation : la case « Séance réalisée » doit être cochée
        findViewById(R.id.validate).setOnClickListener(v -> {
            if (!completed.isChecked()) {
                Toast.makeText(this, R.string.need_check, Toast.LENGTH_SHORT).show();
                return;
            }
            record.validated = true;
            record.feeling = feeling.getText().toString().trim();
            refresh();
            Toast.makeText(this, R.string.validated, Toast.LENGTH_SHORT).show();
            showSummary();
        });

        // Annulation de la validation après confirmation par AlertDialog
        findViewById(R.id.clear).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(R.string.clear_validation)
                        .setMessage(R.string.clear_validation_message)
                        .setNegativeButton(R.string.cancel, null)
                        .setPositiveButton(R.string.confirm, (d, w) -> clearValidation())
                        .show());
    }

    // Retire la validation et vide le formulaire
    private void clearValidation() {
        record.validated = false;
        record.feeling = "";
        completed.setChecked(false);
        feeling.setText("");
        refresh();
        Toast.makeText(this, R.string.session_cleared, Toast.LENGTH_SHORT).show();
    }

    // Récapitulatif affiché après la validation
    private void showSummary() {
        String f = record.feeling.isEmpty() ? getString(R.string.not_specified) : record.feeling;
        new AlertDialog.Builder(this)
                .setTitle(R.string.summary_title)
                .setMessage(getString(R.string.result_summary, extra(NOM), extra(PROGRAMME), extra(SEANCE), f))
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    // Met à jour le message d'état et le bouton d'annulation
    private void refresh() {
        status.setText(record.validated ? R.string.already_validated : R.string.not_validated);
        findViewById(R.id.clear).setEnabled(record.validated);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (record != null) {
            outState.putBoolean("validated", record.validated);
            outState.putString("savedFeeling", record.feeling);
        }
    }
}
