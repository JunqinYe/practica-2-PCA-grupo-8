import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import practicas_pca.TesterRun;

/**
 * Executor-based Bucket Sort.
 * Implementa la interfaz TesterRun (definida en el JAR externo).
 *
 * Estrategia:
 * - Dividir el rango teórico de enteros en `num_threads` buckets.
 * - Repartir los números entre buckets según su valor.
 * - Usar un ExecutorService con un pool fijo de `num_threads` para ordenar cada bucket en paralelo
 *   (cada tarea devuelve la propia lista del bucket ordenada).
 * - Recoger los resultados de los Future y concatenarlos en orden.
 *
 * Comentarios/limitaciones:
 * - El cálculo del índice de bucket asume que los valores están dentro del rango de int y que
 *   `num_threads >= 2`. Si `num_threads == 1` puede haber división por cero.
 */
public class BucketSortListExecutor implements TesterRun {

    @Override
    public ArrayList<Integer> parallelSort(List<Integer> numbers, int num_threads) {

        // El algoritmo asume num_threads >= 2; para un solo hilo debe usarse ordenación secuencial
        if (num_threads == 1) {
            /* A COMPLETAR POR EL ALUMNO */
            ArrayList<Integer> sorted = new ArrayList<>(numbers);
            Collections.sort(sorted);
            return sorted;
        }

        // Rango teórico de valores (mínimo y máximo del tipo int)
        double min = Integer.MIN_VALUE/* A COMPLETAR POR EL ALUMNO */; // Valor mínimo del rango
        double max = Integer.MAX_VALUE/* A COMPLETAR POR EL ALUMNO */; // Valor máximo del rango
        // 'amp' representa la amplitud (ancho) de cada bucket; dividir el rango entre num_threads-1
        double amp = (max - min) / (num_threads - 1)/* A COMPLETAR POR EL ALUMNO */;

        // Resultado final que contendrá la concatenación de todos los buckets ordenados
        ArrayList<Integer> numbersSort = new ArrayList<>();

        // Crear lista de buckets (cada bucket es una ArrayList<Integer>)
        ArrayList<ArrayList<Integer>> listaBuckets = new ArrayList<>();
        /* A COMPLETAR POR EL ALUMNO */
        for (int i = 0; i < num_threads; i++){
            listaBuckets.add(new ArrayList<>());
        }

        // Distribuir cada número en su bucket correspondiente
        // Índice aproximado: round((number + |min|) / amp)
        // IMPORTANTE: hay que vigilar que el índice resultante esté en [0, num_threads-1]
        /* A COMPLETAR POR EL ALUMNO */
        for (Integer num : numbers){
            long testindex = Math.round((num + Math.abs(min)) / amp);
            int indice = (int) testindex;
            if (indice >= num_threads){
                indice =num_threads - 1;
            } else if (indice < 0){
                indice = 0;
            }

            listaBuckets.get(indice).add(num);
        }
        
        // Crear un ExecutorService con un pool fijo de tamaño num_threads
        /* A COMPLETAR POR EL ALUMNO */
        ExecutorService executorService = Executors.newFixedThreadPool(num_threads);

        // Lista de futuros que contendrán cada bucket ordenado
        /* A COMPLETAR POR EL ALUMNO */
        List<Future<ArrayList<Integer>>> futures = new ArrayList<>();

        // Para cada bucket: Enviar tareas (Callable<ArrayList<Integer>>) al executor: cada tarea ordena su bucket y lo devuelve
        // Añadir un mensaje informativo (depuración): nombre del hilo y tamaño del bucket ordenado
        for (ArrayList<Integer> listaBucket : listaBuckets) {
            /* A COMPLETAR POR EL ALUMNO */
            Callable<ArrayList<Integer>> tarea = () -> {
                Collections.sort(listaBucket);
                System.out.println("Hilo: " + Thread.currentThread().getName() +
                        " ordenó bucket de tamaño: " + listaBucket.size());
                return listaBucket;
            };

            // Añadir a la lista de futuros el executor con su tarea  
            /* A COMPLETAR POR EL ALUMNO */
            futures.add(executorService.submit(tarea));
        }

        // Recoger los resultados de la lista de futuros y concatenarlos en orden
        // Controlar las excepciones: InterruptedException | ExecutionException. En caso de error, lo registramos.
        // La API Future no tiene 'state()' — en su lugar, solo mostramos un mensaje seguro sobre el hilo actual.
        // future.get() bloquea hasta que la tarea termina y devuelve la lista ordenada del bucket
        /* A COMPLETAR POR EL ALUMNO */
        for (Future<ArrayList<Integer>> future : futures) {
            try {
                ArrayList<Integer> bucketOrdenado = future.get();
                numbersSort.addAll(bucketOrdenado);
            } catch (InterruptedException | ExecutionException e) {
                System.err.println("Error en ejecución: " + e.getMessage());
                Thread.currentThread().interrupt();
            }
        }

        // Apagar el executor (no se aceptan más tareas)
        /* A COMPLETAR POR EL ALUMNO */
        executorService.shutdown();

        // Limpiar referencias de listas auxiliares
        /* A COMPLETAR POR EL ALUMNO */
        listaBuckets.clear();
        futures.clear();

        return numbersSort;

    }
}
