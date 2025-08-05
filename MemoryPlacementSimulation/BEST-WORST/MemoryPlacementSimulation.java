public class MemoryPlacementSimulation {
    public static void main(String[] args) {
        int[] memoryBlocks = {100, 500, 200, 300, 600}; // Memory blocks
        int[] processes = {212, 417, 112, 426}; // Process sizes

        System.out.println("Best Fit Allocation:");
        allocateMemory(new BestFit(), memoryBlocks, processes);

        System.out.println("\nWorst Fit Allocation:");
        allocateMemory(new WorstFit(), memoryBlocks, processes);
    }

    private static void allocateMemory(MemoryPlacementStrategy strategy, int[] memoryBlocks, int[] processes) {
        strategy.allocate(memoryBlocks, processes);
    }
}

// Interface for Memory Placement Strategies
interface MemoryPlacementStrategy {
    void allocate(int[] memoryBlocks, int[] processes);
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

