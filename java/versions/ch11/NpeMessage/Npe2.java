public class Npe2 {
    static class Address { String city; }
    static class User { Address address; }

    public static void main(String[] args) {
        User user = new User();
        System.out.println(user.address.city.length());
    }
}
