import java.util.*;

public class PageReplacementSimulation {
    public static void main(String[] args) {
        int[] pages = {7, 0, 1, 2, 0, 3, 0, 4, 2, 3}; // Example page reference string
        int frameCount = 3; // Number of frames

        System.out.println("FIFO Page Replacement:");
        PageReplacement fifo = new FIFO(frameCount);
        fifo.replacePages(pages);

        System.out.println("\nLRU Page Replacement:");
        PageReplacement lru = new LRU(frameCount);
        lru.replacePages(pages);

        System.out.println("\nOptimal Page Replacement:");
        PageReplacement optimal = new Optimal(frameCount);
        optimal.replacePages(pages);
    }
}

// Base class for Page Replacement algorithms
abstract class PageReplacement {
    protected int frameCount;

    public PageReplacement(int frameCount) {
        this.frameCount = frameCount;
    }

    public abstract void replacePages(int[] pages);
}

// FIFO Page Replacement algorithm
class FIFO extends PageReplacement {
    public FIFO(int frameCount) {
        super(frameCount);
    }

    @Override
    public void replacePages(int[] pages) {
        Set<Integer> pageSet = new HashSet<>();
        Queue<Integer> pageQueue = new LinkedList<>();
        int pageFaults = 0;

        for (int page : pages) {
            if (!pageSet.contains(page)) {
                if (pageQueue.size() == frameCount) {
                    int oldestPage = pageQueue.poll();
                    pageSet.remove(oldestPage);
                }
                pageQueue.add(page);
                pageSet.add(page);
                pageFaults++;
            }
        }
        System.out.println("Total Page Faults: " + pageFaults);
    }
}

// LRU Page Replacement algorithm
class LRU extends PageReplacement {
    public LRU(int frameCount) {
        super(frameCount);
    }

    @Override
    public void replacePages(int[] pages) {
        Set<Integer> pageSet = new HashSet<>();
        List<Integer> pageList = new ArrayList<>();
        int pageFaults = 0;

        for (int page : pages) {
            if (!pageSet.contains(page)) {
                if (pageList.size() == frameCount) {
                    int lruPage = pageList.remove(0);
                    pageSet.remove(lruPage);
                }
                pageList.add(page);
                pageSet.add(page);
                pageFaults++;
            } else {
                pageList.remove((Integer) page); // Move the accessed page to the end
                pageList.add(page);
            }
        }
        System.out.println("Total Page Faults: " + pageFaults);
    }
}

// Optimal Page Replacement algorithm
class Optimal extends PageReplacement {
    public Optimal(int frameCount) {
        super(frameCount);
    }

    @Override
    public void replacePages(int[] pages) {
        Set<Integer> pageSet = new HashSet<>();
        int pageFaults = 0;

        for (int i = 0; i < pages.length; i++) {
            if (!pageSet.contains(pages[i])) {
                if (pageSet.size() == frameCount) {
                    // Find the page to replace
                    int farthestPage = -1;
                    int indexToReplace = -1;

                    for (Integer page : pageSet) {
                        int nextIndex = findNextIndex(pages, page, i);
                        if (nextIndex > farthestPage) {
                            farthestPage = nextIndex;
                            indexToReplace = page;
                        }
                    }
                    pageSet.remove(indexToReplace);
                }
                pageSet.add(pages[i]);
                pageFaults++;
            }
        }
        System.out.println("Total Page Faults: " + pageFaults);
    }

    // Helper method to find the next index of a page
    private int findNextIndex(int[] pages, int page, int currentIndex) {
        for (int j = currentIndex; j < pages.length; j++) {
            if (pages[j] == page) {
                return j;
            }
        }
        return Integer.MAX_VALUE; // If the page is not found
    }
}
