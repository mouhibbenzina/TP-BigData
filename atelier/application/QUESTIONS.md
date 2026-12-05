# Exercice « Application » — fiche de révision

Questions probables du professeur, avec des réponses courtes.

## L'exercice

| Question | Réponse courte |
|---|---|
| Que demande l'Application ? | Un job MapReduce qui calcule le **total des ventes par magasin** à partir de `purchases.txt`. |
| Quelles sont les colonnes du fichier ? | `date`, `temps`, `magasin`, `produit`, `cout`, `paiement` — séparées par des tabulations. |
| Quelles colonnes utilisez-vous ? | La colonne 3 = `magasin` (indice 2) et la colonne 5 = `cout` (indice 4). |
| Différence avec WordCount ? | WordCount compte les mots ; StoreSales additionne les coûts par magasin. |
| Pourquoi deux projets séparés ? | La partie 1 est l'exemple du guide (WordCount), la partie 2 est l'exercice (Application). C'est plus clair à corriger. |

## Mapper / Reducer

| Question | Réponse courte |
|---|---|
| Que fait le mapper ? | Il lit chaque ligne et émet `(magasin, cout)`. |
| Que fait le reducer ? | Il reçoit tous les coûts d'un magasin et fait la somme. |
| Types en entrée du mapper ? | `LongWritable` (décalage de la ligne) et `Text` (la ligne), venant de `TextInputFormat`. |
| Types en sortie du mapper ? | `Text` (magasin) et `Text` (cout). |
| Types en sortie finale ? | `Text` (magasin) et `Text` (total), écrits par `TextOutputFormat`. |
| Pourquoi le magasin comme clé ? | Hadoop regroupe et trie par clé : toutes les lignes d'un magasin vont au même reducer. |
| C'est quoi le shuffle ? | Le transfert des sorties des mappers vers les reducers, regroupées par clé. |
| À quoi sert le combiner ? | Il fait une somme partielle côté mapper, pour réduire le trafic réseau. Ici c'est la même classe que le reducer. |
| Pourquoi le reducer peut-il être combiner ? | Parce que l'addition est associative et commutative. |
| Combien de reducers ? | Un par défaut (103 groupes, mais un seul reducer). |
| Pourquoi `part-r-00000` ? | Fichier de sortie du reducer numéro 0 ; `r` signifie reduce. |
| C'est quoi `_SUCCESS` ? | Fichier vide créé quand le job se termine correctement. |
| Pourquoi une tabulation entre magasin et total ? | C'est le séparateur par défaut de `TextOutputFormat`. |
| Deux lignes avec le même magasin ? | Elles sont regroupées et leurs coûts sont additionnés. |
| Les résultats sont-ils triés ? | Oui, par nom de magasin (Albuquerque en premier). |
| Filtrer par date ? | Pas demandé ; le mapper pourrait ignorer des lignes si on le demandait. |
| Une ligne avec moins de 6 champs ? | Le mapper lève une `IOException` : le job échoue au lieu de donner un faux total. |
| Un coût négatif ou non numérique ? | Une exception aussi : on échoue immédiatement. |
| Comment est parsé le coût ? | `new BigDecimal(fields[4].trim())`. |
| Pourquoi `BigDecimal` et pas `double` ? | Calcul décimal exact, pas d'erreur d'arrondi avec l'argent. |
| Que fait `toPlainString()` ? | Affiche `163.57` au lieu d'une notation scientifique. |
| Que fait `context.write()` ? | Émet une paire clé/valeur. |

## Le driver (`main`)

| Question | Réponse courte |
|---|---|
| Que fait `Job.getInstance(conf, name)` ? | Crée le job avec une configuration et un nom. |
| Pourquoi `setJarByClass` ? | Indique à Hadoop où trouver les classes mapper/reducer dans le JAR. |
| Pourquoi définir les types de sortie map ? | Pour déclarer les types intermédiaires utilisés pendant le shuffle. |
| Pourquoi définir les types de sortie finale ? | Pour déclarer les types du résultat écrit. |
| Que fait `waitForCompletion(true)` ? | Lance le job, attend la fin et affiche l'avancement. |
| Pourquoi `System.exit(... ? 0 : 1)` ? | Code retour : 0 = succès, 1 = échec. |
| Ce sont quoi `args[0]` et `args[1]` ? | Le chemin d'entrée et le chemin de sortie. |
| Tout mettre dans une seule classe ? | Possible, mais séparer mapper/reducer/driver est plus clair. |

## Compiler et exécuter

| Question | Réponse courte |
|---|---|
| Que fait `mvn clean package` ? | Supprime l'ancien build, compile, lance les tests, construit le JAR. |
| C'est quoi `jar-with-dependencies` ? | Un seul JAR avec votre code **et** les bibliothèques Hadoop. |
| Quelle classe est dans le manifeste ? | `hadoop.mapreduce.tp1.StoreSales`. |
| Commande en local ? | `java -cp target\store-sales-...jar hadoop.mapreduce.tp1.StoreSales <entrée> <sortie>` |
| Résultat sur le petit fichier ? | `Fort Worth 163.57` et `San Jose 264.30`. |
| Le dossier de sortie local existe déjà ? | `JobOutputs` le supprime : on peut relancer. |
| La sortie HDFS existe déjà ? | `FileAlreadyExistsException` ; faire `hdfs dfs -rm -r output` avant. |
| Pourquoi tester en local d'abord ? | Debug plus rapide, pas besoin du cluster, et le guide le demande. |
| Quel JDK ? | 17 ou 21. Avec Java 24+ : `getSubject is not supported`. |
| À quoi sert `HADOOP_HOME` sur Windows ? | Il pointe vers Hadoop avec `winutils.exe` / `hadoop.dll`. |
| Lancer sur le cluster ? | `docker cp` le JAR, puis `hadoop jar storesales.jar input output` dans `hadoop-master`. |
| Où est l'entrée sur HDFS ? | `/user/root/input/purchases.txt`. |
| Lire le résultat ? | `hdfs dfs -cat output/part-r-00000`. |
| Combien d'enregistrements et de magasins ? | 4 138 476 enregistrements, 103 magasins. |
| Exemple de résultat réel ? | `Albuquerque 10052311.42`. |
| Où surveiller le job ? | `localhost:8088` (YARN), `localhost:9870` (HDFS). |
| Que fait `start-hadoop.sh` ? | Démarre HDFS (NameNode/DataNodes) et YARN (ResourceManager/NodeManagers). |
| Pourquoi Docker ? | Un cluster de 3 nœuds (1 master + 2 workers) sur un seul PC. |

## Phrases courtes à dire à l'oral

- « Hadoop fait le regroupement pour moi : je choisis juste la clé. »
- « Le combiner est un mini-reducer côté mapper. »
- « J'ai utilisé `BigDecimal` pour garder les centimes exacts. »
- « Une ligne invalide fait échouer le job au lieu de donner un mauvais total. »
- « Le même code marche en local ou sur HDFS ; seul le chemin change. »
