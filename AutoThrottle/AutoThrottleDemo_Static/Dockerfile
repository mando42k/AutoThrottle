FROM tomcat:9.0-jdk17

# Remove default webapps
RUN rm -rf /usr/local/tomcat/webapps/*

# Copy source code
COPY ./webapp /usr/local/tomcat/webapps/ROOT-src
COPY ./conf/server.xml /usr/local/tomcat/conf/server.xml

# Compile HelloServlet.java
RUN mkdir -p /usr/local/tomcat/webapps/ROOT/WEB-INF/classes && \
    javac -classpath /usr/local/tomcat/lib/servlet-api.jar \
          -d /usr/local/tomcat/webapps/ROOT/WEB-INF/classes \
          /usr/local/tomcat/webapps/ROOT-src/HelloServlet.java && \
    cp /usr/local/tomcat/webapps/ROOT-src/WEB-INF/web.xml \
       /usr/local/tomcat/webapps/ROOT/WEB-INF/

EXPOSE 8080
