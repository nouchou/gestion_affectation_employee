package util;

import modele.Utilisateur;

public class SessionUtil {
    private static Utilisateur utilisateurConnecte;

    public static Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public static void setUtilisateurConnecte(Utilisateur utilisateur) {
        SessionUtil.utilisateurConnecte = utilisateur;
    }

    public static void deconnecter() {
        SessionUtil.utilisateurConnecte = null;
    }
}
