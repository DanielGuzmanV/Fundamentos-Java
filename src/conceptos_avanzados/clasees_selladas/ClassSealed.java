package conceptos_avanzados.clasees_selladas;

public class ClassSealed {

  // 1. Clase base sellada: solo permitimos 3 clases autorizadas
  public static sealed class SkillResult permits SkillResult.Success, SkillResult.Failed, SkillResult.InCooldown {

    // Subclase final: cierra la herencia aqui
    public static final class Success extends SkillResult {
      private final int damageCaused;

      public Success(int damageCaused) {
        this.damageCaused = damageCaused;
      }

      public int getDamageCaused() { return damageCaused; }
    }

    // Subclase final: cierra la herencia
    public static final class Failed extends SkillResult {
      private final String reason;

      public Failed(String reason) {
        this.reason = reason;
      }

      public String getReason() { return reason; }
    }

    // Subclase Non-sealed: reabre la herencia para quien quiera extenderla
    public static non-sealed class InCooldown extends SkillResult {
      private final double secondsRemaining;

      public InCooldown(double secondsRemaining) {
        this.secondsRemaining = secondsRemaining;
      }

      public double getSecondsRemaining() { return secondsRemaining; }
    }
  }

  // Metodo que procesa la respuesta usando pattern Matching
  public static void processResult(SkillResult result) {
    // Al ser sellado, el switch es exhaustivo (no requerimos default)
    String message = switch (result) {
      case SkillResult.Success s -> "Habilidad ejecutada! damage: " + s.getDamageCaused();
      case SkillResult.Failed f -> "Error al ejecutar: " + f.getReason();
      case SkillResult.InCooldown c -> "Espera... " + c.getSecondsRemaining() + "s para volver a usar";
      default -> throw new IllegalStateException("Unexpected value: " + result);
    };

    System.out.println(message);
  }

  public static void main(String[] args) {
    SkillResult res1 = new SkillResult.Success(150);
    SkillResult res2 = new SkillResult.Failed("Mana insuficiente");
    SkillResult res3 = new SkillResult.InCooldown(4.5);

    System.out.println("--- PROCESANDO RESULTADOS DE HABILIDAD ---");

    processResult(res1);
    processResult(res2);
    processResult(res3);
  }

}
