public class Frame {
    private final int[] values;
    private final int current1;
    private final int current2;
    private final boolean sorted;
    private final long comparisons;
    private final long swaps;

    public Frame(int[] values, int current1, int current2, boolean sorted, long comparisons, long swaps) {
        this.values = values;
        this.current1 = current1;
        this.current2 = current2;
        this.sorted = sorted;
        this.comparisons = comparisons;
        this.swaps = swaps;
    }

    public String toJson() {
        StringBuilder builder = new StringBuilder();
        builder.append("{");
        builder.append("\"values\":[");
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                builder.append(",");
            }
            builder.append(values[i]);
        }
        builder.append("],");
        builder.append("\"current1\":").append(current1).append(",");
        builder.append("\"current2\":").append(current2).append(",");
        builder.append("\"sorted\":").append(sorted).append(",");
        builder.append("\"comparisons\":").append(comparisons).append(",");
        builder.append("\"swaps\":").append(swaps);
        builder.append("}");
        return builder.toString();
    }
}
