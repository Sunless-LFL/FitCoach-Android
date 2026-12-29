/*
* Projet : FitCoach
* Fichier : BaseActivity.java
* Description : Classe mère des écrans : ActionBar, menu d'options et transmission des données
* Responsable(s) :
* - Benchagra Iyad
* - Hajmi Aya
*/
package ma.emsi.fitcoach;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public abstract class BaseActivity extends AppCompatActivity {

    // Clés des données transmises entre les activités avec putExtra()
    protected static final String NOM = "NOM";
    protected static final String OBJECTIF = "OBJECTIF";
    protected static final String NIVEAU = "NIVEAU";
    protected static final String PROGRAMME = "PROGRAMME";
    protected static final String SEANCE = "SEANCE";
    protected static final String PID = "PID"; // identifiant du programme
    protected static final String SID = "SID"; // identifiant de la séance
    protected static final String PROFIL_ID = "PROFIL_ID"; // identifiant du profil

    // Accès à la base de données SQLite, commun à tous les écrans
    protected DatabaseHelper database() {
        return DatabaseHelper.getInstance(this);
    }

    // Affiche le titre de l'écran et la flèche de retour (sauf sur l'accueil)
    protected void configure(int title) {
        setTitle(title);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(!(this instanceof MainActivity));
        }
    }

    // Lit une donnée texte reçue ; renvoie "" si elle est absente
    protected String extra(String key) {
        String value = getIntent().getStringExtra(key);
        return value == null ? "" : value;
    }

    // Crée un Intent explicite qui recopie les données déjà reçues
    protected Intent next(Class<?> destination) {
        Intent i = new Intent(this, destination);
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            i.putExtras(extras);
        }
        return i;
    }

    // Vérifie que les données nécessaires sont présentes, sinon ferme l'écran
    protected boolean require(String... keys) {
        for (String k : keys) {
            if (extra(k).isEmpty()) {
                Toast.makeText(this, R.string.missing_data, Toast.LENGTH_SHORT).show();
                finish();
                return false;
            }
        }
        return true;
    }

    // Colore l'en-tête selon l'objectif et l'anime à l'ouverture de l'écran
    protected void paintHeader(int goal, boolean animate) {
        View header = findViewById(R.id.header);
        if (header == null) {
            return;
        }
        header.setBackgroundResource(WorkoutAdapter.headerForGoal(goal));
        if (animate) {
            header.setAlpha(0f);
            header.setTranslationY(getResources().getDisplayMetrics().density * 16);
            header.animate().alpha(1f).translationY(0f).setDuration(380).setStartDelay(60).start();
        }
    }

    // Bouton « Retour » présent dans les layouts
    protected void backButton() {
        findViewById(R.id.back).setOnClickListener(v -> finish());
    }

    // Revient à l'accueil en fermant les écrans intermédiaires
    protected void showHome() {
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_options, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        // Flèche de retour de l'ActionBar
        if (id == android.R.id.home) {
            finish();
            return true;
        }

        // À propos : boîte d'information
        if (id == R.id.action_about) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.about)
                    .setMessage(R.string.about_message)
                    .setPositiveButton(R.string.ok, null)
                    .show();
            return true;
        }

        // Accueil : confirmation avant de quitter l'écran courant
        if (id == R.id.action_home) {
            if (!(this instanceof MainActivity)) {
                new AlertDialog.Builder(this)
                        .setTitle(R.string.go_home_title)
                        .setMessage(R.string.go_home_message)
                        .setNegativeButton(R.string.cancel, null)
                        .setPositiveButton(R.string.confirm, (d, w) -> showHome())
                        .show();
            } else {
                Toast.makeText(this, R.string.title_main, Toast.LENGTH_SHORT).show();
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
