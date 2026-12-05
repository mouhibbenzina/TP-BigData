package hadoop.mapreduce.tp1;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.apache.hadoop.conf.Configuration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JobOutputsTest {

    @Test
    void deletesAnExistingLocalOutputDirectory() throws Exception {
        Path output = Files.createTempDirectory("tp1-output-");
        Files.write(output.resolve("part-r-00000"), "data".getBytes());

        JobOutputs.deleteLocalIfExists(new Configuration(), new org.apache.hadoop.fs.Path(output.toString()));

        assertFalse(Files.exists(output), "local output directory should be deleted");
    }

    @Test
    void doesNothingWhenTheOutputDoesNotExist() throws Exception {
        Path output = Paths.get(System.getProperty("java.io.tmpdir"), "tp1-does-not-exist-" + System.nanoTime());

        JobOutputs.deleteLocalIfExists(new Configuration(), new org.apache.hadoop.fs.Path(output.toString()));

        assertTrue(Files.notExists(output));
    }
}
