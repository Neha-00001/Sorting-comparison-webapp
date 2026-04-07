import java.util.List;

public class SortResult {
    private final String algorithm;
    private final int size;
    private final long comparisons;
    private final long swaps;
    private final List<Frame> frames;

    public SortResult(String algorithm, int size, long comparisons, long swaps, List<Frame> frames) {
        this.algorithm = algorithm;
        this.size = size;
        this.comparisons = comparisons;
        this.swaps = swaps;
        this.frames = frames;
    }

    public String toJson() {
        StringBuilder builder = new StringBuilder();
        builder.append("{");
        builder.append("\"algorithm\":\"").append(escape(algorithm)).append("\",");
        builder.append("\"size\":").append(size).append(",");
        builder.append("\"comparisons\":").append(comparisons).append(",");
        builder.append("\"swaps\":").append(swaps).append(",");
        builder.append("\"frames\":[");

        for (int i = 0; i < frames.size(); i++) {
            if (i > 0) {
                builder.append(",");
            }
            builder.append(frames.get(i).toJson());
        }

        builder.append("]}");
        return builder.toString();
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
