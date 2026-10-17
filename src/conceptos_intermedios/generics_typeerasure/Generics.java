package conceptos_intermedios.generics_typeerasure;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class Generics {

  // Genericos personalizados
  // la 'T' representa un tipo generico
  public record magicBox<T> (T contenido, int durabilidad) {
    public boolean isEmpty() {
      return contenido == null;
    }
  }

  // Solucion practica al error de instanciacion por Type Erasure
  static class BoxMagic<T> {
    private final T contenido;

    // Usamos Suplier en lugar de new T() para evitar errores de Type Erasure
    public BoxMagic(Supplier<T> proveedor) {
      this.contenido = proveedor.get();
    }

    public T getContenido() {
      return contenido;
    }
  }

  // Jerarquia de clases de ejemplo:
  public static class Item {}
  public static class Weapon extends Item {}
  public static class Sword extends Weapon {}

  // 1. ? extends Item (Productos / Lectura)
  // Se usa cuando solo vas a LEER elementos de la lista,
  // aceptara la lista de Items o cualquier subtipo (Weapon, Sword)
  public static void inspectInventory(List<? extends Item> listItems) {
    System.out.println("Inspeccionar items: ");
    for(Item item : listItems) {
      System.out.println(" -> Objeto encontrado de tipo: " + item.getClass().getSimpleName());
    }
    // Si intentamos hacer 'listItems.add(new Espada())' el compilador nos dara error
  }

  // 2. ? super Sword (Consumidor / Escritura)
  // Se usa cuando vamos a escribir o agregar elementos a la lista,
  // aceptara la lista de Espada o de sus superclases (Weapon, Item, Object)
  public static void fillWithSword(List<? super Sword> destination) {
    destination.add(new Sword());
    System.out.println("Espada agregada exitosamente al contenedor");
  }


  public static void main(String[] args) {
    // Codigo antiguo (sin genericos)
    List lista = new ArrayList();
    lista.add("Hola");
    lista.add("Adios");
    String texto = (String) lista.getFirst();
    System.out.println("Mostar el texto: " + texto);

    // Codigo moderno (con genericos)
    List<String> list = new ArrayList<>();
    list.add("Hello!");
    list.add("Good bye");
    String text = list.get(1);
    System.out.println("Ver texto: " + text);

    // Al instanciar el record definimos de que tipo sera
    magicBox<String> swordCase = new magicBox<>("Espada de hierro", 100);
    magicBox<String> boxData = new magicBox<>("Caja de monedas", 500);
    magicBox<Integer> coinBox = new magicBox<>(500, 10);

    System.out.println("El contenido es: " + swordCase.contenido() + " | durabilidad: " + swordCase.durabilidad());
    System.out.println("El contenido: " + boxData.contenido() + " es nulo?: " + boxData.isEmpty());
    System.out.println("El contenido es: " + coinBox.contenido() + " | durabilidad: " + coinBox.durabilidad());

    System.out.println("\n======================================================");

    BoxMagic<String> boxSword = new BoxMagic<>(() -> "Espada de diamante");
    System.out.println("Contenido de la caja: " + boxSword.getContenido());

    BoxMagic<Integer> boxCoins = new BoxMagic<>(() -> 1000);
    System.out.println("Cantidad de monedas en la caja: " + boxCoins.getContenido());

    System.out.println("\n======================================================");

    System.out.println("\n--- Prueba de ? extends (Lectura) ---");
    List<Sword> mySwords = new ArrayList<>();
    mySwords.add(new Sword());

    inspectInventory(mySwords);

    System.out.println();

    System.out.println("\n--- Prueba de ? super (Escritura) ---");
    List<Weapon> weaponsInventory = new ArrayList<>();
    fillWithSword(weaponsInventory);

    System.out.println("Total de armas en inventario tras insertar: " + weaponsInventory.size());

  }
}
