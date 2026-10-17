package conceptos_intermedios.exceptions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class robust_exceptions {

  // 1. Checked exception personalizada
  public static class ModConfigLoadException extends Exception {
    public ModConfigLoadException(String message, Throwable cause) {
      super(message, cause);
    }
  }

  // 2. Unchecked exception pesronalizada
  public static class InvalidPlayerStateException extends  RuntimeException {
    public InvalidPlayerStateException(String message) {
      super(message);
    }
  }

  // ============================================================================

  // Simulamos la lectura de un archivo de configuracion (Checked exception)
  public static String loadConfiguration(String filePath) throws  ModConfigLoadException {
    try {
      // Intentamos leer un archivo que podria no existir
      return Files.readString(Path.of(filePath));
    } catch ( IOException e ) {
        // Envolvemos el error nativo en nuestra excepcion de negocio personalizada
        throw new ModConfigLoadException("No se pudo cargar el archivo de configuracion del mod.", e);
    }
  }

  // Simulamos la validacion de una accion del juegador
  public static void validatePlayerHealth(int currentHealth) {
    if(currentHealth < 0 || currentHealth > 100) {
      throw  new InvalidPlayerStateException("Salud fuera de rango permitido (0-100): " + currentHealth);
    }
  }

  // ==============================================================================
 public static void main(String[] args) {
  System.out.println("--- Prueba 1: Manejo de Checked Exception ---");
  try {
    // Ruta invalida para disparar el error:
    loadConfiguration("Config_inexistente.json");
  } catch (ModConfigLoadException e ) {
      System.err.println("Error controlado: " + e.getMessage());
      System.err.println("Causa raiz: " + e.getCause().getMessage());
  }

  System.out.println("\n--- Prueba 2: Manejo de Unchecked Exception ---");
  try {
    validatePlayerHealth(140);
  } catch (InvalidPlayerStateException e) {
      System.err.println("Error de logica interceptado: " + e.getMessage());
  }

  System.out.println("El programa continua ejecutandose gracias al manejo robusto");
 }
}
