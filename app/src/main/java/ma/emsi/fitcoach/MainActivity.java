/*
* Projet : FitCoach
* Fichier : MainActivity.java
* Description : Accueil et point d'entrée de l'application
* Responsable(s) :
* - Benchagra Iyad
* - Hajmi Aya
* - Moussaid Sara
*/
package ma.emsi.fitcoach;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        configure(R.string.title_main);

        // Chiffres clés du catalogue, comptés dans la base de données
        DatabaseHelper db = database();
        ((TextView) findViewById(R.id.stat_programs)).setText(String.valueOf(db.count(DatabaseHelper.PROGRAMMES)));
        ((TextView) findViewById(R.id.stat_sessions)).setText(String.valueOf(db.count(DatabaseHelper.SESSIONS)));
        ((TextView) findViewById(R.id.stat_moves)).setText(String.valueOf(db.count(DatabaseHelper.EXERCISES)));

        // Apparition de la carte d'accueil au premier affichage
        if (savedInstanceState == null) {
            View hero = findViewById(R.id.hero);
            hero.setAlpha(0f);
            hero.setTranslationY(getResources().getDisplayMetrics().density * 24);
            hero.animate().alpha(1f).translationY(0f).setDuration(450).start();
        }

        // « Commencer » ouvre la saisie du profil
        findViewById(R.id.start).setOnClickListener(v -> startActivity(next(ProfilActivity.class)));
    }
}
