# TP1 — Part 1: WordCount

This project contains **only** the WordCount job from `tp1.pdf` pages 8–14.

```
src/main/java/hadoop/mapreduce/tp1/
  TokenizerMapper.java   -> emits (word, 1)
  IntSumReducer.java     -> sums the 1s
  WordCount.java         -> main / job driver
  JobOutputs.java        -> removes old LOCAL output before a rerun
src/main/resources/input/file.txt
  Hello Wordcount!
  Hello Hadoop!
```

## Run locally

Open this folder in VS Code and press `F5` with the configuration
`WordCount (Part 1)`. Result:

```
target/local-output/part-r-00000
Hadoop!   1
Hello     2
Wordcount! 1
```

Or from a terminal (JDK 17 + HADOOP_HOME must be set):

```powershell
mvn clean package
java -cp target\wordcount-1.0-SNAPSHOT-jar-with-dependencies.jar hadoop.mapreduce.tp1.WordCount src/main/resources/input/file.txt target/local-output
```

## Run on the cluster

```cmd
docker cp target\wordcount-1.0-SNAPSHOT-jar-with-dependencies.jar hadoop-master:/root/wordcount.jar
docker exec hadoop-master bash -lc "cd /root && hdfs dfs -rm -r -f output && hadoop jar wordcount.jar input output"
docker exec hadoop-master bash -lc "hdfs dfs -cat output/part-r-00000"
```

The JAR's manifest points to `hadoop.mapreduce.tp1.WordCount`, so no class name is
needed in `hadoop jar`.

Important: `/user/root/output` currently contains the **StoreSales** result from
Part 2. To keep both results, use another output directory for WordCount:

```cmd
docker exec hadoop-master bash -lc "hadoop jar /root/wordcount.jar input output-wc-full"
docker exec hadoop-master bash -lc "hdfs dfs -tail output-wc-full/part-r-00000"
```

That second command is the one used for the screenshot on page 13 of `tp1.pdf`.
The file has 51 053 lines; the last ones are:

```
Washington	40503
Wayne	40439
Wichita	40422
Winston–Salem	40208
Women's	230050
Worth	40336
York	40364
and	229667
```

Note: `getSubject is not supported` means you ran on JDK 24+; use the JDK 17
configured in `.vscode`.
