package hadoop.mapreduce.tp1;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;

import org.apache.hadoop.io.Text;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StoreSalesTest {
    @Test
    void parsesStoreAndCostFromTabSeparatedPurchase() {
        StoreSalesMapper.Purchase purchase = StoreSalesMapper.parsePurchase(
                "2012-01-01\t09:00\tSan Jose\tMen's Clothing\t214.05\tAmex");

        assertEquals("San Jose", purchase.store);
        assertEquals(new BigDecimal("214.05"), purchase.cost);
    }

    @Test
    void rejectsPurchaseWithInvalidCost() {
        assertThrows(IllegalArgumentException.class, () -> StoreSalesMapper.parsePurchase(
                "2012-01-01\t09:00\tSan Jose\tMen's Clothing\tinvalid\tAmex"));
    }

    @Test
    void sumsCostsWithoutFloatingPointRounding() {
        BigDecimal total = StoreSalesReducer.sumCosts(
                Arrays.asList(new Text("0.10"), new Text("0.20"), new Text("1.05")));

        assertEquals(new BigDecimal("1.35"), total);
    }

    @Test
    void computesExpectedTotalsForSamplePurchases() {
        String[] lines = {
                "2012-01-01\t09:00\tSan Jose\tMen's Clothing\t214.05\tAmex",
                "2012-01-01\t09:15\tFort Worth\tWomen's Clothing\t153.57\tVisa",
                "2012-01-01\t09:30\tSan Jose\tWomen's Clothing\t50.25\tMasterCard",
                "2012-01-01\t09:45\tFort Worth\tMen's Clothing\t10.00\tVisa"
        };

        Map<String, BigDecimal> totals = new TreeMap<>();
        for (String line : lines) {
            StoreSalesMapper.Purchase purchase = StoreSalesMapper.parsePurchase(line);
            totals.merge(purchase.store, purchase.cost, BigDecimal::add);
        }

        assertEquals(new BigDecimal("163.57"), totals.get("Fort Worth"));
        assertEquals(new BigDecimal("264.30"), totals.get("San Jose"));
    }
}
