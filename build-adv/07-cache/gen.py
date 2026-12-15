# 빌드 시간 실습용 멀티 모듈 프로젝트(bank)를 만드는 스크립트다.
# 사용법: python3 gen.py bank
#
# Maven 설정(부모 pom.xml, 모듈 pom.xml)과 Gradle 설정(settings.gradle, buildSrc 의 convention plugin,
# 모듈 build.gradle)을 함께 만든다. 모듈은 10개이고, 모듈마다 업무 규칙 클래스 60개와 테스트 클래스 12개를 만든다.
# 글에 실린 스크립트와 동작은 같고, 만들어지는 파일에 한글 주석을 넣은 것만 다르다.
import os,sys
root=sys.argv[1]
# 모듈 목록. Maven 의 <modules> 와 Gradle 의 include 순서가 이 순서를 따른다.
mods=['common','customer','account','deposit','interest','transfer','fee','batch','report','api']
# 모듈마다 직접 의존하는 모듈. 모든 모듈이 common 에 직접 또는 간접으로 의존한다.
deps={'common':[],'customer':['common'],'account':['common','customer'],'deposit':['account'],'interest':['deposit'],
      'transfer':['account'],'fee':['transfer'],'batch':['interest','fee'],'report':['batch'],'api':['report','transfer']}
# NC: 모듈마다 만들 업무 규칙 클래스 수, NT: 모듈마다 만들 테스트 클래스 수
NC=60; NT=12
os.makedirs(root,exist_ok=True)
def w(p,s):
    # 폴더를 만든 뒤 파일 하나를 쓴다.
    os.makedirs(os.path.dirname(p),exist_ok=True); open(p,'w').write(s)
