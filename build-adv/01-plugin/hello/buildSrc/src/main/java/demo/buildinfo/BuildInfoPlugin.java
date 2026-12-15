// buildSrc/src/main/java/demo/buildinfo/BuildInfoPlugin.java
package demo.buildinfo;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.plugins.JavaPlugin;
import org.gradle.api.tasks.TaskProvider;
import org.gradle.language.jvm.tasks.ProcessResources;

/**
 * demo.buildinfo 플러그인.
 * 플러그인을 적용하면 apply 메서드가 실행되어 buildInfo 익스텐션과 writeBuildInfo 태스크를 등록하고,
 * 태스크의 출력 파일을 processResources 가 리소스로 복사하게 연결한다.
 */
public class BuildInfoPlugin implements Plugin<Project> {

    @Override
    public void apply(Project project) {
        // 빌드 스크립트에 buildInfo { } 블록을 만든다. team 을 적지 않으면 unknown 을 쓴다.
        BuildInfoExtension extension =
                project.getExtensions().create("buildInfo", BuildInfoExtension.class);
        extension.getTeam().convention("unknown");

        // writeBuildInfo 태스크를 등록한다(register 이므로 실행할 때만 설정된다).
        // 입력은 프로젝트 버전과 team 값이고, 출력은 build/generated/buildinfo/build-info.properties 다.
        TaskProvider<WriteBuildInfo> writeBuildInfo =
                project.getTasks().register("writeBuildInfo", WriteBuildInfo.class, task -> {
                    task.setGroup("build");
                    task.setDescription("build-info.properties 파일을 만듭니다.");
                    // provider 로 넘기면 빌드 스크립트가 version 을 나중에 정해도 그 값이 쓰인다.
                    task.getAppVersion().set(project.provider(() -> project.getVersion().toString()));
                    task.getTeam().set(extension.getTeam());
                    task.getOutputFile().set(project.getLayout().getBuildDirectory()
                            .file("generated/buildinfo/build-info.properties"));
                });

        // java 플러그인이 적용된 프로젝트에서만 processResources 에 태스크를 연결한다.
        // from 에 태스크를 넘기면, Gradle 은 그 태스크의 출력 파일을 복사 대상으로 삼고
        // processResources 보다 그 태스크를 먼저 실행한다. dependsOn 을 따로 적지 않아도 된다.
        project.getPlugins().withType(JavaPlugin.class, javaPlugin ->
                project.getTasks().named("processResources", ProcessResources.class,
                        task -> task.from(writeBuildInfo)));
    }
}
