# 폐쇄망에 반입할 Jenkins 이미지. 인터넷이 되는 곳에서 플러그인까지 넣어 만든다.
FROM jenkins/jenkins:2.580.3-lts-jdk25
RUN jenkins-plugin-cli --plugins workflow-aggregator git junit
