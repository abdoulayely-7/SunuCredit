package model;

import enums.StatutDemande;
import valueObject.DureeCredit;
import valueObject.Montant;
import valueObject.DocumentGarantie;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

public final class DemandeCredit {
    private static final int MINIMUM_GARANTIES = 2;

    private final String idDemande;
    private final Montant montant;
    private final DureeCredit duree;
    private final List<DocumentGarantie> documentsGarantie;
    private StatutDemande statut;

    private DemandeCredit(String idDemande, Montant montant, DureeCredit duree, List<DocumentGarantie> garanties) {
        Objects.requireNonNull(idDemande, "L'identifiant de la demande est obligatoire");
        Objects.requireNonNull(montant, "Le montant est obligatoire");
        Objects.requireNonNull(duree, "La durée est obligatoire");
        Objects.requireNonNull(garanties, "Garanties null");

        this.idDemande = idDemande;
        this.montant = montant;
        this.duree = duree;
        this.documentsGarantie = new ArrayList<>(garanties);
        this.statut = StatutDemande.NOUVEAU;
    }

    public static DemandeCredit nouvelle(String idDemande, Montant montant, DureeCredit duree,
            List<DocumentGarantie> garanties) {
        return new DemandeCredit(idDemande, montant, duree, garanties);
    }

    public String getIdDemande() {
        return idDemande;
    }

    public Montant getMontant() {
        return montant;
    }

    public DureeCredit getDuree() {
        return duree;
    }

    public List<DocumentGarantie> getDocumentsGarantie() {
        return Collections.unmodifiableList(documentsGarantie);
    }

    public StatutDemande getStatut() {
        return statut;
    }

    public void ajouterDocumentGarantie(DocumentGarantie document) {
        Objects.requireNonNull(document, "Le document ne peut pas être null");
        if (document.toString().isBlank())
            throw new IllegalArgumentException("Document vide");
        if (this.documentsGarantie.contains(document))
            throw new IllegalStateException("Document déjà présent");
        if (this.statut != StatutDemande.NOUVEAU)
            throw new IllegalStateException("Impossible d'ajouter une garantie hors état NOUVEAU");
        this.documentsGarantie.add(document);
    }

    public void commencerAnalyse() {
        if (statut != StatutDemande.NOUVEAU)
            throw new IllegalStateException("Commencer analyse autorisé uniquement depuis NOUVEAU");
        statut = StatutDemande.EN_ANALYSE;
    }

    public void valider() {
        if (statut != StatutDemande.EN_ANALYSE)
            throw new IllegalStateException("Validation autorisée uniquement depuis EN_ANALYSE");
        statut = StatutDemande.VALIDE;
    }

    public void rejeter() {
        if (statut != StatutDemande.EN_ANALYSE)
            throw new IllegalStateException("Rejet autorisé uniquement depuis EN_ANALYSE");
        statut = StatutDemande.REJETE;
    }

    public boolean estDocumentairementRecevable() {
        return this.documentsGarantie.size() >= MINIMUM_GARANTIES;
    }
}
