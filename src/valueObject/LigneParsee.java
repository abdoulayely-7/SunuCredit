package valueObject;

import java.util.List;

public record LigneParsee(
        String idClient,
        Montant montant,
        DureeCredit duree,
        List<String> garanties) {
}
