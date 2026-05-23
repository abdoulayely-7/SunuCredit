package valueObject;

public record DureeCredit(int mois) {

    public DureeCredit {
        if (mois <= 3 || mois >= 60) {
            throw new IllegalArgumentException(
                    "La durée doit être strictement comprise entre 3 et 60 mois. Reçue : " + mois);
        }
    }
}
