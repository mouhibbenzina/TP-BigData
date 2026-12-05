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
}
