package hadoop.mapreduce.tp1;

import java.io.IOException;
import java.math.BigDecimal;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

public class StoreSalesReducer extends Reducer<Text, Text, Text, Text> {
    @Override
    public void reduce(Text store, Iterable<Text> costs, Context context)
            throws IOException, InterruptedException {
        try {
            context.write(store, new Text(sumCosts(costs).toPlainString()));
        } catch (NumberFormatException exception) {
            throw new IOException("Invalid cost for store " + store, exception);
        }
    }

    static BigDecimal sumCosts(Iterable<Text> costs) {
        BigDecimal total = BigDecimal.ZERO;
        for (Text cost : costs) {
            total = total.add(new BigDecimal(cost.toString()));
        }
        return total;
    }
}
