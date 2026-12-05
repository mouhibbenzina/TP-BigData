package hadoop.mapreduce.tp1;

import java.io.IOException;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;

/**
 * Helpers for running the jobs in local mode (single JVM, local file system).
 */
final class JobOutputs {

    private JobOutputs() {
    }

    /**
     * Deletes an existing output directory when it is on the local file system,
     * so the job can be relaunched from the IDE without a manual cleanup.
     *
     * <p>HDFS paths are deliberately left untouched: on the cluster, removing an
     * existing output stays an explicit decision, and the job still fails with
     * {@code FileAlreadyExistsException} as usual.</p>
     */
    static void deleteLocalIfExists(Configuration conf, Path output) throws IOException {
        FileSystem fs = output.getFileSystem(conf);
        String scheme = fs.getUri().getScheme();
        if (fs.exists(output) && (scheme == null || "file".equals(scheme))) {
            fs.delete(output, true);
        }
    }

    /**
     * Prints part-r-00000 to stdout so the result is visible directly in the
     * IDE console (Run and Debug terminal) instead of only in a file.
     */
    static void printResult(Configuration conf, Path output) throws IOException {
        FileSystem fs = output.getFileSystem(conf);
        Path part = new Path(output, "part-r-00000");
        if (!fs.exists(part)) {
            return;
        }
        System.out.println("===== RESULTAT : " + part + " =====");
        try (java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.InputStreamReader(fs.open(part), java.nio.charset.StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }
        System.out.println("=====================================");
    }
}
