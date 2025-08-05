import java.util.ArrayList;
import java.util.List;

public class MemoryPlacementSimulation {
    public static void main(String[] args) {
        int[] memoryBlocks = {100, 500, 200, 300, 600}; // Memory blocks
        int[] processes = {212, 417, 112, 426}; // Process sizes

        System.out.println("First Fit Allocation:");
        allocateMemory(new FirstFit(), memoryBlocks, processes);

        System.out.println("\nBest Fit Allocation:");
        allocateMemory(new BestFit(), memoryBlocks, processes);

        System.out.println("\nWorst Fit Allocation:");
        allocateMemory(new WorstFit(), memoryBlocks, processes);

        System.out.println("\nNext Fit Allocation:");
        allocateMemory(new NextFit(), memoryBlocks, processes);
    }

    private static void allocateMemory(MemoryPlacementStrategy strategy, int[] memoryBlocks, int[] processes) {
        strategy.allocate(memoryBlocks, processes);
    }
}

// Interface for Memory Placement Strategies
interface MemoryPlacementStrategy {
    void allocate(int[] memoryBlocks, int[] processes);
}

// First Fit Memory Placement Strategy
class FirstFit implements MemoryPlacementStrategy {
    @Override
    public void allocate(int[] memoryBlocks, int[] processes) {
        boolean[] allocated = new boolean[memoryBlocks.length];
        for (int process : processes) {
            boolean allocatedFlag = false;
            for (int i = 0; i < memoryBlocks.length; i++) {
                if (!allocated[i] && memoryBlocks[i] >= process) {
                    allocated[i] = true;
                    System.out.println("Process " + process + " allocated to Memory Block " + memoryBlocks[i]);
                    allocatedFlag = true;
                    break;
                }
            }
            if (!allocatedFlag) {
                System.out.println("Process " + process + " could not be allocated.");
            }
        }
    }
}

// Best Fit Memory Placement Strategy
class BestFit implements MemoryPlacementStrategy {
    @Override
    public void allocate(int[] memoryBlocks, int[] processes) {
        boolean[] allocated = new boolean[memoryBlocks.length];
        for (int process : processes) {
            int bestIndex = -1;
            for (int i = 0; i < memoryBlocks.length; i++) {
                if (!allocated[i] && memoryBlocks[i] >= process) {
                    if (bestIndex == -1 || memoryBlocks[bestIndex] > memoryBlocks[i]) {
                        bestIndex = i;
                    }
                }
            }
            if (bestIndex != -1) {
                allocated[bestIndex] = true;
                System.out.println("Process " + process + " allocated to Memory Block " + memoryBlocks[bestIndex]);
            } else {
                System.out.println("Process " + process + " could not be allocated.");
            }
        }
    }
}

// Worst Fit Memory Placement Strategy
class WorstFit implements MemoryPlacementStrategy {
    @Override
    public void allocate(int[] memoryBlocks, int[] processes) {
        boolean[] allocated = new boolean[memoryBlocks.length];
        for (int process : processes) {
            int worstIndex = -1;
            for (int i = 0; i < memoryBlocks.length; i++) {
                if (!allocated[i] && memoryBlocks[i] >= process) {
                    if (worstIndex == -1 || memoryBlocks[worstIndex] < memoryBlocks[i]) {
                        worstIndex = i;
                    }
                }
            }
            if (worstIndex != -1) {
                allocated[worstIndex] = true;
                System.out.println("Process " + process + " allocated to Memory Block " + memoryBlocks[worstIndex]);
            } else {
                System.out.println("Process " + process + " could not be allocated.");
            }
        }
    }
}

// Next Fit Memory Placement Strategy
class NextFit implements MemoryPlacementStrategy {
    private int lastAllocatedIndex = 0;

    @Override
    public void allocate(int[] memoryBlocks, int[] processes) {
        boolean[] allocated = new boolean[memoryBlocks.length];
        for (int process : processes) {
            boolean allocatedFlag = false;
            int startIndex = lastAllocatedIndex;
            for (int i = startIndex; i < memoryBlocks.length; i++) {
                if (!allocated[i] && memoryBlocks[i] >= process) {
                    allocated[i] = true;
                    lastAllocatedIndex = (i + 1) % memoryBlocks.length; // Update last allocated index
                    System.out.println("Process " + process + " allocated to Memory Block " + memoryBlocks[i]);
                    allocatedFlag = true;
                    break;
                }
            }
            if (!allocatedFlag) {
                // Check from the beginning if not allocated yet
                for (int i = 0; i < startIndex; i++) {
                    if (!allocated[i] && memoryBlocks[i] >= process) {
                        allocated[i] = true;
                        lastAllocatedIndex = (i + 1) % memoryBlocks.length; // Update last allocated index
                        System.out.println("Process " + process + " allocated to Memory Block " + memoryBlocks[i]);
                        allocatedFlag = true;
                        break;
                    }
                }
            }
            if (!allocatedFlag) {
                System.out.println("Process " + process + " could not be allocated.");
            }
        }
    }
}
