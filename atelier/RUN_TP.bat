@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

set "ROOT=%~dp0"
set "JAVA_HOME=C:\Users\HP-15\.jdks\jbr-17.0.14"
set "HADOOP_HOME=C:\Users\HP-15\Tools\hadoop-3.3.6"
set "MVN=C:\Users\HP-15\Tools\apache-maven-3.9.9\bin\mvn.cmd"
set "PATH=%JAVA_HOME%\bin;%HADOOP_HOME%\bin;C:\Users\HP-15\Tools\apache-maven-3.9.9\bin;%PATH%"

:MENU
cls
echo ============================================================
echo            MENU EXECUTION - TP1 / TP4
echo ============================================================
echo.
echo   1) TP1 Partie 1  - Build + run WordCount (local)
echo   2) TP1 Partie 2  - Build + run Store Sales (local)
echo   3) TP1 COMPLET   - Les deux parties (local)
echo   4) WordCount SUR LE CLUSTER YARN
echo   5) Resultat Store Sales deja en HDFS (cluster)
echo   6) TP4 - Job Spark sur HBase
echo   7) Afficher les 4 resultats locaux
echo   8) Ouvrir le shell HBase
echo   0) Quitter
echo.
set /p CHOIX="Votre choix : "

if "%CHOIX%"=="1" goto P1
if "%CHOIX%"=="2" goto P2
if "%CHOIX%"=="3" goto BOTH
if "%CHOIX%"=="4" goto YARNWC
if "%CHOIX%"=="5" goto HDFSSS
if "%CHOIX%"=="6" goto SPARK
if "%CHOIX%"=="7" goto SHOW
if "%CHOIX%"=="8" goto SHELL
if "%CHOIX%"=="0" exit /b
goto MENU

:P1
cls
echo === BUILD wordcount ===
cd /d "%ROOT%wordcount"
call "%MVN%" -o -B clean package
if errorlevel 1 goto ERR
echo === RUN WordCount ===
java -cp "target\wordcount-1.0-SNAPSHOT-jar-with-dependencies.jar" hadoop.mapreduce.tp1.WordCount src/main/resources/input/file.txt target/local-output
echo.
echo === RESULTAT ===
type "target\local-output\part-r-00000"
goto FIN

:P2
cls
echo === BUILD application ===
cd /d "%ROOT%application"
call "%MVN%" -o -B clean package
if errorlevel 1 goto ERR
echo === RUN StoreSales ===
java -cp "target\store-sales-1.0-SNAPSHOT-jar-with-dependencies.jar" hadoop.mapreduce.tp1.StoreSales src/main/resources/input/purchases.txt target/store-sales-output
echo.
echo === RESULTAT ===
type "target\store-sales-output\part-r-00000"
goto FIN

:BOTH
cls
echo === TP1 PARTIE 1 ===
cd /d "%ROOT%wordcount"
call "%MVN%" -o -B clean package
if errorlevel 1 goto ERR
java -cp "target\wordcount-1.0-SNAPSHOT-jar-with-dependencies.jar" hadoop.mapreduce.tp1.WordCount src/main/resources/input/file.txt target/local-output
echo --- wordcount/target/local-output/part-r-00000
type "target\local-output\part-r-00000"
echo.
echo === TP1 PARTIE 2 ===
cd /d "%ROOT%application"
call "%MVN%" -o -B clean package
if errorlevel 1 goto ERR
java -cp "target\store-sales-1.0-SNAPSHOT-jar-with-dependencies.jar" hadoop.mapreduce.tp1.StoreSales src/main/resources/input/purchases.txt target/store-sales-output
echo --- application/target/store-sales-output/part-r-00000
type "target\store-sales-output\part-r-00000"
goto FIN

:YARNWC
cls
echo === Copie du JAR et de l'entree dans le conteneur ===
docker cp "%ROOT%wordcount\target\wordcount-1.0-SNAPSHOT-jar-with-dependencies.jar" hadoop-master:/root/wordcount-part1.jar
docker cp "%ROOT%wordcount\src\main\resources\input\file.txt" hadoop-master:/root/file.txt
docker exec hadoop-master hdfs dfs -put -f /root/file.txt /user/root/input-wc
echo === Lancement du job MapReduce sur YARN ===
docker exec hadoop-master hadoop jar /root/wordcount-part1.jar /user/root/input-wc /user/root/output-wc
echo.
echo === RESULTAT HDFS ===
docker exec hadoop-master hdfs dfs -cat /user/root/output-wc/part-r-00000
goto FIN

:HDFSSS
cls
echo === Resultat Store Sales complet en HDFS (103 magasins) ===
docker exec hadoop-master hdfs dfs -cat /user/root/output/part-r-00000
goto FIN

:SPARK
cls
echo === Job Spark sur HBase ===
docker exec hadoop-master sh -c "cd /root/hbase-spark && spark-submit --class tn.insat.tp4.HbaseSparkProcess --master yarn --deploy-mode client target/hbase-spark-1.jar"
goto FIN

:SHOW
cls
echo === wordcount/target/local-output/part-r-00000 ===
type "%ROOT%wordcount\target\local-output\part-r-00000"
echo.
echo === application/target/store-sales-output/part-r-00000 ===
type "%ROOT%application\target\store-sales-output\part-r-00000"
echo.
echo === TP4 sales_ledger (via docker) ===
docker exec hadoop-master hbase shell /root/verify_import.txt 2>nul | findstr /R "row(s)="
goto FIN

:SHELL
docker exec -it hadoop-master hbase shell
goto FIN

:ERR
echo.
echo !!! ECHEC DU BUILD - verifiez les messages ci-dessus !!!
goto FIN

:FIN
echo.
echo ============================================================
pause
goto MENU
