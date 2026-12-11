package com.example.link.message;

import java.lang.reflect.Constructor;
import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 3편 "Java 객체 변환"에서 만든다. 4편부터는 서버와 클라이언트가 전문마다 하나씩 만들어 쓴다.
 * record 와 레이아웃이 어긋나면 전문을 주고받을 때가 아니라 RecordMapper 를 만들 때 오류가 난다.
 */
// 레이아웃의 필드 이름과 record의 구성 요소 이름을 맞춰 값을 옮긴다.
public final class RecordMapper<T extends Record> {

    private final Layout layout;
    private final Class<T> type;
    private final RecordComponent[] components;
    private final Constructor<T> constructor;

    public RecordMapper(Layout layout, Class<T> type) {
        this.layout = layout;
        this.type = type;
        this.components = type.getRecordComponents();
        List<String> recordNames = Arrays.stream(components).map(RecordComponent::getName).toList();
        List<String> layoutNames = layout.fields().stream().map(FieldSpec::name).toList();
        // 이름과 순서가 모두 같아야 한다. 레이아웃에 필드를 더하고 record 를 고치지 않은 경우를 여기서 잡는다.
        if (!recordNames.equals(layoutNames)) {
            throw new IllegalArgumentException(type.getSimpleName() + "의 구성 요소 " + recordNames
                    + "가 " + layout.name() + " 레이아웃의 필드 " + layoutNames + "와 다릅니다");
        }
        try {
            // 구성 요소 타입을 순서대로 받는 생성자(record 의 기본 생성자)를 찾아 둔다.
            Class<?>[] types = Arrays.stream(components).map(RecordComponent::getType).toArray(Class<?>[]::new);
            this.constructor = type.getDeclaredConstructor(types);
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException(e);
        }
    }

    // record 의 값을 필드 이름별로 꺼내 전문 바이트로 만든다.
    public byte[] toMessage(T record) {
        Map<String, Object> values = new LinkedHashMap<>();
        try {
            for (RecordComponent c : components) {
                values.put(c.getName(), c.getAccessor().invoke(record));
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        return layout.encode(values);
    }

    // 전문 바이트를 필드별로 읽어 record 를 만든다.
    public T fromMessage(byte[] message) {
        Map<String, Object> values = layout.decode(message);
        Object[] args = new Object[components.length];
        for (int i = 0; i < components.length; i++) {
            args[i] = convert(values.get(components[i].getName()), components[i].getType());
        }
        try {
            return constructor.newInstance(args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    // Layout 은 숫자 필드를 모두 long 으로 읽는다. record 가 int 로 받는 필드만 범위를 확인하며 바꾼다.
    private static Object convert(Object value, Class<?> target) {
        if (target == int.class) {
            return Math.toIntExact((Long) value);
        }
        if (target == long.class || target == String.class || target == BigDecimal.class || target == LocalDateTime.class) {
            return value;
        }
        throw new IllegalArgumentException("지원하지 않는 타입입니다: " + target);
    }
}
