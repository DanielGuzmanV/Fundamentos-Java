package conceptos_avanzados.concurrencia;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class EjemploPractico {
  // Simulamos guardar o consultar datos de una zona (Operacion de espera / I/0)
  private static String guardarDatosZona(String zona, boolean debeFallar) throws InterruptedException {
    Thread.sleep(400); // Simulamos espera de disco o red

    if(debeFallar) {
      throw new IllegalStateException("No se pudo guardar la zona: " + zona);
    }
    return "OK -> Guardado completado para " + zona;
  }

  // Simulacion de calculo pesado continuo (No mejora con hilos virtuales)
  private static long calculoPesado(int limite) {
    long suma = 0;
    for(int idx = 0; idx < limite; idx++) {
      suma += (idx * 3L) % 7L;
    }
    return suma;
  }

  // =================================================
  public static void main(String[] args) {
    // Caso 1 y Caso 2: varias tareas de espera, donde una falla
    record TareaZona(String nombre, boolean falla) {}

    List<TareaZona> tareas = List.of(
        new TareaZona("Zona-refugio", false),
        new TareaZona("Zona-Extraccion", false),
        new TareaZona("Zona-Bunker", true),
        new TareaZona("Zona-Bosque", false)
    );

    long inicio = System.currentTimeMillis();

    try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
      List<Future<String>> resultados = tareas.stream()
          .map(tr -> executor.submit(() -> guardarDatosZona(tr.nombre(), tr.falla())))
          .toList();

      for(Future<String> ftr : resultados) {
        try {
          System.out.println(ftr.get());
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
          System.out.println("Tarea interrumpida");
        } catch (ExecutionException e) {
          System.out.println("Fallo controlable -> " + e.getCause().getMessage());
        }
      }
    }

    long tiempoTotal = System.currentTimeMillis() - inicio;
    System.out.println("Tiempo total (4 tareas de 400ms): " + tiempoTotal + " ms");

    // Caso 3: calculo pesado (Esto depende de nuestro procesador, no de los hilos virtuales)
    long resultadoCalculo = calculoPesado(1000);
    System.out.println("Resultado calculo pesado: " + resultadoCalculo);
  }
}
