package hadoop.mapreduce.tp1;

import java.io.IOException;
import java.math.BigDecimal;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

public class StoreSalesMapper extends Mapper<LongWritable, Text, Text, Text> {
    @Override
    public void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {
        String line = value.toString();
        if (line.trim().isEmpty()) {
            return;
        }

        Purchase purchase;
        try {
            purchase = parsePurchase(line);
        } catch (IllegalArgumentException exception) {
            throw new IOException("Invalid purchase record at input offset "
                    + key.get() + ": " + exception.getMessage(), exception);
        }

        context.write(new Text(purchase.store), new Text(purchase.cost.toPlainString()));
    }

    static Purchase parsePurchase(String line) {
        String[] fields = line.split("\t", -1);
        if (fields.length != 6) {
            throw new IllegalArgumentException(
                    "expected 6 tab-separated fields (date, time, store, product, cost, payment)");
        }

        String store = fields[2].trim();
        if (store.isEmpty()) {
            throw new IllegalArgumentException("store must not be empty");
        }

        try {
            BigDecimal cost = new BigDecimal(fields[4].trim());
            if (cost.signum() < 0) {
                throw new IllegalArgumentException("cost must not be negative");
            }
            return new Purchase(store, cost);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("cost must be a valid decimal number", exception);
        }
    }

    static final class Purchase {
        final String store;
        final BigDecimal cost;

        Purchase(String store, BigDecimal cost) {
            this.store = store;
            this.cost = cost;
        }
    }
}
