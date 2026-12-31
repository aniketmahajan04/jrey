package launcher;

public record App(String name, String exec) {
  public String cleanedExec() {
    return exec.replaceAll("%[fFuUick]", "").trim();
  }
}
