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

public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        configure(R.string.title_main);

        // « Commencer » ouvre la saisie du profil
        findViewById(R.id.start).setOnClickListener(v -> startActivity(next(ProfilActivity.class)));
    }
}
