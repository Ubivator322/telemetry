import java.io.PrintWriter;

class JsonGenerator {

    public static void generate() throws Exception {
        PrintWriter writer = new PrintWriter("telemetry.json");

        writer.print("{\"ticks\":[\n");

        for (int tick = 0; tick < 300; tick++) {
            writer.print("{\"sources\":{\n");

            for (int source = 1; source <= 4; source++) {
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

                    String name;
                    if (index < 20) {
                        name = "trend_" + (index + 1);
                    } else {
                        name = "obj_" + (index - 19);
                    }

                    String type;
                    if (index % 2 == 0) {
                        type = "scalar";
                    } else {
                        type = "bool";
                    }

                    String value;
                    if (Math.random() * 100 < 10) {
                        // примерно 10 процентов брака
                        if (type.equals("scalar")) {
                            value = "bad";
                        } else {
                            value = "maybe";
                        }
                    } else if (type.equals("scalar")) {
                        value = "" + (int) (Math.random() * 10000) / 100.0;
                    } else {
                        value = "" + (Math.random() < 0.5);
                    }

                    if (found > 0) {
                        writer.print(",");
                    }
                    writer.print("{\"name\":\"" + name + "\",\"type\":\"" + type + "\",\"value\":\"" + value + "\"}");

                    found++;
                }

                writer.print("]");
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

    public static void main(String[] args) throws Exception {
        generate();
        System.out.println("telemetry.json готов");
    }
}
