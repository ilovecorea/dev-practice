package com.example.deposit;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import java.time.LocalDate;

/** 공통 모듈 설계서(AA-DE-05) 4절 사용 가이드 가운데 도구로 확인할 수 있는 규칙을 검사한다. */
@AnalyzeClasses(packages = "com.example.deposit", importOptions = ImportOption.DoNotIncludeTests.class)
class CommonModuleUsageTest {

    private static final String TRANSACTION = "..deposit.transaction..";

    /** 사용 가이드 1: 구현 클래스가 아니라 인터페이스 타입으로 받는다. */
    @ArchTest
    static final ArchRule noImplementationClass = noClasses().that().resideInAPackage(TRANSACTION)
            .should().dependOnClassesThat().haveSimpleNameStartingWith("InMemory")
            .because("AA-DE-05 사용 가이드 1: 공통 모듈은 인터페이스 타입으로 받는다");

    /** 사용 가이드 3: 거래일자는 BusinessDayCalendar.today()로 구한다. */
    @ArchTest
    static final ArchRule noLocalDateNow = noClasses().that().resideInAPackage(TRANSACTION)
            .should().callMethod(LocalDate.class, "now")
            .because("AA-DE-05 사용 가이드 3: 거래일자는 BusinessDayCalendar.today()로 구한다");
}
