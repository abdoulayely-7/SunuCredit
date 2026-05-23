package service;

import model.DemandeCredit;
import enums.StatutDemande;
import valueObject.Montant;
import valueObject.DureeCredit;
import valueObject.DocumentGarantie;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ImportateurFluxCredit {

    private static final BigDecimal TAUX_FRAIS = new BigDecimal("0.02");
    private static final BigDecimal PLAFOND_TOTAL = new BigDecimal("5000000");

    public List<DemandeCredit> traiterFlux(Stream<String> lignesBrutes) {
        return lignesBrutes
                .filter(s -> s != null)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(line -> {
                    try {
                        String[] cols = line.split(";");
                        if (cols.length < 4)
                            return Optional.<DemandeCredit>empty();
                        String idClient = cols[0].trim();
                        BigDecimal montantRaw = new BigDecimal(cols[1].trim());
                        int dureeRaw = Integer.parseInt(cols[2].trim());

                        List<DocumentGarantie> garanties = Arrays.stream(cols[3].split(","))
                                .map(String::trim)
                                .filter(g -> !g.isEmpty())
                                .map(DocumentGarantie::new)
                                .collect(Collectors.toList());

                        DemandeCredit demande = DemandeCredit.nouvelle(
                                idClient,
                                new Montant(montantRaw),
                                new DureeCredit(dureeRaw),
                                garanties);

                        demande.commencerAnalyse();

                        BigDecimal frais = demande.getMontant().valeur().multiply(TAUX_FRAIS);
                        BigDecimal total = demande.getMontant().valeur().add(frais);

                        if (total.compareTo(PLAFOND_TOTAL) <= 0 && demande.getDocumentsGarantie().size() >= 2) {
                            demande.valider();
                        } else {
                            demande.rejeter();
                        }

                        return Optional.of(demande);
                    } catch (Exception ex) {
                        return Optional.<DemandeCredit>empty();
                    }
                })
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(d -> d.getStatut() == StatutDemande.VALIDE)
                .collect(Collectors.toList());
    }
}
