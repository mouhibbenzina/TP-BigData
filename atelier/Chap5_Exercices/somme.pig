-- Exercice 1 (Chapitre 5 - Langages de requetes Hadoop)
-- Fichier : somme.pig
-- But : charger les tickets de caisse, calculer la somme des
--       transactions par article et trier par ordre decroissant.

-- Structure supposee du fichier ticketsCasse (separateur : tabulation) :
-- (numTicket, idArticle, designation, quantite, montant)
tickets = LOAD './ticketsCasse'
    USING PigStorage('\t')
    AS (numTicket:int, idArticle:int, designation:chararray,
        quantite:int, montant:double);

-- Regroupement des transactions par article
parArticle = GROUP tickets BY (idArticle, designation);

-- Somme des montants pour chaque groupe d'article
sommes = FOREACH parArticle
    GENERATE group.idArticle AS idArticle,
             group.designation AS designation,
             SUM(tickets.montant) AS sommeTransaction;

-- Tri decroissant sur la somme
resultat = ORDER sommes BY sommeTransaction DESC;

-- Affichage et/ou sauvegarde du resultat
DUMP resultat;
STORE resultat INTO './somme_result' USING PigStorage('\t');

-- Execution en mode local :
--    pig -x local somme.pig
-- Execution en mode distribue (MapReduce) :
--    hadoop fs -copyFromLocal ticketsCasse input/ticketsCasse
--    pig -x mapreduce somme.pig
