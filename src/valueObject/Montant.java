package valueObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Montant(BigDecimal valeur) {

    private static final BigDecimal MIN = new BigDecimal("50000");
    private static final BigDecimal MAX = new BigDecimal("5000000");

    public Montant {
        Objects.requireNonNull(valeur, "Le montant ne peut pas être null");
        if (valeur.compareTo(MIN) <= 0 || valeur.compareTo(MAX) >= 0) {
            throw new IllegalArgumentException(
                    "Le montant doit être strictement entre 50 000 et 5 000 000 FCFA. Reçu : " + valeur);
        }
    }

    public Montant calculerMontantTotal() {
        BigDecimal frais = valeur
                .multiply(new BigDecimal("0.02"))
                .setScale(2, RoundingMode.HALF_UP);
        return new Montant(valeur.add(frais).setScale(2, RoundingMode.HALF_UP));
    }
}
