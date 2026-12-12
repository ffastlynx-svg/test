import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.nio.file.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import javax.imageio.ImageIO;

class FibonacciAppTest {
    @Test void baseCases() {
        assertEquals(0, FibonacciApp.plain(0));
        assertEquals(1, FibonacciApp.plain(1));
        assertEquals(1, FibonacciApp.cached(1,new HashMap<>()));
    }
    @Test void knownValues() {
        assertEquals(55, FibonacciApp.plain(10));
        assertEquals(9227465, FibonacciApp.plain(35));
        assertEquals(102334155, FibonacciApp.cached(40,new HashMap<>()));
    }
    @Test void algorithmsAgree() {
        for(int n=0;n<=25;n++)
            assertEquals(FibonacciApp.plain(n), FibonacciApp.cached(n,new HashMap<>()));
    }
    @Test void cacheReused() {
        Map<Integer,Long> cache=new HashMap<>();
        assertEquals(6765,FibonacciApp.cached(20,cache));
        int size=cache.size();
        assertEquals(610,FibonacciApp.cached(15,cache));
        assertEquals(size,cache.size());
    }
    @Test void negativeRejected() {
        assertThrows(IllegalArgumentException.class,()->FibonacciApp.plain(-1));
        assertThrows(IllegalArgumentException.class,()->FibonacciApp.cached(-1,new HashMap<>()));
    }
    @Test void overflowRejected() {
        assertEquals(7540113804746346429L,FibonacciApp.cached(92,new HashMap<>()));
        assertThrows(IllegalArgumentException.class,()->FibonacciApp.cached(93,new HashMap<>()));
    }
    @Test void invalidArgument() {
        assertThrows(IllegalArgumentException.class,()->FibonacciApp.main(new String[]{"9"}));
        assertThrows(IllegalArgumentException.class,()->FibonacciApp.main(new String[]{"41"}));
        assertThrows(NumberFormatException.class,()->FibonacciApp.main(new String[]{"abc"}));
    }
    @Test void outputFilesAndLastIndex() throws Exception {
        Path json=Path.of("measurements.json"),png=Path.of("fibonacci.png");
        try {
            FibonacciApp.main(new String[]{"12"});
            var rows=new ObjectMapper().readTree(json.toFile());
            assertEquals(2,rows.size());
            assertEquals(12,rows.get(1).get("n").asInt());
            assertEquals(144,rows.get(1).get("value").asLong());
            assertNotNull(ImageIO.read(png.toFile()));
        } finally {Files.deleteIfExists(json);Files.deleteIfExists(png);}
    }
}
