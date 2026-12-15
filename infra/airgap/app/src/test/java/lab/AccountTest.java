package lab;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AccountTest {
    @Test
    void toJson() throws Exception {
        assertEquals("{\"number\":\"110-01\",\"balance\":1000}", new Account("110-01", 1000).toJson());
    }
}
