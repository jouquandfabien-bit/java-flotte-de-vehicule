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
