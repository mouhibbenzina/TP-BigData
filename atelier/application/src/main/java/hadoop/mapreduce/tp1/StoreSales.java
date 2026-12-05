package hadoop.mapreduce.tp1;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;

public class StoreSales {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            throw new IllegalArgumentException(
                    "Usage: StoreSales <input path> <output path>");
        }

        Configuration conf = new Configuration();
        JobOutputs.deleteLocalIfExists(conf, new Path(args[1]));

        Job job = Job.getInstance(conf, "total sales by store");
        job.setJarByClass(StoreSales.class);
        job.setMapperClass(StoreSalesMapper.class);
        job.setCombinerClass(StoreSalesReducer.class);
        job.setReducerClass(StoreSalesReducer.class);
        job.setMapOutputKeyClass(Text.class);
        job.setMapOutputValueClass(Text.class);
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(Text.class);

        FileInputFormat.addInputPath(job, new Path(args[0]));
        FileOutputFormat.setOutputPath(job, new Path(args[1]));

        boolean ok = job.waitForCompletion(true);
        if (ok) {
            JobOutputs.printResult(conf, new Path(args[1]));
        }
        System.exit(ok ? 0 : 1);
    }
}
