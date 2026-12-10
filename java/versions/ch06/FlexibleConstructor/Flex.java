class Flex {
    final double celsius;
    Flex(double celsius) { this.celsius = celsius; }

    Flex(String text) {
        double v = Double.parseDouble(text.replace("C", ""));
        if (v < -273.15) throw new IllegalArgumentException("below absolute zero");
            this(v);
    }

    public static void main(String[] args) {
        System.out.println(new Flex("36.5C").celsius);
    }
}
