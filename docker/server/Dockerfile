FROM centos:8
LABEL authors="liyudong"
RUN yum update -y && \
    yum install -y java-11-openjdk-devel

# 设置JAVA_HOME环境变量
ENV JAVA_HOME /usr/lib/jvm/java-11-openjdk

# 添加JDK的bin目录到PATH
ENV PATH $PATH:$JAVA_HOME/bin

ENTRYPOINT ["top", "-b"]