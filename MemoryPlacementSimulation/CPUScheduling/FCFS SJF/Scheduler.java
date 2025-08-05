import java.util.*;

class Process {
    private int processNumber;
    private int arrivalTime;
    private int burstTime;
    private int remainingBurstTime;
    private int completionTime;
    private int turnaroundTime;
    private int waitingTime;

    public Process(int processNumber, int arrivalTime, int burstTime) {
        this.processNumber = processNumber;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.remainingBurstTime = burstTime;
    }

    public int getProcessNumber() { return processNumber; }
    public int getArrivalTime() { return arrivalTime; }
    public int getBurstTime() { return burstTime; }
    public int getRemainingBurstTime() { return remainingBurstTime; }
    public void setRemainingBurstTime(int remainingBurstTime) { this.remainingBurstTime = remainingBurstTime; }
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

class FirstComeFirstServe {
    public void schedule(int noOfProcess, PriorityQueue<Process> priorityQueue) {
        double avgWaitingTime = 0;
        double avgTurnaroundTime = 0;
        int prevCompletionTime = 0;

        System.out.println("PNO\tAT\tBT\tCT\tTAT\tWT");
        while (!priorityQueue.isEmpty()) {
            Process process = priorityQueue.remove();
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

class ShortestJobFirstPreemptive {
    public void schedule(int noOfProcess, PriorityQueue<Process> priorityQueue) {
        double avgWaitingTime = 0;
        double avgTurnaroundTime = 0;
        
        // Sort processes by arrival time
        List<Process> processList = new ArrayList<>(priorityQueue);
        processList.sort(Comparator.comparingInt(Process::getArrivalTime));

        int currentTime = 0;
        int completed = 0;
        PriorityQueue<Process> readyQueue = new PriorityQueue<>(Comparator.comparingInt(Process::getRemainingBurstTime));

        System.out.println("PNO\tAT\tBT\tCT\tTAT\tWT");

        while (completed < noOfProcess) {
            // Add all processes that have arrived by current time to the ready queue
            for (Process process : processList) {
                if (process.getArrivalTime() <= currentTime && process.getRemainingBurstTime() > 0) {
                    readyQueue.add(process);
                    processList.remove(process);
                }
            }

            if (!readyQueue.isEmpty()) {
                // Get the process with the shortest remaining burst time
                Process currentProcess = readyQueue.poll();

                // If the process needs more than 1 unit of time, run it for 1 unit of time and preempt it
                if (currentProcess.getRemainingBurstTime() > 1) {
                    currentProcess.setRemainingBurstTime(currentProcess.getRemainingBurstTime() - 1);
                    currentTime++;
                    readyQueue.add(currentProcess);
                } else {
                    // Process completes, so set its completion time
                    currentTime++;
                    currentProcess.setRemainingBurstTime(0);
                    currentProcess.setCompletionTime(currentTime);
                    currentProcess.setTurnaroundTime(currentProcess.getCompletionTime() - currentProcess.getArrivalTime());
                    currentProcess.setWaitingTime(currentProcess.getTurnaroundTime() - currentProcess.getBurstTime());
                    avgWaitingTime += currentProcess.getWaitingTime();
                    avgTurnaroundTime += currentProcess.getTurnaroundTime();
                    currentProcess.displayData();
                    completed++;
                }
            } else {
                // If no processes are ready, move time forward
                currentTime++;
            }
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

        // Create a priority queue to store the processes
        PriorityQueue<Process> priorityQueue = new PriorityQueue<>(Comparator.comparingInt(Process::getArrivalTime));

        // Get the process details
        for (int i = 0; i < noOfProcess; i++) {
            System.out.println("Enter details for Process " + (i + 1));
            System.out.print("Arrival Time: ");
            int arrivalTime = scanner.nextInt();
            System.out.print("Burst Time: ");
            int burstTime = scanner.nextInt();
            Process process = new Process(i + 1, arrivalTime, burstTime);
            priorityQueue.add(process);
        }

        // Choose the scheduling algorithm
        System.out.println("Choose Scheduling Algorithm:");
        System.out.println("1. First Come First Serve (FCFS)");
        System.out.println("2. Shortest Job First Preemptive (SJF)");
        System.out.print("Enter choice (1 or 2): ");
        int choice = scanner.nextInt();

        if (choice == 1) {
            // FCFS scheduling
            FirstComeFirstServe fcfs = new FirstComeFirstServe();
            fcfs.schedule(noOfProcess, new PriorityQueue<>(priorityQueue));
        } else if (choice == 2) {
            // SJF Preemptive scheduling
            ShortestJobFirstPreemptive sjf = new ShortestJobFirstPreemptive();
            sjf.schedule(noOfProcess, new PriorityQueue<>(priorityQueue));
        } else {
            System.out.println("Invalid choice.");
        }

        scanner.close();
    }
}

