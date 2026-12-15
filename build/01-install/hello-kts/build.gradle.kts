// Kotlin DSL 로 java 플러그인을 적용한다. hello/ 의 build.gradle 과 같은 내용이다.
// 이 프로젝트의 래퍼는 일부러 Gradle 8.14.8 로 고정했다.
// Gradle 8.14.8 을 Java 25 로 실행하면 이 Kotlin 빌드 파일을 처리하다 실패한다.
plugins { java }
