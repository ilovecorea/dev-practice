// buildinfo-maven-plugin/src/main/java/demo/buildinfo/BuildInfoMojo.java
package demo.buildinfo;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

/**
 * buildinfo:write 골.
 * 프로젝트 버전과 담당 팀 이름을 build-info.properties 파일에 쓴다.
 * 파일을 컴파일 결과 폴더(target/classes)에 쓰므로 JAR 파일에도 들어간다.
 * 운영 중인 애플리케이션이 어느 버전으로 빌드되었는지 이 파일로 확인하려는 것이다.
 *
 * Maven 에서는 골 하나가 AbstractMojo 를 상속한 클래스 하나이고, 이 클래스를 Mojo 라고 부른다.
 * name 은 골 이름(write), defaultPhase 는 execution 에 단계를 적지 않았을 때 연결되는 기본 단계다.
 * threadSafe = true 는 병렬 빌드(-T)에서 이 골을 실행해도 된다는 표시다.
 */
@Mojo(name = "write", defaultPhase = LifecyclePhase.GENERATE_RESOURCES, threadSafe = true)
public class BuildInfoMojo extends AbstractMojo {

    /** 프로젝트 버전. readonly 이므로 POM 의 configuration 에서 바꿀 수 없다. */
    @Parameter(defaultValue = "${project.version}", readonly = true)
    private String version;

    /** 쓸 파일의 위치. 기본값은 target/classes/build-info.properties 다. */
    @Parameter(defaultValue = "${project.build.outputDirectory}/build-info.properties")
    private File outputFile;

    /**
     * 담당 팀 이름. POM 의 configuration 에 적은 team 값이 가장 먼저 적용되고,
     * 없으면 명령의 -Dbuildinfo.team 값을, 둘 다 없으면 unknown 을 쓴다.
     */
    @Parameter(property = "buildinfo.team", defaultValue = "unknown")
    private String team;

    /** 골을 실행하면 Maven 이 부르는 메서드. 파일을 쓰고 경로를 로그로 남긴다. */
    @Override
    public void execute() throws MojoExecutionException {
        String text = "version=" + version + "\n"
                + "team=" + team + "\n";
        try {
            // target/classes 가 아직 없을 수 있으므로(generate-resources 는 컴파일보다 먼저 실행된다) 폴더부터 만든다.
            Files.createDirectories(outputFile.getParentFile().toPath());
            Files.writeString(outputFile.toPath(), text, StandardCharsets.UTF_8);
        } catch (IOException e) {
            // MojoExecutionException 을 던지면 Maven 은 BUILD FAILURE 로 빌드를 멈춘다.
            throw new MojoExecutionException("빌드 정보 파일을 쓰지 못했습니다: " + outputFile, e);
        }
        getLog().info("빌드 정보 파일을 만들었습니다: " + outputFile);
    }
}
