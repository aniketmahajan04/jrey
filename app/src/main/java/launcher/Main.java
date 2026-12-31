package launcher;

import java.util.List;

import org.gnome.gdk.Gdk;
import org.gnome.gio.ApplicationFlags;
import org.gnome.gio.ListStore;
import org.gnome.gobject.GObject;
import org.gnome.gtk.Application;
import org.gnome.gtk.ApplicationWindow;
import org.gnome.gtk.EventControllerKey;
import org.gnome.gtk.SearchEntry;

public class Main {

  public static void main(String[] args) {
    var app = new Application(
        "dev.sendo.launcher", ApplicationFlags.NON_UNIQUE);

    app.onActivate(() -> open(app));
    app.run(args);
  }

  private static void open(Application app) {
    List<App> all;
    try {
      all = Apps.load();
    } catch (Exception e) {
      all = List.of();
    }

    System.out.println("Loaded " + all.size() + " desktop entries");

    var window = new ApplicationWindow(app);
    window.setDefaultSize(600, 400);
    LayerShell.overlay(window.handle());

    var search = new SearchEntry();
    search.setPlaceholderText("Type to filter...");

    var store = new ListStore<>();
    for (App a : all)
      store.append(a);

    var keys = new EventControllerKey();
    keys.onKeyPressed((keyval, keycode, state) -> {
      if (keyval == Gdk.KEY_Escape) {
        window.close();
        return true;
      }
      return false;
    });
    window.addController(keys);
    window.present();
  }
}
