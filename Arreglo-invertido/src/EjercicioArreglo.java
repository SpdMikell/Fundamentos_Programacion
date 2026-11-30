public class EjercicioArreglo {

    public static void main(String[] args) {
        int[] numeros = {5, 12, 7, 20, 33, 8, 15, 27, 40, 3};

        System.out.println("Arreglo original:");
        mostrar(numeros);

        invertir(numeros);

        System.out.println("Arreglo invertido:");
        mostrar(numeros);

        int pos1 = buscar(numeros, 20);
        if (pos1 != -1) {
            System.out.println("El 20 quedó en la posición " + pos1);
        } else {
            System.out.println("El 20 no está en el arreglo (-1)");
        }

        int pos2 = buscar(numeros, 99);
        if (pos2 != -1) {
            System.out.println("El 99 quedó en la posición " + pos2);
        } else {
            System.out.println("El 99 no está en el arreglo (-1)");
        }
    }

    public static void mostrar(int[] arreglo) {
        for (int i = 0; i < arreglo.length; i++) {
            System.out.print(arreglo[i] + " ");
        }
        System.out.println();
    }

    public static void invertir(int[] arreglo) {
        int aux;
        for (int i = 0; i < arreglo.length / 2; i++) {
            aux = arreglo[i];
            arreglo[i] = arreglo[arreglo.length - 1 - i];
            arreglo[arreglo.length - 1 - i] = aux;
        }
    }

    public static int buscar(int[] arreglo, int num) {
        for (int i = 0; i < arreglo.length; i++) {
            if (arreglo[i] == num) {
                return i + 1;
            }
        }
        return -1;
    }
}