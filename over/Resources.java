package reflex.via;

import java.util.ArrayList;
import java.util.List;
import org.teavm.classlib.ResourceSupplier;
import org.teavm.classlib.ResourceSupplierContext;

public class Resources implements ResourceSupplier {
    @Override
    public String[] supplyResources(ResourceSupplierContext context) {
        try (java.io.InputStream in = context.getClassLoader().getResourceAsStream("reflex/via/resources.txt")) {
            return new String(in.readAllBytes()).split("\n");
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        }
    }
}
