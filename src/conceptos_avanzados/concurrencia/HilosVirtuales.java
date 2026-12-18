package conceptos_avanzados.concurrencia;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;

public class HilosVirtuales {
  private static final ReentrantLock lock = new ReentrantLock();
  private static int operationsCompleted = 0;

  // Simulamos una tarea I/O bloqueante (ej. leer/escribir un archivo o peticion de red)
  private static String procesarTareaIO(String idTarea, long msEspera) {
    try {
      Thread.sleep(msEspera); // Liberamos el carrier thread mientras espera
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      return idTarea + " -> interrumpida";
    }

    lock.lock();
    try {
       operationsCompleted++;
    } finally {
      lock.unlock();
    }
    return idTarea + " -> completada en hilo: " + Thread.currentThread();
  }

  // Clase principal
  public static void main(String[] args) {
    List<String> tareas = List.of(
        "Chunk-Region-01",
        "Chunk-Region-02",
        "Chunk-Region-03",
        "Chunk-Region-04",
        "Chunk-Region-05",
        "Chunk-Region-06"
    );
    Instant inicio = Instant.now();

    // Creamos un hilo virtual por cada tarea enviada
    // Al salir del try-with-resources, espera que todas las tareas terminen
    try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
      var futuros = tareas.stream()
          .map(nombre -> executor.submit(() -> procesarTareaIO(nombre, 500)))
          .toList();

      for(var futuro : futuros) {
        try {
          System.out.println(futuro.get());
        } catch (Exception e) {
          System.err.println("Error en tarea: " + e.getMessage());
        }
      }
    }

    long duracionMs = Duration.between(inicio, Instant.now()).toMillis();
    System.out.println("Total completadas: " + operationsCompleted);
    System.out.println("Tiempo total (6 tareas de 500ms en paralelo): " + duracionMs + " ms");
  }
}
