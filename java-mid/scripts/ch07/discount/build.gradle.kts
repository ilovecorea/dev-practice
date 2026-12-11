// 중급 7편: Gradle에서 Java 버전과 관련된 설정.
// 실행: ../../../gradlew -p . test
plugins {
    java
}

repositories {
    mavenCentral()
}

// "Gradle 툴체인" 절: PC에 설치된 JDK 가운데 17을 찾아 컴파일과 테스트에 쓴다.
// Gradle이 찾은 JDK 목록은 `gradlew -p . javaToolchains` 로 본다.
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

// "Maven과 Gradle의 기본 대상 버전" 절: 툴체인과 다른 대상 버전이 필요하면 options.release 를 지정한다.
// 아래 주석을 풀면 main 소스만 Java 11 대상으로 컴파일한다(클래스 파일 버전 55). 테스트 코드는 툴체인 버전 그대로다.
// tasks.compileJava {
//     options.release = 11
// }

// "빌드에서 JUnit 6 테스트 실행" 절
dependencies {
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

// "프리뷰 기능을 사용한 코드의 빌드" 절: 프리뷰 기능을 쓰는 코드는 툴체인을 25로 바꾸고 아래 주석을 푼다.
// tasks.withType<JavaCompile>().configureEach {
//     options.compilerArgs.add("--enable-preview")
// }
//
// tasks.withType<Test>().configureEach {
//     jvmArgs("--enable-preview")
// }
