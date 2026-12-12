package interfata;

/**
 * Clasă utilitară ce construiește interfața grafică textuală destinată exclusiv utilizatorilor standard.
 */
public class OptiuniNormal {

    /**
     * Tipărește opțiunile prin care clienții pot interacționa cu istoricul personal și cu biblioteca.
     */
    public void afisarePrincipala()
    {
        System.out.print("\n     |\n     |__  5) Împrumută o carte" + "\n     |\n     |__  6) Vizualizează propriile cărți" +
                "\n     |\n     |__  7) Restituie o carte împrumutată");
    }

    /**
     * Prezintă detaliat instrucțiunile și constrângerile textuale necesare pentru finalizarea unui împrumut.
     */
    public void afisareImprumutare()
    {
        System.out.println("Introduceți Titlul Cărții. Mai jos, vi se va cere și numele autorului și data publicării, în cazul în care mai există și alte cărți cu acest nume.");
        System.out.println("Dacă doriți să vă întoarceți înapoi la meniul principal, la oricare din aceste câmpuri introduceți litera [y] și apăsați ENTER.");
        System.out.println("Dacă doriți să vedeți din nou lista întreagă de cărți, la oricare dintre aceste campuri introduceți [all] și apăsați ENTER.");
    }

}
