# Audit architectural – SunuCredit (Analyse critique)

## 1. Héritage et principe de Liskov (LSP)

La relation `DemandeCredit extends CompteClient` est fausse car elle repose sur une confusion entre **identité métier** et **réutilisation technique**.

Une demande de crédit n’est pas un type de compte client : elle ne partage pas le même cycle de vie ni les mêmes responsabilités. On force ici une relation _“est-un”_ alors que le domaine exprime une relation _“a-un”_ (une demande est liée à un client, mais n’en est pas un).

Cela viole le **principe de substitution de Liskov (LSP)** car une `DemandeCredit` ne peut pas remplacer un `CompteClient` sans casser la logique du système (ex : opérations bancaires impossibles sur une demande).

---

## 2. Fuite d’abstraction (encapsulation cassée)

`getDocumentsGarantie()` retourne la référence directe de la liste interne.

Cela casse l’encapsulation car l’état interne de l’objet devient modifiable de l’extérieur sans contrôle métier.

Exemple de dérive :

- ajout ou suppression de documents directement via la liste retournée
- contournement total des règles (ex : aucune vérification de validité ou de doublon)

Conséquence : l’objet ne contrôle plus ses invariants, donc son état peut devenir incohérent.

Correction conceptuelle : ne jamais exposer la collection modifiable, et imposer des méthodes métier pour toute modification.

---

## 3. Primitive Obsession

### a) Utilisation de `double`

Utiliser `double` pour de l’argent est une erreur en domaine bancaire car ce type introduit des erreurs d’arrondi binaires.

Conséquences :

- calculs non exacts (écarts de centimes)
- comparaisons financières non fiables
- risque d’erreurs cumulées sur de gros volumes

En finance, la précision est une exigence métier, donc `BigDecimal` ou un Value Object monétaire est obligatoire.

---

### b) Utilisation de `String` pour le statut

Le `String` permet des valeurs libres, non contrôlées :

- fautes de frappe
- valeurs invalides
- absence de règle sur les transitions

Cela crée un **couplage implicite dans le temps** : la validité dépend de conventions non garanties par le code.

Approche DDD correcte :

- remplacer par un `enum`
- encapsuler les transitions dans l’entité
- interdire les modifications directes du statut

Ainsi, les règles de cycle de vie deviennent explicites et sécurisées.

---

## 4. Modèle anémique vs modèle riche

Actuellement, `AnalyseCreditService` contient toute la logique métier, tandis que `DemandeCredit` est passive → modèle anémique.

Dans un modèle riche (DDD), les responsabilités doivent être déplacées :

- vérification des documents → dans `DemandeCredit`
- calcul des frais → dans un objet valeur `Montant`
- décision de validation/rejet → dans `DemandeCredit` (logique métier interne)

Le service doit uniquement :

- charger la demande
- déclencher le traitement
- persister le résultat

Conclusion : les règles métier doivent vivre dans les objets du domaine, pas dans un service technique.
