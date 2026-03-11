import java.util.*;
import java.io.*;

interface RecommendationStrategy {
    List<CourseModule> recommend(Learner learner, Map<Integer, CourseModule> modules);
}

interface ProgressTracker {
    void updateProgress(int moduleId, int score);
}

interface Searchable {
    CourseModule searchModule(int moduleId);
}

class CourseModule {
    int moduleId;
    String title;
    List<Integer> prerequisites = new ArrayList<>();

    public CourseModule(int moduleId, String title) {
        this.moduleId = moduleId;
        this.title = title;
    }

    public void addPrerequisite(int id) {
        prerequisites.add(id);
    }
}

class Learner implements ProgressTracker {
    int learnerId;
    String name;
    Map<Integer, Integer> scores = new HashMap<>();
    Set<Integer> completed = new HashSet<>();
    Stack<Integer> undoStack = new Stack<>();
    LinkedList<String> activityHistory = new LinkedList<>();

    public Learner(int id, String name) {
        this.learnerId = id;
        this.name = name;
    }

    public void updateProgress(int moduleId, int score) {
        scores.put(moduleId, score);
        completed.add(moduleId);
        undoStack.push(moduleId);
        activityHistory.add("Completed Module " + moduleId + " Score: " + score);
        System.out.println("Progress Updated Successfully.");
    }

    public void undoLast() {
        if (!undoStack.isEmpty()) {
            int last = undoStack.pop();
            completed.remove(last);
            scores.remove(last);
            activityHistory.add("Undo Module " + last);
            System.out.println("Undo successful.");
        } else {
            System.out.println("Nothing to undo.");
        }
    }
}

class WeakAreaRecommendation implements RecommendationStrategy {
    public List<CourseModule> recommend(Learner learner, Map<Integer, CourseModule> modules) {

        PriorityQueue<Integer> minHeap = new PriorityQueue<>();

        for (int moduleId : learner.scores.keySet()) {
            if (learner.scores.get(moduleId) < 50) {
                minHeap.offer(moduleId);
            }
        }

        List<CourseModule> result = new ArrayList<>();
        while (!minHeap.isEmpty() && result.size() < 3) {
            result.add(modules.get(minHeap.poll()));
        }

        return result;
    }
}

public class LearnPathSystem implements Searchable {

    private static LearnPathSystem instance;

    Map<Integer, Learner> learners = new HashMap<>();
    Map<Integer, CourseModule> modules = new HashMap<>();
    RecommendationStrategy strategy = new WeakAreaRecommendation();

    private LearnPathSystem() {}

    public static LearnPathSystem getInstance() {
        if (instance == null)
            instance = new LearnPathSystem();
        return instance;
    }

    public CourseModule searchModule(int id) {
        return modules.get(id);
    }

    public void saveToFile() {
        try (PrintWriter writer = new PrintWriter("learners.txt")) {
            for (Learner l : learners.values()) {
                writer.println(l.learnerId + "," + l.name);
            }
            System.out.println("Data Saved Successfully.");
        } catch (Exception e) {
            System.out.println("File Save Error.");
        }
    }

    public static void main(String[] args) {

        try (Scanner sc = new Scanner(System.in)) {
            LearnPathSystem system = LearnPathSystem.getInstance();

            // Sample Modules
            system.modules.put(101, new CourseModule(101, "Java Basics"));
            system.modules.put(102, new CourseModule(102, "OOP Concepts"));
            system.modules.put(103, new CourseModule(103, "Data Structures"));

            system.modules.get(102).addPrerequisite(101);
            system.modules.get(103).addPrerequisite(102);

            while (true) {

            System.out.println("\n--- LearnPath System ---");
            System.out.println("1. Register Learner");
            System.out.println("2. View All Modules");
            System.out.println("3. Update Progress");
            System.out.println("4. Get Recommendation");
            System.out.println("5. View Profile");
            System.out.println("6. Undo Progress");
            System.out.println("7. Exit");
            System.out.print("Enter choice (1-7): ");

            if (!sc.hasNextInt()) {
                System.out.println("Invalid input. Please enter numbers 1 to 7 only.");
                sc.next();
                continue;
            }

            int choice = sc.nextInt();

            if (choice < 1 || choice > 7) {
                System.out.println("Invalid choice. Please select between 1 and 7.");
                continue;
            }

            switch (choice) {

                case 1:
                    System.out.print("Enter ID: ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();
                    system.learners.put(id, new Learner(id, name));
                    System.out.println("Learner Registered Successfully.");
                    break;

                case 2:
                    System.out.println("Available Modules:");
                    for (CourseModule m : system.modules.values()) {
                        System.out.println(m.moduleId + " - " + m.title);
                    }
                    break;

                case 3:
                    System.out.print("Enter Learner ID: ");
                    int lid = sc.nextInt();

                    if (!system.learners.containsKey(lid)) {
                        System.out.println("Learner not found.");
                        break;
                    }

                    System.out.print("Enter Module ID: ");
                    int mid = sc.nextInt();

                    if (!system.modules.containsKey(mid)) {
                        System.out.println("Invalid Module ID.");
                        break;
                    }

                    System.out.print("Enter Score: ");
                    int score = sc.nextInt();

                    system.learners.get(lid).updateProgress(mid, score);
                    break;

                case 4:
                    System.out.print("Enter Learner ID: ");
                    int rId = sc.nextInt();

                    if (!system.learners.containsKey(rId)) {
                        System.out.println("Learner not found.");
                        break;
                    }

                    List<CourseModule> rec =
                            system.strategy.recommend(system.learners.get(rId), system.modules);

                    if (rec.isEmpty()) {
                        System.out.println("No weak modules found. Great job!");
                    } else {
                        System.out.println("Recommended Modules:");
                        for (CourseModule m : rec) {
                            System.out.println(m.moduleId + " - " + m.title);
                        }
                    }
                    break;

                case 5:
                    System.out.print("Enter Learner ID: ");
                    int pid = sc.nextInt();

                    if (!system.learners.containsKey(pid)) {
                        System.out.println("Learner not found.");
                        break;
                    }

                    Learner l = system.learners.get(pid);
                    System.out.println("Name: " + l.name);
                    System.out.println("Completed Modules: " + l.completed);
                    System.out.println("Activity History: " + l.activityHistory);
                    break;

                case 6:
                    System.out.print("Enter Learner ID: ");
                    int uid = sc.nextInt();

                    if (!system.learners.containsKey(uid)) {
                        System.out.println("Learner not found.");
                        break;
                    }

                    system.learners.get(uid).undoLast();
                    break;

                case 7:
                    system.saveToFile();
                    System.out.println("Thank You!");
                    return;
            }
            }
        }
    }
}