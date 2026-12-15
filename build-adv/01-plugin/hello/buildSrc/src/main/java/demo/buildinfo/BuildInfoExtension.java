// buildSrc/src/main/java/demo/buildinfo/BuildInfoExtension.java
package demo.buildinfo;

import org.gradle.api.provider.Property;

/**
 * 빌드 스크립트의 buildInfo { } 설정 블록.
 * 플러그인이 이 클래스로 익스텐션을 만들면, 빌드 스크립트에서 team 값을 적을 수 있다.
 */
public abstract class BuildInfoExtension {
    /** 담당 팀 이름. 적지 않으면 플러그인이 정한 기본값(unknown)이 적용된다. */
    public abstract Property<String> getTeam();
}
