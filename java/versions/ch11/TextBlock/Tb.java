public class Tb {
    public static void main(String[] args) {
        String json = """
                {
                  "name": "Kim",
                  "age": 30
                }
                """;
        System.out.println(json.equals("{\n  \"name\": \"Kim\",\n  \"age\": 30\n}\n"));
    }
}
