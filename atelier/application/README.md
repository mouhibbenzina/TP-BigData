# TP1 — Part 2: Application (total sales per store)

This project contains **only** the Application exercise from `tp1.pdf` page 15:
from `purchases.txt`, compute the total sales per store.

```
src/main/java/hadoop/mapreduce/tp1/
  StoreSalesMapper.java   -> emits (store, cost)
  StoreSalesReducer.java  -> sums costs per store
  StoreSales.java         -> main / job driver
  JobOutputs.java         -> removes old LOCAL output before a rerun
src/main/resources/input/purchases.txt   (small local sample)
src/test/java/hadoop/mapreduce/tp1/       (6 unit tests)
```

Input columns (tab separated): `date, time, store, product, cost, payment`.
The mapper uses column 3 (`store`) as the key and column 5 (`cost`) as the value.

## Run locally

Open this folder in VS Code and press `F5` with `StoreSales (Part 2 - Application)`:

```
target/store-sales-output/part-r-00000
Fort Worth  163.57
San Jose    264.30
```

Or from a terminal:

```powershell
mvn clean package
java -cp target\store-sales-1.0-SNAPSHOT-jar-with-dependencies.jar hadoop.mapreduce.tp1.StoreSales src/main/resources/input/purchases.txt target/store-sales-output
```

## Run on the cluster

```cmd
docker cp target\store-sales-1.0-SNAPSHOT-jar-with-dependencies.jar hadoop-master:/root/storesales.jar
docker exec hadoop-master bash -lc "cd /root && hdfs dfs -rm -r -f output && hadoop jar storesales.jar input output"
docker exec hadoop-master bash -lc "hdfs dfs -cat output/part-r-00000"
```

Full dataset result: 4,138,476 records, 103 stores; each store has a total around
10 million, e.g. `Albuquerque 10052311.42`.

See `QUESTIONS.md` for a short revision sheet.
