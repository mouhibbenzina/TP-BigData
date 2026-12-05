package tn.insat.tp4;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.hbase.HBaseConfiguration;
import org.apache.hadoop.hbase.client.Result;
import org.apache.hadoop.hbase.client.Scan;
import org.apache.hadoop.hbase.io.ImmutableBytesWritable;
import org.apache.hadoop.hbase.mapreduce.TableInputFormat;
import org.apache.hadoop.hbase.mapreduce.TableMapReduceUtil;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaPairRDD;
import org.apache.spark.api.java.JavaSparkContext;

public class HbaseSparkProcess {

    public void createHbaseTable() {
        Configuration config = HBaseConfiguration.create();

        // hbase-site.xml is not on the spark-submit classpath; set the cluster
        // location explicitly so workers can reach HBase too.
        config.set("hbase.zookeeper.quorum", "hadoop-master");
        config.set("hbase.zookeeper.property.clientPort", "2181");
        config.set("hbase.rootdir", "hdfs://hadoop-master:9000/hbase");

        Scan scan = new Scan();
        config.set(TableInputFormat.INPUT_TABLE, "sales_ledger");
        try {
            config.set(TableInputFormat.SCAN, TableMapReduceUtil.convertScanToString(scan));
        } catch (Exception e) {
            throw new RuntimeException("Unable to serialize HBase Scan", e);
        }

        SparkConf sparkConf = new SparkConf()
                .setAppName("SparkHBaseTest")
                .setMaster("local[4]")
                // A small table has region size 0 (data still in the memstore).
                // Spark 3.x drops zero-length splits unless we disable this.
                .set("spark.hadoopRDD.ignoreEmptySplits", "false");
        JavaSparkContext jsc = new JavaSparkContext(sparkConf);

        JavaPairRDD<ImmutableBytesWritable, Result> hBaseRDD = jsc.newAPIHadoopRDD(
                config, TableInputFormat.class,
                ImmutableBytesWritable.class, Result.class);

        System.out.println("nombre d'enregistrements: " + hBaseRDD.count());
        jsc.close();
    }

    public static void main(String[] args) {
        HbaseSparkProcess admin = new HbaseSparkProcess();
        admin.createHbaseTable();
    }
}
