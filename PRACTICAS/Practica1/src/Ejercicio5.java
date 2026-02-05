import jade.core.Agent;
import jade.core.behaviours.OneShotBehaviour;
import java.util.Scanner;

public class Ejercicio5 extends Agent {

    @Override
    protected void setup() {

        addBehaviour(new PreguntarCantidadBehaviour());
    }

    // 1. Preguntar cuántos números
    private class PreguntarCantidadBehaviour extends OneShotBehaviour {

        @Override
        public void action() {

            Scanner sc = new Scanner(System.in);
            System.out.print("Introduce la cantidad de números: ");
            int cantidad = sc.nextInt();
            int[] numeros = new int[cantidad];

            // Pasamos al siguiente comportamiento
            myAgent.addBehaviour(new LeerNumerosBehaviour(numeros));
        }
    }

    // 2. Leer los números
    private class LeerNumerosBehaviour extends OneShotBehaviour {
        private int[] numeros;

        public LeerNumerosBehaviour(int[] numeros) {
            this.numeros = numeros;
        }

        @Override
        public void action() {
            Scanner sc = new Scanner(System.in);
            for (int i = 0; i < numeros.length; i++) {
                System.out.print("Introduce el número " + (i + 1) + ": ");
                numeros[i] = sc.nextInt();
            }
            // Pasamos al cálculo de la media
            myAgent.addBehaviour(new CalcularMediaBehaviour(numeros));
        }
    }

    // 3. Calcular media
    private class CalcularMediaBehaviour extends OneShotBehaviour {
        private int[] numeros;

        public CalcularMediaBehaviour(int[] numeros) {
            this.numeros = numeros;
        }

        @Override
        public void action() {
            int suma = 0;
            for (int n : numeros) {
                suma += n;
            }
            double media = (double) suma / numeros.length;
            System.out.println("La suma es: " + suma);
            System.out.println("La media es: " + media);
        }
    }
}