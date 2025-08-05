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

class ShortestJobFirstPreemptive {
    public void schedule(int noOfProcess, PriorityQueue<Process> priorityQueue) {
        double avgWaitingTime = 0;
        double avgTurnaroundTime = 0;

        List<Process> processList = new ArrayList<>(priorityQueue);
        processList.sort(Comparator.comparingInt(Process::getArrivalTime));  // Sort by arrival time

        int time = 0;
        int completed = 0;
        PriorityQueue<Process> readyQueue = new PriorityQueue<>(Comparator.comparingInt(Process::getRemainingBurstTime));

        System.out.println("PNO\tAT\tBT\tCT\tTAT\tWT");

        while (completed < noOfProcess) {
            // Add all processes that have arrived by current time to the ready queue
            Iterator<Process> iterator = processList.iterator();
            while (iterator.hasNext()) {
                Process process = iterator.next();
                if (process.getArrivalTime() <= time && process.getRemainingBurstTime() > 0) {
                    readyQueue.add(process);
                    iterator.remove();
                }
            }

            if (!readyQueue.isEmpty()) {
                // Get the process with the shortest remaining burst time
                Process currentProcess = readyQueue.poll();

                // Process runs for 1 unit time
                int remainingTime = currentProcess.getRemainingBurstTime();
                time += 1;
                currentProcess.setRemainingBurstTime(remainingTime - 1);

                if (currentProcess.getRemainingBurstTime() == 0) {
                    // Process finishes
                    currentProcess.setCompletionTime(time);
                    currentProcess.setTurnaroundTime(currentProcess.getCompletionTime() - currentProcess.getArrivalTime());
                    currentProcess.setWaitingTime(currentProcess.getTurnaroundTime() - currentProcess.getBurstTime());
                    avgWaitingTime += currentProcess.getWaitingTime();
                    avgTurnaroundTime += currentProcess.getTurnaroundTime();
                    currentProcess.displayData();
                    completed++;
                } else {
                    // Process is not finished, re-add to readyQueue
                    readyQueue.add(currentProcess);
                }
            } else {
                // If no processes are ready, move time forward
                time++;
            }
        }

        System.out.println("Average Turnaround time: " + avgTurnaroundTime / noOfProcess);
        System.out.println("Average Waiting time: " + avgWaitingTime / noOfProcess);
    }
}

class RoundRobin {
    public void schedule(int noOfProcess, PriorityQueue<Process> priorityQueue, int quantumTime) {
        double avgWaitingTime = 0;
        double avgTurnaroundTime = 0;

        List<Process> processList = new ArrayList<>(priorityQueue);
        processList.sort(Comparator.comparingInt(Process::getArrivalTime));  // Sort by arrival time

        int time = 0;
        Queue<Process> readyQueue = new LinkedList<>();

        System.out.println("PNO\tAT\tBT\tCT\tTAT\tWT");

        while (!processList.isEmpty() || !readyQueue.isEmpty()) {
            // Add processes to ready queue which have arrived by the current time
            Iterator<Process> iterator = processList.iterator();
            while (iterator.hasNext()) {
                Process process = iterator.next();
                if (process.getArrivalTime() <= time) {
                    readyQueue.add(process);
                    iterator.remove();
                }
            }

            if (!readyQueue.isEmpty()) {
                Process currentProcess = readyQueue.poll();
                int remainingTime = currentProcess.getRemainingBurstTime();

                if (remainingTime > quantumTime) {
                    // Process runs for quantumTime, then gets preempted
                    currentProcess.setRemainingBurstTime(remainingTime - quantumTime);
                    time += quantumTime;
                    readyQueue.add(currentProcess);
                } else {
                    // Process finishes
                    time += remainingTime;
                    currentProcess.setRemainingBurstTime(0);
                    currentProcess.setCompletionTime(time);
                    currentProcess.setTurnaroundTime(currentProcess.getCompletionTime() - currentProcess.getArrivalTime());
                    currentProcess.setWaitingTime(currentProcess.getTurnaroundTime() - currentProcess.getBurstTime());
                    avgWaitingTime += currentProcess.getWaitingTime();
                    avgTurnaroundTime += currentProcess.getTurnaroundTime();
                    currentProcess.displayData();
                }
            } else {
                // If no processes are ready, increment time
                time++;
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
        System.out.println("1. Shortest Job First (SJF) Preemptive");
        System.out.println("2. Round Robin Scheduling (Preemptive)");
        System.out.print("Enter choice (1 or 2): ");
        int choice = scanner.nextInt();

        if (choice == 1) {
            // Shortest Job First (SJF) Preemptive
            ShortestJobFirstPreemptive sjf = new ShortestJobFirstPreemptive();
            sjf.schedule(noOfProcess, new PriorityQueue<>(priorityQueue));
        } else if (choice == 2) {
            // Round Robin Scheduling (Preemptive)
            System.out.print("Enter Quantum Time for Round Robin: ");
            int quantumTime = scanner.nextInt();
            RoundRobin roundRobin = new RoundRobin();
            roundRobin.schedule(noOfProcess, new PriorityQueue<>(priorityQueue), quantumTime);
        } else {
            System.out.println("Invalid choice.");
        }

        scanner.close();
    }
}

