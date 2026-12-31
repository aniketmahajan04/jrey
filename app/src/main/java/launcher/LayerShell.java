package launcher;

import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;

final class LayerShell {
  private static final SymbolLookup LIB = SymbolLookup.libraryLookup("libgtk4-layer-shell.so.0", Arena.global());

  private static MethodHandle find(String name, MemoryLayout... args) {
    return Linker.nativeLinker().downcallHandle(
        LIB.find(name).orElseThrow(), FunctionDescriptor.ofVoid(args)
        );
  }

  static void overlay(MemorySegment window) {
    try {

      find("gtk_layer_init_for_window", ValueLayout.ADDRESS).invoke(window);
      find("gtk_layer_set_layer", ValueLayout.ADDRESS, ValueLayout.JAVA_INT).invoke(window, 3);
      find("gtk_layer_set_keyboard_mode", ValueLayout.ADDRESS, ValueLayout.JAVA_INT).invoke(window, 1);
    } catch(Throwable e) {
      throw new IllegalStateException("layer-shell call failed", e);
    }
  }
}
