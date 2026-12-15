// buildSrc/src/main/java/demo/buildinfo/WriteBuildInfo.java
package demo.buildinfo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.TaskAction;

/**
 * build-info.properties 파일을 쓰는 태스크 타입.
 * 입력(@Input)과 출력(@OutputFile)을 표시했으므로, 입력 값이 그대로이고 출력 파일이 남아 있으면
 * Gradle 은 이 태스크를 UP-TO-DATE 로 표시하고 건너뛴다.
 * 클래스와 속성 getter 를 abstract 로 두면 Gradle 이 구현을 만들어 준다.
 */
public abstract class WriteBuildInfo extends DefaultTask {

    /** 프로젝트 버전. 입력 값이므로 바뀌면 태스크를 다시 실행한다. */
    @Input
    public abstract Property<String> getAppVersion();

    /** 담당 팀 이름. buildInfo { team = '…' } 로 정한다. */
    @Input
    public abstract Property<String> getTeam();

    /** 쓸 파일. Gradle 은 이 파일이 지워지거나 바뀌어도 태스크를 다시 실행한다. */
    @OutputFile
    public abstract RegularFileProperty getOutputFile();

    /** 태스크를 실행하면 Gradle 이 부르는 메서드. 파일을 쓰고 경로를 로그로 남긴다. */
    @TaskAction
    public void write() {
        Path file = getOutputFile().get().getAsFile().toPath();
        String text = "version=" + getAppVersion().get() + "\n"
                + "team=" + getTeam().get() + "\n";
        try {
            // @OutputFile 의 부모 폴더는 Gradle 이 태스크 실행 전에 만들어 준다.
            Files.writeString(file, text, StandardCharsets.UTF_8);
        } catch (IOException e) {
            // GradleException 을 던지면 태스크가 실패하고 빌드가 멈춘다.
            throw new GradleException("빌드 정보 파일을 쓰지 못했습니다: " + file, e);
        }
        getLogger().lifecycle("빌드 정보 파일을 만들었습니다: " + file);
    }
}
