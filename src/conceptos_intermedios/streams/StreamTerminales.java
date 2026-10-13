package conceptos_intermedios.streams;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class StreamTerminales {
  public record Developer(String name, int score){}

  public static void main(String[] args) {
    System.out.println("\n --- Operaciones terminales de Streams ---");

    List<Developer> devs = List.of(
        new Developer("Ana", 92),
        new Developer("Bruno", 85),
        new Developer("Carlos", 85),
        new Developer("Elena", 98)
    );

    // 1. reduce: calculamos el total de score combinado
    int totalScore = devs.stream()
        .map(Developer::score)
        .reduce(0, ( val,  sum) -> val + sum);
    System.out.println("Score total combinado: " + totalScore);

    // 2. max: enontrar al dev con el score mas alto
    Optional<Developer> bestDev = devs.stream()
        .max(Comparator.comparingInt(Developer::score));

    bestDev.ifPresentOrElse(
        dev -> System.out.println("Mejor Dev: " + dev.name() + " con " + dev.score() + " pts"),
        () -> System.out.println("No se encontro ningun desarrollador (Lista vacia)")
    );

    // 3. groupingBy: agrupamos a los devs por su puntaje
    Map<Integer, List<Developer>> groupedByScore = devs.stream()
        .collect(Collectors.groupingBy(Developer::score));

    System.out.println("\nAgrupados por score:");
    groupedByScore.forEach((score, group) -> {
      System.out.println("Score " + score + ": " + group.stream().map(Developer::name).toList());
    });

    // 4. joining: unimos los nombres
    String namesTogether = devs.stream()
        .map(Developer::name)
        .collect(Collectors.joining(", "));

    System.out.println("\nNombres agrupados: " + namesTogether);

  }
}