# Maven parent
mods_xml=''.join(f'    <module>{m}</module>\n' for m in mods)
w(f'{root}/pom.xml',f'''<?xml version="1.0" encoding="UTF-8"?>
<!-- 부모 POM. 모듈 목록과 모든 모듈이 함께 쓰는 설정을 둔다. -->
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.example.bank</groupId>
  <artifactId>bank-parent</artifactId>
  <version>1.0.0</version>
  <!-- 부모 POM 자체는 결과물(JAR)을 만들지 않는다. -->
  <packaging>pom</packaging>

  <!-- 함께 빌드할 모듈. Maven 은 모듈 사이의 의존 관계를 보고 빌드 순서를 다시 정한다. -->
  <modules>
{mods_xml}  </modules>

  <properties>
    <!-- javac 의 release 옵션. Java 21 API 와 클래스 파일 형식으로 컴파일한다. -->
    <maven.compiler.release>21</maven.compiler.release>
    <!-- 소스 파일 인코딩. 지정하지 않으면 실행하는 PC의 기본 인코딩을 쓴다. -->
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
  </properties>

  <!-- JUnit 모듈들의 버전을 BOM 하나로 맞춘다. -->
  <dependencyManagement>
    <dependencies>
      <dependency>
        <groupId>org.junit</groupId>
        <artifactId>junit-bom</artifactId>
        <version>6.1.3</version>
        <type>pom</type>
        <scope>import</scope>
      </dependency>
    </dependencies>
  </dependencyManagement>

  <!-- 모든 모듈의 테스트에서 JUnit Jupiter 를 쓴다. 버전은 위의 BOM 에서 정해진다. -->
  <dependencies>
    <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter</artifactId>
      <scope>test</scope>
    </dependency>
  </dependencies>

  <!-- 플러그인 버전을 Maven 3.10.2 의 기본 버전으로 고정한다.
       고정하지 않으면 Maven 버전마다 다른 플러그인 버전이 쓰여 빌드 캐시의 키도 달라질 수 있다. -->
  <build>
    <pluginManagement>
      <plugins>
        <plugin><artifactId>maven-clean-plugin</artifactId><version>3.5.0</version></plugin>
        <plugin><artifactId>maven-resources-plugin</artifactId><version>3.5.0</version></plugin>
        <plugin><artifactId>maven-compiler-plugin</artifactId><version>3.16.0</version></plugin>
        <plugin><artifactId>maven-surefire-plugin</artifactId><version>3.7.0</version></plugin>
        <plugin><artifactId>maven-jar-plugin</artifactId><version>3.5.1</version></plugin>
        <plugin><artifactId>maven-install-plugin</artifactId><version>3.2.0</version></plugin>
      </plugins>
    </pluginManagement>
  </build>
</project>
''')
# Gradle 설정: 루트 settings.gradle 에 모듈을 등록하고, 공통 설정은 buildSrc 의 convention plugin 에 둔다.
w(f'{root}/settings.gradle',"// 루트 프로젝트 이름과 함께 빌드할 모듈 목록\nrootProject.name = 'bank'\n"+''.join(f"include '{m}'\n" for m in mods))
w(f'{root}/buildSrc/settings.gradle',"// buildSrc 는 빌드 로직(convention plugin)을 담는 별도 빌드다.\nrootProject.name = 'buildSrc'\n")
w(f'{root}/buildSrc/build.gradle',"// src/main/groovy 의 *.gradle 파일을 플러그인으로 컴파일한다.\nplugins {\n    id 'groovy-gradle-plugin'\n}\n")
w(f'{root}/buildSrc/src/main/groovy/bank.java-conventions.gradle','''// 모든 모듈이 적용하는 공통 설정(convention plugin). 플러그인 ID는 파일 이름에서 정해진다.
plugins {
    // api 와 implementation 을 나눠 쓸 수 있는 java-library 플러그인
    id 'java-library'
}

group = 'com.example.bank'
version = '1.0.0'

repositories {
    mavenCentral()
}

java {
    // 컴파일과 테스트는 JDK 25 로 실행한다.
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.withType(JavaCompile).configureEach {
    // Maven 의 maven.compiler.release 21 과 같은 설정
    options.release = 21
    options.encoding = 'UTF-8'
}

dependencies {
    // JUnit 버전은 BOM 으로 맞춘다.
    testImplementation platform('org.junit:junit-bom:6.1.3')
    testImplementation 'org.junit.jupiter:junit-jupiter'
    // Gradle 9 에서는 JUnit Platform launcher 를 직접 선언해야 한다.
    testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}

tasks.named('test') {
    // JUnit Platform(JUnit 5 이상)으로 테스트를 찾아 실행한다.
    useJUnitPlatform()
}
''')
for m in mods:
    P=m.capitalize(); pkg=f'com.example.bank.{m}'
    # 모듈 POM 의 의존성 목록. deps 의 모듈을 하나씩 의존성으로 적는다.
    dx=''.join(f'''    <dependency>
      <groupId>com.example.bank</groupId>
      <artifactId>{d}</artifactId>
      <version>1.0.0</version>
    </dependency>
''' for d in deps[m])
    w(f'{root}/{m}/pom.xml',f'''<?xml version="1.0" encoding="UTF-8"?>
<!-- {m} 모듈의 POM. 공통 설정은 부모 POM 에서 상속한다. -->
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <parent>
    <groupId>com.example.bank</groupId>
    <artifactId>bank-parent</artifactId>
    <version>1.0.0</version>
  </parent>
  <artifactId>{m}</artifactId>
  <!-- 이 모듈이 직접 의존하는 모듈 -->
  <dependencies>
{dx}  </dependencies>
</project>
''')
    # 모듈 build.gradle. 의존하는 모듈을 api 로 선언해, 그 모듈의 클래스가 다음 모듈에도 보이게 한다.
    gd=''.join(f"    api project(':{d}')\n" for d in deps[m])
    w(f'{root}/{m}/build.gradle',f"// {m} 모듈의 빌드 파일. 공통 설정은 bank.java-conventions 에 있다.\nplugins {{\n    id 'bank.java-conventions'\n}}\n"+(f"\n// 이 모듈이 직접 의존하는 모듈\ndependencies {{\n{gd}}}\n" if gd else ''))
    for i in range(NC):
        # 첫 번째 규칙 클래스(Rule0)만 의존하는 모듈의 Rule0 을 호출해, 모듈 사이에 실제 코드 의존이 생기게 한다.
        up = f'{deps[m][0]}' if deps[m] else None
        call = f'        total += com.example.bank.{up}.{up.capitalize()}Rule0.apply(amount);\n' if up and i==0 else ''
        w(f'{root}/{m}/src/main/java/com/example/bank/{m}/{P}Rule{i}.java',f'''package {pkg};

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 빌드 시간 실습용 업무 규칙 클래스다. 계산 내용에는 업무상 의미가 없고, 컴파일과 테스트에 시간이 들게 하려고 만들었다.
 */
public final class {P}Rule{i} {{
    // 정적 메서드만 있는 클래스라 객체를 만들지 않는다.
    private {P}Rule{i}() {{
    }}

    /**
     * 금액에 규칙을 적용한 값을 돌려준다. 결과는 항상 입력 금액 이상이다.
     */
    public static long apply(long amount) {{
        long total = amount;
{call}        List<Long> parts = new ArrayList<>();
        for (int k = 0; k < {i % 7 + 3}; k++) {{
            parts.add(amount * (k + {i}) / 100);
        }}
        for (long p : parts) {{
            total += p % 1000;
        }}
        return total;
    }}

    /**
     * 금액 목록에 규칙을 적용한 합계(sum), 최댓값(max), 건수(count)를 돌려준다.
     */
    public static Map<String, Long> summary(List<Long> amounts) {{
        Map<String, Long> result = new TreeMap<>();
        long sum = 0;
        long max = Long.MIN_VALUE;
        for (long a : amounts) {{
            sum += apply(a);
            max = Math.max(max, a);
        }}
        result.put("sum", sum);
        result.put("max", max);
        result.put("count", (long) amounts.size());
        return result;
    }}

    /**
     * 거래 한 줄. 금액이 음수이면 만들 수 없다.
     */
    public record Line(String code, long amount, String memo) {{
        public Line {{
            if (amount < 0) {{
                throw new IllegalArgumentException("amount");
            }}
        }}

        /**
         * 코드 길이에 따라 다른 형식의 문자열을 만든다.
         */
        public String format() {{
            return switch (code.length()) {{
                case 0 -> "-";
                case 1, 2 -> code + ":" + amount;
                default -> code.substring(0, 2) + ":" + amount + ":" + memo;
            }};
        }}
    }}
}}
''')
    for j in range(NT):
        w(f'{root}/{m}/src/test/java/com/example/bank/{m}/{P}Rule{j}Test.java',f'''package {pkg};

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * {P}Rule{j} 의 테스트. 테스트 메서드 4개에서 테스트 9건이 실행된다(매개변수 테스트 6건 포함).
 */
class {P}Rule{j}Test {{
    // 금액 2만 건을 넣고 건수가 맞는지 확인한다. 테스트 실행에 시간이 들게 하려고 건수를 크게 잡았다.
    @Test
    void summaryCountsAll() {{
        List<Long> amounts = new ArrayList<>();
        for (long a = 0; a < 20000; a++) {{
            amounts.add(a * 7);
        }}
        assertEquals(20000L, {P}Rule{j}.summary(amounts).get("count"));
    }}

    // 규칙을 적용한 금액이 원래 금액보다 작아지지 않는지 확인한다.
    @ParameterizedTest
    @ValueSource(longs = {{0, 1, 99, 1000, 123456, 9999999}})
    void applyIsNotSmaller(long amount) {{
        assertTrue({P}Rule{j}.apply(amount) >= amount);
    }}

    // 음수 금액으로는 Line 을 만들 수 없는지 확인한다.
    @Test
    void negativeAmountFails() {{
        assertThrows(IllegalArgumentException.class, () -> new {P}Rule{j}.Line("A", -1, "x"));
    }}

    // 세 글자 이상의 코드는 앞 두 글자, 금액, 메모로 형식을 만든다.
    @Test
    void formatLongCode() {{
        assertEquals("AB:10:m", new {P}Rule{j}.Line("ABC", 10, "m").format());
    }}
}}
''')
print('ok', len(mods)*NC, 'classes', len(mods)*NT, 'test classes')
