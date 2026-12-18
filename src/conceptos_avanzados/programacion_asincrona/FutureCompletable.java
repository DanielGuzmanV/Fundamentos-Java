package conceptos_avanzados.programacion_asincrona;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;

public class FutureCompletable {

  // Metodo para leer un perfil
  private static String leerPerfilJugador(String jugador, boolean simularError) {
    try {
      Thread.sleep(300);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Lectura interrumpida para " + jugador, e);
    }

    if(simularError) throw new IllegalStateException("Archivo corrupto para " + jugador);

    return "PerfilRaw(" + jugador + ")";
  }

  // Metodo para procesar jugador
  private static CompletableFuture<String> procesarJugadorAsync(
      String jugador,
      boolean simularError,
      java.util.concurrent.ExecutorService executor
  ) {
    return CompletableFuture
        .supplyAsync(() -> leerPerfilJugador(jugador, simularError), executor)
        .thenApply(raw -> raw + " -> listo para sincronizar")
        .handle((ok, error) -> {
          if(error != null) {
            Throwable causa = error.getCause() != null ? error.getCause() : error;
            return "FALLO en " + jugador + ": " + causa.getMessage();
          }
          return "OK: " + ok;
        });
  }

  // =================================================
  public static void main(String[] args) {
    List<String> jugadores = List.of("Steve", "Marcus", "ZombieGoat");

    try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
      List<CompletableFuture<String>> futureList = jugadores.stream()
          .map(nombre -> procesarJugadorAsync(nombre, nombre.equals("Marcus"), executor))
          .toList();

      CompletableFuture<Void> todosList = CompletableFuture.allOf(
          futureList.toArray(CompletableFuture[]::new)
      );

      todosList.join(); // Esperamos a que terminen todos los flujos encadenados

      futureList.stream()
          .map(CompletableFuture::join)
          .forEach(System.out::println);
    }
  }
}
