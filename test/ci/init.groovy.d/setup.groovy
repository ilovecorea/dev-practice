// 실습용 Jenkins 초기 설정: 관리자 계정과 파이프라인 작업 하나를 만든다.
import jenkins.model.Jenkins
import hudson.security.HudsonPrivateSecurityRealm
import hudson.security.FullControlOnceLoggedInAuthorizationStrategy
import org.jenkinsci.plugins.workflow.job.WorkflowJob
import org.jenkinsci.plugins.workflow.cps.CpsScmFlowDefinition
import hudson.plugins.git.GitSCM

def j = Jenkins.get()
def realm = new HudsonPrivateSecurityRealm(false)
realm.createAccount('admin', System.getenv('JENKINS_ADMIN_PASSWORD'))
j.setSecurityRealm(realm)
def auth = new FullControlOnceLoggedInAuthorizationStrategy()
auth.setAllowAnonymousRead(false)
j.setAuthorizationStrategy(auth)

if (j.getItem('test-practice') == null) {
    def job = j.createProject(WorkflowJob, 'test-practice')
    def scm = new GitSCM('file:///repos/test-practice.git')
    scm.branches = [new hudson.plugins.git.BranchSpec('*/main')]
    job.setDefinition(new CpsScmFlowDefinition(scm, 'Jenkinsfile'))
    job.save()
}
j.save()
