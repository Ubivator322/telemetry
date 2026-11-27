class Measurement {

    public int source;
    public String name;
    public String type;
    public String value;

    public Measurement(int source, String name, String type, String value) {
        this.source = source;
        this.name = name;
        this.type = type;
        this.value = value;
    }

    // проверяем, нормальное ли значение
    public boolean isValid() {
        if (type.equals("scalar")) {
            try {
                Double.parseDouble(value.replace(',', '.'));
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        if (type.equals("bool")) {
            String v = value.toLowerCase();
            if (v.equals("true") || v.equals("false")) {
                return true;
            } else {
                return false;
            }
        }

        return false;
    }

    public boolean isTrend() {
        return Trends.isTrend(name);
    }

    @Override
    public String toString() {
        return "источник " + source + " | " + name + " = " + value;
    }
}
