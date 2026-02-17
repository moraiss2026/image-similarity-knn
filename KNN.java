/*
réalisé par Mohamed Raiss El Fenni
numéro d’étudiant: 300296996

*/
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;


public class KNN {
    private PointSet pointSet;
    private int k;

    public KNN(PointSet pointSet) {
        this.pointSet = pointSet;
        this.k = 1; // Default value for k, you can change it using setK method.
    }

    public void setK(int k) {
        if (k > 0) {
            this.k = k;
        }
    }

    public List<LabelledPoint> findNN(LabelledPoint queryPoint,int version) {
        List<LabelledPoint> points = pointSet.getPointsList();
        if (points.isEmpty() || k <= 0) {
            return new ArrayList<>(); // Return an empty list if there are no points or k is invalid.
        }

        // Calculate distances and set them as keys for the points
        for (LabelledPoint p : points) {
            double distance = queryPoint.distanceTo(p);
            //System.out.println(distance);
            p.setKey(distance);
        }

        // Use PriorityQueue to find k-nearest neighbors

        PriorityQueueIF<LabelledPoint> priorityQueue = null;

        try {
            String className = "PriorityQueue" + version;
            Class<?> clazz = Class.forName(className); // methode inspirée du site https://www.google.com/amp/s/www.zdnet.fr/amp/actualites/java-ma-triser-l-instanciation-des-classes-39125087.htm
            Class[] paramTypes = {int.class}; // Types de paramètres du constructeur (int pour k)
            Constructor<?> constructor = clazz.getConstructor(paramTypes);
            priorityQueue = (PriorityQueueIF<LabelledPoint>) constructor.newInstance(k);
        } catch (ClassNotFoundException | IllegalAccessException | InstantiationException | NoSuchMethodException |
                 InvocationTargetException e) {
            e.printStackTrace();
        }


        for (LabelledPoint p : points) {
            priorityQueue.offer(p);   // insert p in the priorityQueue
            if (priorityQueue.size() > k) {  //if priorityQueue is full
                priorityQueue.poll();
            }
        }
        // transfer neighbors to a list in order
        List<LabelledPoint> neighbors = new ArrayList<>();
        while (!priorityQueue.isEmpty()) {
            neighbors.add(priorityQueue.poll());
        }
        return neighbors;
    }


    public static void main(String[] args) {
        if (args.length != 4) {
            System.err.println("Usage: java KNN <version number> <k> <dataset filename> <query point filename>");
            System.exit(1);
        }

        int version = Integer.parseInt(args[0]);
        int k = Integer.parseInt(args[1]);
        String datasetFilename = args[2];
        String queryFilename = args[3];

        // Create a PointSet from the dataset file
        PointSet pointSet = new PointSet(PointSet.read_ANN_SIFT(datasetFilename));

        // Create a KNN instance using the PointSet
        KNN knn = new KNN(pointSet);

        // Set the value of k
        knn.setK(k);

        long startTime = System.currentTimeMillis(); // start timer

        // Read the query points from the query file
        PointSet querySet = new PointSet(PointSet.read_ANN_SIFT(queryFilename));

        for (LabelledPoint queryPoint : querySet.getPointsList()) {
            List<LabelledPoint> neighbors = knn.findNN(queryPoint,version);

            // Print the neighbors for each query point
            /*System.out.print(queryPoint.getLabel() + " : ");
            for (LabelledPoint neighbor : neighbors) {
                System.out.print(neighbor.getLabel() + ", ");
                //System.out.print(neighbor.getKey() + ", ");
            }
            System.out.println();*/
        }
        long endTime = System.currentTimeMillis(); // end timer
        System.out.println("Execution time: " + (endTime - startTime) + " milliseconds");
    }

}

