/*
* Projet : FitCoach
* Fichier : ProfilActivity.java
* Description : Saisie, contrôle, enregistrement et transmission du profil
* Responsable(s) :
* - Benchagra Iyad
* - Hajmi Aya
*/
package ma.emsi.fitcoach;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;

public class ProfilActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);
        configure(R.string.title_profil);
        backButton();

        EditText name = findViewById(R.id.name);
        Spinner goal = findViewById(R.id.goal);
        RadioGroup levels = findViewById(R.id.levels);

        // Spinner des objectifs alimenté par le tableau R.array.goals
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.goals, R.layout.spinner_item);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown);
        goal.setAdapter(adapter);

        // Reprise du dernier profil enregistré dans la base (après rotation, Android restaure la saisie)
        DemoData.Profile saved = database().getLastProfile();
        if (savedInstanceState == null && saved != null) {
            name.setText(saved.name);
            goal.setSelection(saved.goal);
            levels.check(saved.level == 2 ? R.id.level_advanced
                    : saved.level == 1 ? R.id.level_intermediate : R.id.level_beginner);
        }

        findViewById(R.id.next).setOnClickListener(v -> {
            // Validation : le nom est obligatoire
            String n = name.getText().toString().trim();
            if (n.isEmpty()) {
                name.setError(getString(R.string.required_name));
                name.requestFocus();
                return;
            }

            // Niveau choisi : 0 = débutant, 1 = intermédiaire, 2 = avancé
            int checked = levels.getCheckedRadioButtonId();
            int level;
            if (checked == R.id.level_advanced) {
                level = 2;
            } else if (checked == R.id.level_intermediate) {
                level = 1;
            } else {
                level = 0;
            }
            String[] labels = {
                    getString(R.string.beginner),
                    getString(R.string.intermediate),
                    getString(R.string.advanced)
            };

            // Enregistrement du profil dans la base
            int profileId = database().saveProfile(n, goal.getSelectedItemPosition(), level);

            // Transmission du profil à l'écran des programmes
            Intent i = next(ProgrammesActivity.class);
            i.putExtra(PROFIL_ID, profileId);
            i.putExtra(NOM, n);
            i.putExtra(OBJECTIF, goal.getSelectedItem().toString());
            i.putExtra(NIVEAU, labels[level]);
            i.putExtra("GOAL_INDEX", goal.getSelectedItemPosition());
            i.putExtra("LEVEL_INDEX", level);
            startActivity(i);
        });
    }
}
