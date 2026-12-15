package com.example.deposit;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_USE_FIELD_INJECTION;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** 개발 표준 가이드(AA-DE-04)의 패키지 규칙과 명명 규칙을 검사한다. because()에 규칙 ID를 적어 실패 메시지에 나오게 한다. */
@AnalyzeClasses(packages = "com.example.deposit", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String CHANNEL = "..deposit.channel..";
    private static final String TRANSACTION = "..deposit.transaction..";
    private static final String DATA = "..deposit.data..";
    private static final String COMMON = "..deposit.common..";
    private static final String EXTERNAL = "..deposit.external..";

    /** PKG-02, PKG-03: 계층별 패키지와 호출 방향 */
    @ArchTest
    static final ArchRule layers = layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .withOptionalLayers(true)
            .layer("채널").definedBy(CHANNEL)
            .layer("거래 처리").definedBy(TRANSACTION)
            .layer("데이터 접근").definedBy(DATA)
            .layer("공통").definedBy(COMMON)
            .layer("대외 연계").definedBy(EXTERNAL)
            .whereLayer("채널").mayNotBeAccessedByAnyLayer()
            .whereLayer("거래 처리").mayOnlyBeAccessedByLayers("채널")
            .whereLayer("데이터 접근").mayOnlyBeAccessedByLayers("거래 처리")
            .whereLayer("공통").mayOnlyBeAccessedByLayers("거래 처리")
            .whereLayer("대외 연계").mayOnlyBeAccessedByLayers("거래 처리")
            .because("PKG-03: 계층은 정해진 방향으로만 호출한다");

    /** NAM-04: 계층별 클래스 이름 */
    @ArchTest
    static final ArchRule controllerName = classes().that().haveSimpleNameEndingWith("Controller")
            .should().resideInAPackage(CHANNEL)
            .because("NAM-04: 계층별 클래스 이름");

    @ArchTest
    static final ArchRule serviceName = classes().that().haveSimpleNameEndingWith("Service")
            .should().resideInAPackage(TRANSACTION)
            .because("NAM-04: 계층별 클래스 이름");

    @ArchTest
    static final ArchRule repositoryName = classes().that().haveSimpleNameEndingWith("Repository")
            .should().resideInAPackage(DATA)
            .because("NAM-04: 계층별 클래스 이름");

    /** 대외 연계 클래스는 아직 없으므로, 검사할 클래스가 없어도 실패로 보지 않는다. */
    @ArchTest
    static final ArchRule clientName = classes().that().haveSimpleNameEndingWith("Client")
            .should().resideInAPackage(EXTERNAL)
            .because("NAM-04: 계층별 클래스 이름")
            .allowEmptyShould(true);

    /** DI-01: 생성자 주입. 코드 리뷰 지적 R-001에서 옮긴 규칙이다. */
    @ArchTest
    static final ArchRule noFieldInjection = NO_CLASSES_SHOULD_USE_FIELD_INJECTION
            .as("DI-01: 의존 객체는 생성자로 주입한다");
}
