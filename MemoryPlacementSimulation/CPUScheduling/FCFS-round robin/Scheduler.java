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

class RoundRobin {
    private Queue<Process> readyQueue;

    private void fillReadyQueue(int time, int prevTime, PriorityQueue<Process> priorityQueue) {
        Iterator<Process> iterator = priorityQueue.iterator();
        while (iterator.hasNext()) {
            Process process = iterator.next();
            if (process.getArrivalTime() <= time && ((process.getArrivalTime() > prevTime) || readyQueue.isEmpty())) {
                readyQueue.add(process);
            }
        }
    }

    private int findLastArrivalTime(PriorityQueue<Process> priorityQueue) {
        int lastArrivalTime = 0;
        Iterator<Process> iterator = priorityQueue.iterator();
        while (iterator.hasNext()) {
            lastArrivalTime = Math.max(lastArrivalTime, iterator.next().getArrivalTime());
        }
        return lastArrivalTime;
    }

    public void schedule(int noOfProcess, PriorityQueue<Process> priorityQueue, int quantumTime) {
        double avgWaitingTime = 0;
        double avgTurnaroundTime = 0;
        readyQueue = new LinkedList<Process>();
        int lastArrivalTime = findLastArrivalTime(priorityQueue);

        int time = 0;
        int prevTime = 0;

        fillReadyQueue(time, prevTime, priorityQueue);
        System.out.println("PNO\tAT\tBT\tCT\tTAT\tWT");

        while (!readyQueue.isEmpty()) {
            Process process = readyQueue.peek();
            if (process.getRemainingBurstTime() > quantumTime) {
                prevTime = time;
                time += quantumTime;
                process.setRemainingBurstTime(process.getRemainingBurstTime() - quantumTime);
                if (prevTime <= lastArrivalTime)
                    fillReadyQueue(time, prevTime, priorityQueue);
                readyQueue.remove();
                readyQueue.add(process);
            } else {
                prevTime = time;
                time += process.getRemainingBurstTime();
                process.setRemainingBurstTime(0);
                process.setCompletionTime(time);
                process.setTurnaroundTime(process.getCompletionTime() - process.getArrivalTime());
                process.setWaitingTime(process.getTurnaroundTime() - process.getBurstTime());
                readyQueue.remove();
            }
        }

        while (!priorityQueue.isEmpty()) {
            Process process = priorityQueue.remove();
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
        System.out.println("2. Round Robin (RR)");
        System.out.print("Enter choice (1 or 2): ");
        int choice = scanner.nextInt();

        if (choice == 1) {
            // FCFS scheduling
            FirstComeFirstServe fcfs = new FirstComeFirstServe();
            fcfs.schedule(noOfProcess, new PriorityQueue<>(priorityQueue));
        } else if (choice == 2) {
            // Round Robin scheduling
            System.out.print("Enter Quantum Time for Round Robin: ");
            int quantumTime = scanner.nextInt();
            RoundRobin rr = new RoundRobin();
            rr.schedule(noOfProcess, new PriorityQueue<>(priorityQueue), quantumTime);
        } else {
            System.out.println("Invalid choice.");
        }

        scanner.close();
    }
}

