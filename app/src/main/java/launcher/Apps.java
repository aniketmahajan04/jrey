package launcher;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Apps {

  private Apps() {

  }

  public static List<App> load() throws IOException {
    Path home = Paths.get(System.getProperty("user.home"));
    Path userDir = home.resolve(".local/share/applications");
    Path sysDir = Paths.get("/usr/share/applications/");

    Map<String, App> byName = new HashMap<>();

    scan(sysDir, byName); // low priority
    scan(userDir, byName); // high priority - overwrite

    return byName
        .values()
        .stream()
        .sorted(Comparator.comparing(a -> a.name().toLowerCase(Locale.ROOT)))
        .collect(Collectors.toList());
  }

  private static void scan(Path dir, Map<String, App> byName) throws IOException {
    if (!Files.isDirectory(dir))
      return;

    try (Stream<Path> s = Files.list(dir)) {
      s.filter(f -> f.getFileName().toString().endsWith(".desktop"))
          .filter(Files::isRegularFile)
          .forEach(f -> {
            try {
              App app = parse(f);
              if (app != null) {
                byName.put(app.name().toLowerCase(Locale.ROOT), app);
              }
            } catch (IOException ignored) {
            }
          });
    }
  }

  private static App parse(Path file) throws IOException {
    String name = null, exec = null;
    boolean inEntry = false;
    for (String raw : Files.readAllLines(file)) {
      String t = raw.trim();
      if (t.startsWith("[") && t.endsWith("]")) {
        inEntry = t.equals("[Desktop Entry]");
        continue;
      }

      if (!inEntry)
        continue;

      if (t.equals("Hidden=true") || t.equals("NoDisplay=true")) {
        return null;
      }

      if (t.startsWith("Name=") && name == null) {
        name = t.substring(5).trim();
      } else if (t.startsWith("Exec=") && exec == null) {
        exec = t.substring(5).trim();
      }
    }
    if (name == null || name.isBlank() || exec == null)
      return null;

    return new App(name, exec);
  }

}
