# TP JAVA : Gestion de flotte de véhicule

**Q1)** 

Les deux exemples de la relation many-to-many entre employé et véhicule sont :
* un employé peut prendre plusieurs véhicule (sur des jours distincts). _Nora prend le véhicule CG-101-AA et TR-004_
* Un véhicule peut être emprunté par deux employé ( sur des jours distincts). _le véhicule TR-004 a été emprunté par Yan et Nora_

Si l'on ne garderait que des couples (matricule, code parc), on perderait les dates emprunts. _Nora (E17) a emprunté le véhicule CG-101-AA mais sans aucune information de la date d'emprunt.

**Q2)**

* Une liste static est partagée par toutes les instances. Si la première voiture ajoute un relevé, la deuxième le verra également.

* Avec une liste private d'instance, chaque voiture possède son propre historique. Cependant, si le getter renvoie directement la liste modifiable, un appelant peut ajouter ou supprimer des relevés sans passer par les contrôles de validation.

* Pour éviter cela, on utilise List.copyOf(releves) afin de permettre uniquement la condultation.

**Q3)**

| Visibilité  | Signification                                    |
|-------------  |--------------------------------------------------|
| `private`     | Acessible uniquement dans la classe              |
| `protected`   | Acessible dans le même package ou par héritage   |
| `public`      | Acessible partout                                |

* v.releves: la liste Releves est déclarée private 
* v.intervalle Revision : La méthode est déclarée protected
* v.margeAvantRevision :  La méthode est déclaré public

**Q4)**

1. La valeur affichée est -4 car la trotinett ea dépassé sont intervalle de révision de 4km.

2. Le compilateur connait `v`comme étant de type `véhicule`.

3. La JVM exécute la méthode `intervalleRevision()` de `TrottinetteElectrique`, grâce au polymorphisme 

4. Non, car `rechargeConseillee()` appartient à l'interface `Rechargeable`. Il faut effectuer un cast vers `Rechargeable`.

5. On utilise `instanceof Rechargeable` pour vérifier si le véhicule est rechargeable avant d'appeler le contrôle de départ.

**Q5)**

* Il faut redéfinir la méthode `libelle()` dans la classe qui implémente les deux interfaces et utiliser `B.super.libelle()` pour appeler la version de l'interface B.

* Si A et B étaient deux classes, Java ne permettrait pas d'hériter des deux en même temps, car Java autorise uniquement l'héritage simple : une classe ne peut étendre qu'une seule classe.


**Q6)**

* Java insère automatiquement l'appel `super()` dans le constructeur de `TrottinetteElectrique`.

* Il y a une erreur de compilation car la classe `Vehicule` ne possède aucun constructeur sans argument.

* Pour corriger le problème, on ajoute un constructeur protected `Vehicule() {}` dans la classe `Vehicule`, tout en conservant le constructeur avec paramètres. Cela permet de respecter les exigences de JPA et Hibernate.


**Q7)**
* Un employé peut avoir zéro à plusieurs emprunts, mais chaque emprunt est associé à un seul employé.

* Un véhicule peut avoir zéro à plusieurs emprunts, mais chaque emprunt concerne un seul véhicule.

* L'entité d'association `Emprunt` permet de conserver les dates et les différents prêts d'un même véhicule au même employé.

* Avec un simple `Set<Vehicule>`, les deux emprunts de Nora pour CG-101-AA seraient confondus en une seule association.

**Q8)**

* Le côté propriétaire des associations est `Emprunt`, car il contient les deux relations `@ManyToOne`. C'est lui qui détermine les valeurs des clés étrangères `employe_id` et `vehicule_id`.

* `mappedBy` indique le côté inverse de l'association. Modifier uniquement les collections ne suffit pas à renseigner les clés étrangères.

* La transaction ne peut pas aboutir car les clés étrangères sont obligatoires et ne sont pas renseignées. Il faut donc associer l'employé et le véhicule directement à l'emprunt avant de le persister.

**Q9)**

``` sql

SELECT v.code_parc,
       COUNT(r.id) AS nb_releves,
       COALESCE(
         (SELECT r2.km
            FROM releve r2
           WHERE r2.vehicule_id = v.id
           ORDER BY r2.jour DESC
           LIMIT 1),
         v.km_revision) AS compteur_courant
FROM vehicule v
LEFT JOIN releve r ON r.vehicule_id = v.id
GROUP BY v.id, v.code_parc, v.km_revision
ORDER BY v.code_parc;
```

![alt text](image-1.png)

* Jointure : LEFT JOIN. Le LEFT JOIN garde toutes les lignes de vehicule, même sans relevé correspondant. Un INNER JOIN supprimerait CG-303-CC du résultat, puisqu'il n'a aucun relevé. Or la consigne demande une ligne par véhicule.

* Colonne comptée : COUNT(r.id). Pour CG-303-CC, le LEFT JOIN produit une ligne dont toutes les colonnes de releve valent NULL.

    * COUNT(r.id) ignore les NULL et donne 0, ce qui est correct.
    * COUNT(*) compterait cette ligne et donnerait 1, ce qui est faux.

* Compteur courant : COALESCE. Sans relevé, la sous-requête renvoie NULL. COALESCE prend alors km_revision (10 000 pour CG-303-CC). C'est la règle du sujet : avant le premier relevé, le compteur courant est celui de la dernière révision.

* Dernier relevé : ORDER BY jour DESC LIMIT 1. Le dernier relevé est le plus récent par date, pas forcément le MAX(km). Ici les deux coïncident, car le compteur ne peut pas diminuer.