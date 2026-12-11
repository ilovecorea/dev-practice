package com.example.javamid.ch02;

import java.util.Optional;

/**
 * 중급 2편 "값 바꾸고 거르기" 절. 글의 Chain 예제다.
 * map, flatMap, filter 는 값이 없으면 빈 Optional 을 그대로 반환한다. 그래서 city 메서드에는 null 검사가 없다.
 *  - flatMap: 함수가 Optional 을 반환할 때 쓴다(Member::getAddress). map 을 쓰면 Optional 이 두 겹이 된다.
 *  - map: 함수가 일반 값을 반환할 때 쓴다(Address::getCity).
 *
 * 둘째 줄에는 Address 객체의 해시 코드가 들어가 실행할 때마다 달라진다. 글에는 Chain$Address@8bcc55f 로 실려 있다.
 */
public class OptionalChain {
    static class Address {
        final String city;
        Address(String city) { this.city = city; }
        String getCity() { return city; }
    }

    /** 주소가 없을 수 있으므로 getAddress 가 Optional<Address> 를 반환한다. */
    static class Member {
        final String name; final int age; final Address address;
        Member(String name, int age, Address address) { this.name = name; this.age = age; this.address = address; }
        int getAge() { return age; }
        Optional<Address> getAddress() { return Optional.ofNullable(address); }
    }

    /** kim 은 주소가 있고, lee 는 주소가 없고, 그 밖의 이름은 회원이 없다. */
    static Optional<Member> find(String name) {
        if (name.equals("kim")) return Optional.of(new Member("kim", 30, new Address("Seoul")));
        if (name.equals("lee")) return Optional.of(new Member("lee", 17, null));
        return Optional.empty();
    }

    static String city(String name) {
        return find(name)
            .flatMap(Member::getAddress)
            .map(Address::getCity)
            .orElse("unknown");
    }

    public static void main(String[] args) {
        System.out.println(city("kim") + " " + city("lee") + " " + city("park"));
        System.out.println(find("kim").map(Member::getAddress));               // Optional 이 두 겹이 된다.
        System.out.println(find("lee").filter(m -> m.getAge() >= 19).isPresent());
        find("kim").ifPresent(m -> System.out.println("hello " + m.name));
    }
}
