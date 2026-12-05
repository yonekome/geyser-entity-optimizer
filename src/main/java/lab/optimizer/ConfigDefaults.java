package lab.optimizer;

import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.*;

final class ConfigDefaults {

    private ConfigDefaults() {}

    static void createIfMissing(
            Path path, Object defaults)
            throws IOException {

        if (!Files.notExists(
                path, LinkOption.NOFOLLOW_LINKS)) {
            return;
        }

        Files.createDirectories(path.getParent());

        String json = new GsonBuilder()
            .setPrettyPrinting()
            .create()
            .toJson(defaults)
            + System.lineSeparator();

        try {
            Files.writeString(path, json,
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE);

        } catch (FileAlreadyExistsException ex) {
            return;
        }

        System.out.println(
            "[EntityOptimizer] Default config created: "
            + path.getFileName());
    }
}
