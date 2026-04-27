import java.util.*;

class Call {
    int id;
    int arrivalTime;
    int duration;
    int startTime;
    int completionTime;
    int waitingTime;

    Call(int id, int arrivalTime, int duration) {
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.duration = duration;
    }
}

public class FCFS_Scheduler {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of calls: ");
        int n = sc.nextInt();

        ArrayList<Call> calls = new ArrayList<>();

        // Input
        for (int i = 0; i < n; i++) {
            System.out.print("\nEnter arrival time for Call " + (i + 1) + ": ");
            int at = sc.nextInt();

            System.out.print("Enter duration for Call " + (i + 1) + ": ");
            int bt = sc.nextInt();

            calls.add(new Call(i + 1, at, bt));
        }

        // Sort by arrival time
        Collections.sort(calls, Comparator.comparingInt(c -> c.arrivalTime));

        int currentTime = 0;
        int totalWaitingTime = 0;

        System.out.println("\n--- Processing Calls ---");

        // FCFS Logic
        for (Call c : calls) {

            // If system is idle
            if (currentTime < c.arrivalTime) {
                System.out.println("System idle from " + currentTime + " to " + c.arrivalTime);
                currentTime = c.arrivalTime;
            }

            c.startTime = currentTime;
            c.waitingTime = c.startTime - c.arrivalTime;
            c.completionTime = c.startTime + c.duration;

            currentTime = c.completionTime;

            totalWaitingTime += c.waitingTime;

            System.out.println("Call " + c.id + " processed from " + c.startTime + " to " + c.completionTime);
        }

        // Output Table
        System.out.println("\nID\tAT\tBT\tST\tCT\tWT");
        for (Call c : calls) {
            System.out.println(c.id + "\t" + c.arrivalTime + "\t" +
                               c.duration + "\t" + c.startTime + "\t" +
                               c.completionTime + "\t" + c.waitingTime);
        }

        // Average Waiting Time
        double avgWT = (double) totalWaitingTime / n;
        System.out.println("\nAverage Waiting Time: " + avgWT);

        // Gantt Chart
        System.out.println("\nGantt Chart:");
        for (Call c : calls) {
            System.out.print("| C" + c.id + " ");
        }
        System.out.println("|");

        System.out.print(calls.get(0).startTime + " ");
        for (Call c : calls) {
            System.out.print("   " + c.completionTime + " ");
        }

        sc.close();
    }
}