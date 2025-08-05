import java.util.*;

class Process {
    private int processNumber;
    private int arrivalTime;
    private int burstTime;
    private int priority;  // For priority scheduling
    private int completionTime;
    private int turnaroundTime;
    private int waitingTime;

    public Process(int processNumber, int arrivalTime, int burstTime, int priority) {
        this.processNumber = processNumber;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
    }

    public int getProcessNumber() { return processNumber; }
    public int getArrivalTime() { return arrivalTime; }
    public int getBurstTime() { return burstTime; }
    public int getPriority() { return priority; }
    public int getCompletionTime() { return completionTime; }
    public void setCompletionTime(int completionTime) { this.completionTime = completionTime; }
    public int getTurnaroundTime() { return turnaroundTime; }
    public void setTurnaroundTime(int turnaroundTime) { this.turnaroundTime = turnaroundTime; }
    public int getWaitingTime() { return waitingTime; }
    public void setWaitingTime(int waitingTime) { this.waitingTime = waitingTime; }

    public void displayData() {
        System.out.printf("%d\t%d\t%d\t%d\t%d\t%d\n", processNumber, arrivalTime, burstTime, completionTime, turnaroundTime, waitingTime);
    }
}

class FCFS {
    public void schedule(int noOfProcess, List<Process> processList) {
        double avgWaitingTime = 0;
        double avgTurnaroundTime = 0;

        // Sort processes by arrival time (FCFS handles based on arrival order)
        processList.sort(Comparator.comparingInt(Process::getArrivalTime));

        int prevCompletionTime = 0;

        System.out.println("PNO\tAT\tBT\tCT\tTAT\tWT");

        for (Process process : processList) {
            if (prevCompletionTime < process.getArrivalTime()) {
                prevCompletionTime = process.getArrivalTime();
            }
            process.setCompletionTime(prevCompletionTime + process.getBurstTime());
            prevCompletionTime = process.getCompletionTime();
            process.setTurnaroundTime(process.getCompletionTime() - process.getArrivalTime());
            process.setWaitingTime(process.getTurnaroundTime() - process.getBurstTime());
            avgWaitingTime += process.getWaitingTime();
            avgTurnaroundTime += process.getTurnaroundTime();
            process.displayData();
        }

        System.out.println("Average Turnaround time: " + avgTurnaroundTime / noOfProcess);
        System.out.println("Average Waiting time: " + avgWaitingTime / noOfProcess);
    }
}

class PriorityNonPreemptive {
    public void schedule(int noOfProcess, List<Process> processList) {
        double avgWaitingTime = 0;
        double avgTurnaroundTime = 0;
        int prevCompletionTime = 0;

        // Sort processes by arrival time, then by priority (lowest priority number first)
        processList.sort(Comparator.comparingInt(Process::getArrivalTime).thenComparingInt(Process::getPriority));

        System.out.println("PNO\tAT\tBT\tCT\tTAT\tWT");

        // Process the jobs in order of arrival and priority
        for (Process process : processList) {
            if (prevCompletionTime < process.getArrivalTime()) {
                prevCompletionTime = process.getArrivalTime();
            }
            process.setCompletionTime(prevCompletionTime + process.getBurstTime());
            prevCompletionTime = process.getCompletionTime();
            process.setTurnaroundTime(process.getCompletionTime() - process.getArrivalTime());
            process.setWaitingTime(process.getTurnaroundTime() - process.getBurstTime());
            avgWaitingTime += process.getWaitingTime();
            avgTurnaroundTime += process.getTurnaroundTime();
            process.displayData();
        }

        System.out.println("Average Turnaround time: " + avgTurnaroundTime / noOfProcess);
        System.out.println("Average Waiting time: " + avgWaitingTime / noOfProcess);
    }
}

public class Scheduler {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Take user input for the number of processes
        System.out.print("Enter number of processes: ");
        int noOfProcess = scanner.nextInt();

        // Create a list to store the processes
        List<Process> processList = new ArrayList<>();

        // Get the process details
        for (int i = 0; i < noOfProcess; i++) {
            System.out.println("Enter details for Process " + (i + 1));
            System.out.print("Arrival Time: ");
            int arrivalTime = scanner.nextInt();
            System.out.print("Burst Time: ");
            int burstTime = scanner.nextInt();
            System.out.print("Priority (lower number = higher priority): ");
            int priority = scanner.nextInt();
            Process process = new Process(i + 1, arrivalTime, burstTime, priority);
            processList.add(process);
        }

        // Choose the scheduling algorithm
        System.out.println("Choose Scheduling Algorithm:");
        System.out.println("1. First Come First Serve (FCFS)");
        System.out.println("2. Priority Scheduling (Non-Preemptive)");
        System.out.print("Enter choice (1 or 2): ");
        int choice = scanner.nextInt();

        if (choice == 1) {
            // First Come First Serve (FCFS)
            FCFS fcfs = new FCFS();
            fcfs.schedule(noOfProcess, processList);
        } else if (choice == 2) {
            // Priority Scheduling (Non-Preemptive)
            PriorityNonPreemptive priorityScheduling = new PriorityNonPreemptive();
            priorityScheduling.schedule(noOfProcess, processList);
        } else {
            System.out.println("Invalid choice.");
        }

        scanner.close();
    }
}

