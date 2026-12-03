import java.util.*;

class Solution {
    public int[] sortItems(int n, int m, int[] group, List<List<Integer>> beforeItems) {
        // 1. Assign unique group IDs to ungrouped items (group[i] == -1)
        int groupId = m;
        for (int i = 0; i < n; i++) {
            if (group[i] == -1) {
                group[i] = groupId++;
            }
        }

        // 2. Initialize graphs and in-degree arrays for items and groups
        List<List<Integer>> itemGraph = new ArrayList<>();
        int[] itemIndegree = new int[n];
        for (int i = 0; i < n; i++) {
            itemGraph.add(new ArrayList<>());
        }

        List<List<Integer>> groupGraph = new ArrayList<>();
        int[] groupIndegree = new int[groupId];
        for (int i = 0; i < groupId; i++) {
            groupGraph.add(new ArrayList<>());
        }

        // 3. Build both dependency graphs
        for (int currItem = 0; currItem < n; currItem++) {
            for (int prevItem : beforeItems.get(currItem)) {
                itemGraph.get(prevItem).add(currItem);
                itemIndegree[currItem]++;

                // Add group dependency only if items belong to different groups
                if (group[prevItem] != group[currItem]) {
                    groupGraph.get(group[prevItem]).add(group[currItem]);
                    groupIndegree[group[currItem]]++;
                }
            }
        }

        // 4. Perform topological sort on both groups and items
        List<Integer> sortedGroups = topologicalSort(groupGraph, groupIndegree, groupId);
        List<Integer> sortedItems = topologicalSort(itemGraph, itemIndegree, n);

        if (sortedGroups.isEmpty() || sortedItems.isEmpty()) {
            return new int[0];
        }

        // 5. Bucket sorted items into their respective groups
        List<List<Integer>> itemsByGroup = new ArrayList<>();
        for (int i = 0; i < groupId; i++) {
            itemsByGroup.add(new ArrayList<>());
        }
        for (int item : sortedItems) {
            itemsByGroup.get(group[item]).add(item);
        }

        // 6. Combine buckets in the sorted group order
        int[] result = new int[n];
        int idx = 0;
        for (int grp : sortedGroups) {
            for (int item : itemsByGroup.get(grp)) {
                result[idx++] = item;
            }
        }

        return result;
    }

    private List<Integer> topologicalSort(List<List<Integer>> graph, int[] indegree, int totalNodes) {
        Queue<Integer> queue = new LinkedList<>();
        for (int i = 0; i < totalNodes; i++) {
            if (indegree[i] == 0) {
                queue.offer(i);
            }
        }

        List<Integer> order = new ArrayList<>();
        while (!queue.isEmpty()) {
            int curr = queue.poll();
            order.add(curr);
            for (int next : graph.get(curr)) {
                indegree[next]--;
                if (indegree[next] == 0) {
                    queue.offer(next);
                }
            }
        }

        return order.size() == totalNodes ? order : new ArrayList<>();
    }
}
