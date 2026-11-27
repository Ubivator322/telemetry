import java.io.PrintWriter;

class JsonGenerator {

    public static void generate() throws Exception {
        PrintWriter writer = new PrintWriter("telemetry.json");

        writer.print("{\"ticks\":[\n");

        for (int tick = 0; tick < 300; tick++) {
            writer.print("{\"sources\":{\n");

            for (int source = 1; source <= 4; source++) {
                writeSource(writer, source);
                if (source < 4) {
                    writer.print(",");
                }
                writer.print("\n");
            }

            writer.print("}}");
            if (tick < 299) {
                writer.print(",");
            }
            writer.print("\n");
        }

        writer.print("]}\n");
        writer.close();
    }

    public static void writeSource(PrintWriter writer, int source) throws Exception {
        writer.print("\"" + source + "\":[");

        boolean[] used = new boolean[1000];
        int count = 100 + (int) (Math.random() * 501);
        int found = 0;

        while (found < count) {
            int index = (int) (Math.random() * 1000);

            if (used[index]) {
                continue;
            }
            used[index] = true;

            String name = getName(index);
            String type = getType(index);
            String value = getValue(type);

            if (found > 0) {
                writer.print(",");
            }
            writer.print("{\"name\":\"" + name + "\",\"type\":\"" + type
                    + "\",\"value\":\"" + value + "\"}");

            found++;
        }

        writer.print("]");
    }

    public static String getName(int index) {
        if (index < 20) {
            return "trend_" + (index + 1);
        }
        return "obj_" + (index - 19);
    }

    public static String getType(int index) {
        if (index % 2 == 0) {
            return "scalar";
        }
        return "bool";
    }

    public static String getValue(String type) {
        // примерно 10 процентов брака
        if (Math.random() * 100 < 10) {
            if (type.equals("scalar")) {
                return "bad";
            }
            return "maybe";
        }

        if (type.equals("scalar")) {
            return "" + (int) (Math.random() * 10000) / 100.0;
        }

        return "" + (Math.random() < 0.5);
    }

    public static void main(String[] args) throws Exception {
        generate();
        System.out.println("telemetry.json готов");
    }
}
